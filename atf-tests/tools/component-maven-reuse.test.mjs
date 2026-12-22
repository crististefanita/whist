import assert from 'node:assert/strict';
import fs from 'node:fs/promises';
import os from 'node:os';
import path from 'node:path';
import test from 'node:test';
import {runFixtureProcess} from './fixture-process.mjs';

async function exerciseSharedCache(t, negative = false) {
  const temp = await fs.realpath(os.tmpdir());
  const root = await fs.mkdtemp(path.join(temp, 'whist-maven-tail-'));
  t.after(async () => {
    assert.equal(path.dirname(await fs.realpath(root)), temp);
    await fs.rm(root, {recursive: true, force: true});
  });
  const script = path.join(root, 'shared-cache.ps1');
  await fs.writeFile(script, String.raw`
param($Root,$Scripts,[switch]$Negative)
$ErrorActionPreference='Stop'
. (Join-Path $Scripts 'AtfQualificationSnapshot.ps1')
. (Join-Path $Scripts 'AtfCompilerIdentity.ps1')
. (Join-Path $Scripts 'AtfComponentMaven.ps1')
$shared = New-Item -ItemType Directory (Join-Path $Root 'shared')
$work = New-Item -ItemType Directory (Join-Path $Root 'work')
$marker = Join-Path $shared.FullName 'atf-shared-cache.json'
$version = New-Item -ItemType Directory -Force (Join-Path $shared.FullName 'atf/api/atf-core/1.0.0-c6')
$jar = Join-Path $version.FullName 'atf-core-1.0.0-c6.jar'
[IO.File]::WriteAllText($marker, '{"schemaVersion":1,"kind":"ATF_MAVEN_DEPENDENCIES"}')
[IO.File]::WriteAllText($jar, 'original')
$private = Join-Path $work.FullName 'maven-repository'
$tail = New-AtfMavenRepository $shared.FullName $private (Join-Path $Root 'initialize.log')
$arguments = @(Get-AtfMavenRepositoryArguments $private $tail)
if ($arguments[1] -cne "-Dmaven.repo.local.tail=$tail" -or (Get-ChildItem -LiteralPath $private -Force)) {
    throw 'Shared dependencies must stay in the tail'
}
$classpath = Join-Path $work.FullName 'component-classpath.txt'
[IO.File]::WriteAllText($classpath, $jar)
$project = New-Item -ItemType Directory (Join-Path $work.FullName 'project')
$pom = Join-Path $project.FullName 'pom.xml'
[IO.File]::WriteAllText($pom, '<project/>')
$manifest = Join-Path $work.FullName 'compiler-source-inputs.json'
$inputs = @(@{path='pom.xml';sha256=(Get-FileHash -LiteralPath $pom).Hash.ToLowerInvariant()})
ConvertTo-Json -InputObject $inputs | Set-Content -LiteralPath $manifest
$compilerFingerprint = (Get-AtfCompilerInputs $manifest $project.FullName).fingerprint
$toolFingerprint = 'a' * 64
$identity = Get-AtfInputFingerprint ($compilerFingerprint + ':' + $toolFingerprint)
$receipt = @{schemaVersion=2;identity=$identity;repo='maven-repository';sharedDependencyCache=$tail
    compilerFingerprint=$compilerFingerprint;toolFingerprint=$toolFingerprint
    inputManifestSha256=(Get-FileHash -LiteralPath $manifest).Hash.ToLowerInvariant()
    buildFingerprint=(Get-AtfComponentMavenFingerprint $work.FullName $private @() -SharedDependencyCache $tail)
    classpathSha256=(Get-FileHash -LiteralPath $classpath).Hash}
$receiptFile = Join-Path $work.FullName 'component-maven.json'
$receipt | ConvertTo-Json | Set-Content -LiteralPath $receiptFile
$prepared = Read-AtfPreparedComponentMaven $work.FullName $identity @()
if (!$prepared.classpathReady) { throw 'The verified shared classpath must be admitted' }
if (!$Negative) { return }

$outside = Join-Path $Root 'outside.jar'
[IO.File]::WriteAllText($outside, 'outside')
[IO.File]::WriteAllText($classpath, $outside)
$originalClasspathHash = $receipt.classpathSha256
$receipt.classpathSha256 = (Get-FileHash -LiteralPath $classpath).Hash
$receipt | ConvertTo-Json | Set-Content -LiteralPath $receiptFile
$outsidePrepared = Read-AtfPreparedComponentMaven $work.FullName $identity @()
if (!$outsidePrepared -or $outsidePrepared.classpathReady) { throw 'Foreign classpath must be refused without discarding owned compilation' }
[IO.File]::WriteAllText($classpath, $jar)
$receipt.classpathSha256 = $originalClasspathHash
$receipt | ConvertTo-Json | Set-Content -LiteralPath $receiptFile

$sealed = Get-AtfMavenDependencyFingerprint $tail
$lastWrite = [IO.File]::GetLastWriteTimeUtc($jar)
[IO.File]::WriteAllText($jar, 'modified')
[IO.File]::SetLastWriteTimeUtc($jar, $lastWrite)
if (Read-AtfPreparedComponentMaven $work.FullName $identity @()) { throw 'Changed JAR was admitted' }
try { Assert-AtfMavenDependencyFingerprint $tail $sealed; throw 'Changed shared tail was admitted' }
catch { if ($_.Exception.Message -cne 'MAVEN_SHARED_CACHE_CHANGED') { throw } }
$localVersion = New-Item -ItemType Directory (Join-Path $tail 'atf/api/atf-core/1.0.0-SNAPSHOT')
try { $null = Get-AtfSharedMavenCache $tail -Required; throw 'Local reactor snapshot was admitted' }
catch { if (!$_.Exception.Message.StartsWith('MAVEN_SHARED_CACHE_INVALID:')) { throw } }
Remove-Item -LiteralPath $localVersion.FullName
$linkType = if ($IsWindows) { 'Junction' } else { 'SymbolicLink' }
$null = New-Item -ItemType $linkType -Path (Join-Path $tail 'indirect') -Target $private
try { $null = Get-AtfMavenDependencyFingerprint $tail; throw 'Indirect shared path was admitted' }
catch { if ($_.Exception.Message -cne 'MAVEN_SHARED_CACHE_INDIRECT') { throw } }
`);
  const scripts = path.resolve(import.meta.dirname, '../../scripts');
  const args = ['-NoProfile', '-NonInteractive', '-File', script, root, scripts];
  if (negative) args.push('-Negative');
  runFixtureProcess('pwsh', args, {fixture: 'shared-maven-cache'});
  t.diagnostic(negative ? 'Shared Maven cache rejection observations:' : 'Shared Maven cache admission observations:');
}

test('shared Maven dependencies stay outside the private head and bind prepared outputs',
  t => exerciseSharedCache(t));
test('shared Maven dependencies reject modified bytes and indirect paths',
  t => exerciseSharedCache(t, true));

async function exercise(t, negative, modern = false) {
  const root=await fs.mkdtemp(path.join(os.tmpdir(),'whist-compiler-reuse-'));
  t.after(()=>fs.rm(root,{recursive:true,force:true}));
  const script=path.join(root,'exercise.ps1');
  await fs.writeFile(script,String.raw`
param($Root,$Scripts,[switch]$Negative,[switch]$Modern)
$ErrorActionPreference='Stop'
. (Join-Path $Scripts 'AtfQualificationSnapshot.ps1')
. (Join-Path $Scripts 'AtfQualificationTiming.ps1')
. (Join-Path $Scripts 'AtfComponentResume.ps1')
. (Join-Path $Scripts 'AtfCompilerIdentity.ps1')
. (Join-Path $Scripts 'AtfComponentMaven.ps1')
. (Join-Path $Scripts 'AtfComponentMavenReuse.ps1')
function Write-Fixture($File,$Text) { $null=New-Item -ItemType Directory -Force (Split-Path -Parent $File); [IO.File]::WriteAllText($File,$Text) }
function Expect($Condition,$Message) { if(!$Condition){throw $Message} }
$build=Join-Path $Root ('whist-component-suites-'+('a'*32))
$target=Join-Path $Root ('whist-component-suites-'+('b'*32))
$chain=Join-Path $Root ('whist-component-suites-'+('c'*32))
$previous=Join-Path $Root 'previous'
$next=Join-Path $Root 'next'
foreach($folder in @($build,$target,$chain,$previous,$next)){ $null=New-Item -ItemType Directory $folder }
$java=Join-Path $Root 'jdk/bin/java.exe';$maven=Join-Path $Root 'maven/bin/mvn.cmd'
foreach($name in @('bin/java.exe','bin/javac.exe','release','lib/modules','bin/server/jvm.dll')) { Write-Fixture (Join-Path $Root "jdk/$name") 'fixed tool' }
Write-Fixture $maven 'fixed Maven';Write-Fixture (Join-Path $Root 'maven/conf/settings.xml') '<settings/>'
$source=Join-Path $Root 'source.json'
$rows=@(@{path='demo/src/main/Probe.java';sha256=('a'*64)},@{path='README.md';sha256=('b'*64)})
Write-AtfComponentJson $source $rows
$compiler=Get-AtfComponentCompilerIdentity $source $java $maven
Expect $compiler.eligible 'fixture environment must be reusable'
$repo=Join-Path $build 'maven-repository'
$jar=Join-Path $repo 'dep.jar';$pom=Join-Path $repo 'dep.pom'
$class=Join-Path $build 'project/demo/target/classes/Probe.class'
$resource=Join-Path $build 'project/demo/target/test-classes/case.txt'
Write-Fixture $jar 'dependency';Write-Fixture $pom '<project/>';Write-Fixture $class 'bytecode';Write-Fixture $resource 'resource'
$classpath=Join-Path $build 'component-classpath.txt';Write-Fixture $classpath $jar
$manifest=Join-Path $build 'compiler-source-inputs.json';Copy-Item $source $manifest
$coldSealCost=$null
$sealedFingerprint=Get-AtfComponentMavenFingerprint $build $repo @('demo') -Measurement ([ref]$coldSealCost)
$receipt=[ordered]@{schemaVersion=2;identity=$compiler.identity;repo='maven-repository';compilerFingerprint=$compiler.compilerFingerprint
 toolFingerprint=$compiler.toolFingerprint;inputManifestSha256=(Get-FileHash $manifest).Hash.ToLowerInvariant()
 buildFingerprint=$sealedFingerprint;classpathSha256=(Get-FileHash $classpath).Hash}
$receiptFile=Join-Path $build 'component-maven.json';Write-AtfComponentJson $receiptFile $receipt
function Point($Directory,$Workspace) {
 if(!$Modern){Write-AtfComponentJson (Join-Path $Directory 'component-workspace.json') @{schemaVersion=1;path=$Workspace};return}
 Copy-Item $manifest (Join-Path $Directory 'source-inputs.json')
 Write-Fixture (Join-Path $Directory 'release-inputs.json') (ConvertTo-Json -InputObject @(@{path='artifacts/index.json';sha256=('f'*64)}))
 $snapshot=[pscustomobject]@{source=[IO.File]::ReadAllText((Join-Path $Directory 'source-inputs.json'));release=[IO.File]::ReadAllText((Join-Path $Directory 'release-inputs.json'))}
 Write-AtfComponentWorkspace $Directory $Workspace $snapshot
}
Point $previous $build
$decision=@{}
function Borrow { Read-AtfBorrowedComponentMaven $previous $target $compiler.identity @('demo') $Root -Decision $decision }
$outcomes=[Collections.Generic.List[string]]::new()
$warmAdmission=[ordered]@{elapsedMs=$null;fingerprint='';sameSeal=$false}
if(!$Negative) {
 $warmClock=[Diagnostics.Stopwatch]::StartNew()
 $warmPrepared=Read-AtfPreparedComponentMaven $build $compiler.identity @('demo')
 $warmClock.Stop()
 Expect ($null -ne $warmPrepared) 'the sealed compiler receipt must admit its complete cold output'
 Expect ($warmPrepared.receipt.buildFingerprint -ceq $sealedFingerprint) 'cold seal and warm admission must preserve the same output identity'
 $warmAdmission=[ordered]@{elapsedMs=$warmClock.Elapsed.TotalMilliseconds;fingerprint=$warmPrepared.receipt.buildFingerprint;sameSeal=$true}
 $outcomes.Add('cold output seal and warm receipt admission retain the same complete input identity')
 $rows[1].sha256=('c'*64);$rows+=@{path='config/documentation-editions.json';sha256=('d'*64)}
 Write-AtfComponentJson $source $rows
 $new=Get-AtfComponentCompilerIdentity $source $java $maven
 Expect ($new.identity -ceq $compiler.identity) 'editorial changes must preserve compiler identity'
 $borrowed=Borrow
 Expect ($null -ne $borrowed) ('complete compiler output must be reusable: '+$decision.reason)
 try {
  Expect ($borrowed.buildWorkspace -ceq $build) 'classes remain in the verified build workspace'
  Expect (!(Test-Path (Join-Path $target 'project/demo/target'))) 'no duplicate output tree'
  $blocked=$false;try{$other=Open-AtfQualificationWorkspace $build;$other.Dispose()}catch{$blocked=$true}
  Expect $blocked 'the build lease must stay held during consumption'
  Write-AtfComponentMavenReference $target $borrowed $new.identity
 } finally { $borrowed.lease.Dispose() }
 Point $next $target
 $borrowed=Read-AtfBorrowedComponentMaven $next $chain $new.identity @('demo') $Root
 Expect ($null -ne $borrowed) 'reference chains must resolve to the original build'
 $borrowed.lease.Dispose()
 $outcomes.Add('documentation preserves compiler identity, output bytes and a leased reference chain')
 Expect ($decision.status -ceq 'REUSED') 'successful admission must explain reuse'
 if($Modern){$outcomes.Add('modern emitted pointer and qualified context admit the original sealed compiler')}
} else {
 if($Modern) {
  $pointerFile=Join-Path $previous 'component-workspace.json';$originalPointer=[IO.File]::ReadAllText($pointerFile)
  foreach($mutation in @('missing-context','foreign-source','foreign-release','catalog','identity','extra','unknown-schema','downgraded-context')) {
   $changed=$originalPointer|ConvertFrom-Json
   switch($mutation) {
    'missing-context' {$changed.PSObject.Properties.Remove('qualificationContext')}
    'foreign-source' {$changed.qualificationContext.sourceSha256=('d'*64)}
    'foreign-release' {$changed.qualificationContext.releaseSha256=('d'*64)}
    'catalog' {$changed.qualificationContext.catalogSha256=('d'*64)}
    'identity' {$changed.qualificationContext.identitySha256=('d'*64)}
    'extra' {$changed.qualificationContext|Add-Member -NotePropertyName foreign -NotePropertyValue 'unbound'}
    'unknown-schema' {$changed.schemaVersion=3}
    'downgraded-context' {$changed.schemaVersion=1}
   }
   Write-AtfComponentJson $pointerFile $changed
   Expect ($null -eq (Borrow)) "modern pointer accepted: $mutation"
   Expect ($decision.status -ceq 'REFUSED' -and $decision.reason) 'modern refusal must be observable'
  }
  Write-Fixture $pointerFile $originalPointer
  $bound=Join-Path $previous 'source-inputs.json';$originalBound=[IO.File]::ReadAllText($bound)
  Write-Fixture $bound '[]'
  Expect ($null -eq (Borrow)) 'altered bound inventory accepted'
  Write-Fixture $bound $originalBound
  $outcomes.Add('modern context omissions, foreign identities, schemas and changed inventories are refused before borrowing')
 }
 foreach($file in @('demo/src/main/Probe.java','pom.xml','lib/api.jar','module/src/test/resources/README.md','unknown.bin')) {
  $changed=@(@{path=$file;sha256=('e'*64)})
  Write-Fixture $source (ConvertTo-Json -InputObject $changed -Compress)
  $new=Get-AtfComponentCompilerIdentity $source $java $maven
  Expect ($new.identity -cne $compiler.identity) "changed compiler input accepted: $file"
 }
 Copy-Item $manifest $source
 foreach($file in @($java,(Join-Path $Root 'jdk/lib/modules'),(Join-Path $Root 'maven/conf/settings.xml'))) {
  $before=[IO.File]::ReadAllText($file);Write-Fixture $file 'changed tool'
  Expect ((Get-AtfComponentCompilerIdentity $source $java $maven).identity -cne $compiler.identity) 'tool/config change accepted'
  Write-Fixture $file $before
 }
 foreach($file in @($class,$resource,$jar,$pom)) {
  $before=[IO.File]::ReadAllText($file);Write-Fixture $file 'changed output'
  Expect ($null -eq (Borrow)) "altered output accepted: $file";Write-Fixture $file $before
 }
 $saved=[IO.File]::ReadAllText($receiptFile)
 foreach($field in @('identity','compilerFingerprint','toolFingerprint','inputManifestSha256','buildFingerprint','schemaVersion')) {
  $bad=$saved|ConvertFrom-Json;$bad.$field=if($field -eq 'schemaVersion'){99}else{'foreign'}
  Write-AtfComponentJson $receiptFile $bad
  Expect ($null -eq (Borrow)) "foreign receipt accepted: $field";Write-Fixture $receiptFile $saved
 }
 Write-Fixture $classpath 'foreign classpath'
 Expect ($null -eq (Borrow)) 'altered classpath accepted';Write-Fixture $classpath $jar
 $outside=Join-Path $Root 'foreign.jar';Write-Fixture $outside 'foreign';Write-Fixture $classpath $outside
 $bad=$saved|ConvertFrom-Json;$bad.classpathSha256=(Get-FileHash $classpath).Hash;Write-AtfComponentJson $receiptFile $bad
 Expect ($null -eq (Borrow)) 'foreign classpath accepted with a matching text hash'
 Write-Fixture $classpath $jar;Write-Fixture $receiptFile $saved
 $lock=Open-AtfQualificationWorkspace $build
 try { Expect ($null -eq (Borrow)) 'busy compilation workspace accepted' } finally {$lock.Dispose()}
 Point $previous $Root
 Expect ($null -eq (Borrow)) 'workspace outside the configured perimeter accepted'
 Point $previous $build
 $file=Join-Path $build 'project/demo/target/classes/nested';$foreign=Join-Path $Root 'foreign-classes'
 $null=New-Item -ItemType Directory $foreign
 $null=New-Item -ItemType Junction -Path $file -Target $foreign
 try { Expect ($null -eq (Borrow)) 'indirect class directory accepted' } finally { [IO.Directory]::Delete($file) }
 Remove-Item -LiteralPath $classpath
 $partial=Read-AtfPreparedComponentMaven $build $compiler.identity @('demo')
 Expect ($null -ne $partial -and !$partial.classpathReady) 'missing classpath must preserve owned compilation only'
 Expect ($null -eq (Borrow)) 'incomplete classpath must not be borrowed'
 Write-Fixture $classpath $jar
 $restored=Borrow
 Expect ($null -ne $restored) ('restored classpath must admit the original compilation again: '+$decision.reason)
 $restored.lease.Dispose()
 Point $previous (Join-Path $Root ('whist-component-suites-'+('d'*32)))
 Expect ($null -eq (Borrow)) 'cleaned compiler workspace must trigger cold preparation'
 Point $previous $build
 Remove-Item -LiteralPath $class
 Expect ($null -eq (Borrow)) 'missing bytecode accepted'
 $outcomes.Add('changed sources, tools, outputs, foreign receipts, classpaths, locks and links are rejected')
}
@{outcomes=$outcomes.ToArray();coldWarm=[ordered]@{profile='isolated synthetic compiler fixture; no Maven invocation';
 coldSealMs=($coldSealCost.totalTicks*1000.0/$coldSealCost.frequency);coldHashedFiles=$coldSealCost.hashedFiles
 coldObservedBytes=$coldSealCost.observedBytes;coldIdentity=$sealedFingerprint;warmAdmissionMs=$warmAdmission.elapsedMs
 warmIdentity=$warmAdmission.fingerprint;sameSeal=$warmAdmission.sameSeal}}|ConvertTo-Json -Depth 6 -Compress
`);
  return runFixtureProcess('pwsh',['-NoProfile','-NonInteractive','-File',script,root,
    path.resolve(import.meta.dirname,'../../scripts'),...(negative?['-Negative']:[]),...(modern?['-Modern']:[])],{
    fixture:'compiler-reuse-'+(negative?'negative':'nominal')+(modern?'-modern':'-legacy'),
    env:{...process.env,MAVEN_ARGS:'',JAVACMD:'',MAVEN_OPTS:''}
  });
}

test('documentation preserves verified compilation without copying the repository or classes', async t=>{
  const output=await exercise(t,false),result=JSON.parse(output.trim().split(/\r?\n/).at(-1));
  assert.match(output,/documentation preserves compiler identity/);
  assert.match(output,/cold output seal and warm receipt admission/);
  assert.equal(result.coldWarm.profile,'isolated synthetic compiler fixture; no Maven invocation');
  assert.equal(result.coldWarm.coldHashedFiles,4);
  assert.equal(result.coldWarm.sameSeal,true);
  assert.equal(result.coldWarm.coldIdentity,result.coldWarm.warmIdentity);
  console.log('Compiler cold/warm admission observations: '+JSON.stringify(result.coldWarm));
});
test('changed compiler inputs and unverified workspaces reject compilation reuse', async t=>{
  assert.match(await exercise(t,true),/changed sources, tools, outputs/);
});

test('modern qualified pointers reuse the emitted compiler contract and reference chain',async t=>{
  const output=await exercise(t,false,true);process.stdout.write(output);
  assert.match(output,/modern emitted pointer and qualified context/);
});

test('modern foreign contexts and incomplete outputs retain explicit refusal reasons',async t=>{
  const output=await exercise(t,true,true);process.stdout.write(output);
  assert.match(output,/modern context omissions, foreign identities/);
  assert.match(output,/changed sources, tools, outputs/);
});
