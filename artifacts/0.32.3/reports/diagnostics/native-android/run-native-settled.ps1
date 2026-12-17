param([string]$Attempt='native-01',[string[]]$Cases=@())
$ErrorActionPreference='Stop'
$r='C:/work/2/whist/rag-0323'
$src='C:/work/2/whist/feedback-live-en'
if($Attempt -ceq 'native-03'){
    $prior=Get-Content "$r/native-02/observations.json" -Raw|ConvertFrom-Json -AsHashtable
    $failedSeats=@($prior.Keys|Where-Object {$_ -like 'seat-*' -and $prior[$_].status -cne 'PASS'})
    $Cases=@($Cases+$failedSeats|Select-Object -Unique)
}
$out=Join-Path $r $Attempt
New-Item -ItemType Directory -Path $out|Out-Null
$adb='C:/Users/Cristi/AppData/Local/Android/Sdk/platform-tools/adb.exe'
$serial='127.0.0.1:5555'
$transport=@('-H','192.168.56.1','-P','5038','-s',$serial)
$socket='tcp:192.168.56.1:5038'
$leasePath='C:/work/whist_back/android-ui-lease.json'
$app='ro.whistlab.app'
$probe='ro.whistlab.nameprobe'
$apk="$r/apk/WhistLab-0.32.3.apk"
$runner="$r/native-probe-settled/WhistNameProbe.apk"
$deadline=[DateTimeOffset]::UtcNow.AddMinutes(25)
. "$src/scripts/AtfDeviceLease.ps1"
while(!(Test-Path "$r/signed-apk.json")){
    if([DateTimeOffset]::UtcNow -gt $deadline){throw 'Signed candidate unavailable'}
    Start-Sleep -Seconds 8
}
$signed=Get-Content "$r/signed-apk.json" -Raw|ConvertFrom-Json
if($signed.status -cne 'PASS' -or (Get-FileHash $apk).Hash -ine $signed.sha256){throw 'Candidate identity differs'}
while($true){
    try {$lease=New-AtfDeviceLease $leasePath $serial 'Whist 0.32.3 focused native Android' $out; break}
    catch {
        if($_.Exception.Message -notmatch 'already leased' -or [DateTimeOffset]::UtcNow -gt $deadline){throw}
        Start-Sleep -Seconds 15
    }
}
$remote="/data/local/tmp/whist-$lease"
$adapter="$src/scripts/Invoke-AtfAndroidDisposableUser.ps1"
$isol=@{RunRoot=$out;Serial=$serial;AdbExecutable=$adb;LeasePath=$leasePath;LeaseId=$lease;ServerSocket=$socket;OwnershipJournal="$out/ownership.json";ExistingTransportOnly=$true;AdbCommandTimeoutSeconds=45}
$prepared=$false
$displayChanged=$false
$installedProbe=$false
$results=[ordered]@{}
$script:systemWaits=0
if($Attempt -ceq 'native-05'){
    $baseline=Get-Content "$r/native-02/observations.json" -Raw|ConvertFrom-Json -AsHashtable
    $recent=Get-Content "$r/native-04/observations.json" -Raw|ConvertFrom-Json -AsHashtable
    $casesToRetry=@($baseline.Keys|Where-Object {$_ -like 'seat-*' -and
        $baseline[$_].status -cne 'PASS' -and $recent[$_].status -cne 'PASS'})
    $Cases=@($Cases+$casesToRetry|Select-Object -Unique)
}
function Device {
    Get-AtfActiveDeviceLease $leasePath $lease $serial | Out-Null
    $value=& $adb @transport @args
    if($LASTEXITCODE){throw "Device exit $LASTEXITCODE at $($args -join ' '): $value"}
    ($value -join "`n").Trim()
}
function Observe([string]$File='latest'){
    for($i=0;$i -lt 3;$i++){
        try {
            Device shell "rm -f $remote.xml && uiautomator dump $remote.xml"|Out-Null
            Device pull "$remote.xml" "$out/$File.xml"|Out-Null
            [xml]$view=[IO.File]::ReadAllText("$out/$File.xml",[Text.UTF8Encoding]::new($false,$true))
            return ,$view
        } catch { if($i -eq 2){throw}; Start-Sleep -Milliseconds 250 }
    }
}
function Find($view,[string]$pattern){
    $view.SelectNodes('//node')|Where-Object {$_.package -eq $app -and
        ($_.text -cmatch $pattern -or $_.'content-desc' -cmatch $pattern)}|Select-Object -First 1
}
function Box($node){
    if(!$node -or $node.bounds -notmatch '^\[(\d+),(\d+)\]\[(\d+),(\d+)\]$'){throw 'UI element has no measured bounds'}
    @([int]$Matches[1],[int]$Matches[2],[int]$Matches[3],[int]$Matches[4])
}
function Tap($node){
    $box=Box $node
    Device shell input tap ([int](($box[0]+$box[2])/2)) ([int](($box[1]+$box[3])/2))|Out-Null
}
function Await-Node([string]$pattern,[int]$seconds=35){
    $until=[DateTimeOffset]::UtcNow.AddSeconds($seconds)
    do{
        $view=Observe
        $node=Find $view $pattern
        if($node){return $node}
        $systemAnr=@($view.SelectNodes('//node')|Where-Object {$_.package -ceq 'android' -and $_.text -ceq "System UI isn't responding"})
        if($systemAnr.Count -eq 1 -and $script:systemWaits -lt 3){
            $wait=@($view.SelectNodes('//node')|Where-Object {$_.package -ceq 'android' -and $_.text -ceq 'Wait'})
            if($wait.Count -eq 1){
                Tap $wait[0]
                $script:systemWaits++
                Start-Sleep -Milliseconds 800
                continue
            }
        }
        if($pattern -cmatch 'Next hand|Mâna următoare' -and $script:scoreSwipes -lt 6){
            Device shell input swipe 370 1060 370 380 340|Out-Null
            $script:scoreSwipes++
        }
    }while([DateTimeOffset]::UtcNow -lt $until)
    throw "Accessible state did not appear: $pattern"
}
function Capture([string]$key){
    $view=Observe $key
    Device shell screencap -p "$remote.png"|Out-Null
    Device pull "$remote.png" "$out/$key.png"|Out-Null
    $view
}
function Pair([string]$key){
    [ordered]@{xml="$key.xml";png="$key.png";xmlSha256=(Get-FileHash "$out/$key.xml").Hash.ToLowerInvariant();
        pngSha256=(Get-FileHash "$out/$key.png").Hash.ToLowerInvariant()}
}
function Start-Whist([string]$lang){
    Device shell am force-stop --user $user $app|Out-Null
    Device shell am start -W --user $user -n "$app/.MainActivity" --es debug_language $lang|Out-Null
}
function Select-Spinner([string]$label,[string]$value){
    $before=Observe
    $named=$before.SelectNodes('//node')|Where-Object {$_.package -eq $app -and
        $_.class -eq 'android.widget.Spinner' -and $_.'content-desc' -like "$label*"}|Select-Object -First 1
    if(!$named){throw "Missing spinner $label"}
    Tap $named
    Tap (Await-Node ('^'+[regex]::Escape($value)+'$') 12)
}
function Frames($view) {
    $result=@{}
    foreach($node in $view.SelectNodes('//node')){
        if($node.package -eq $app -and $node.class -eq 'android.widget.LinearLayout' -and
            $node.'content-desc' -cmatch '^(.+?)\. (?:Bid|Licitat) '){$result[$Matches[1]]=$node.bounds}
    }
    $result
}
function ActorNodes($view){
    $view.SelectNodes('//node')|Where-Object {$_.package -eq $app -and $_.class -eq 'android.widget.LinearLayout' -and
        $_.'content-desc' -cmatch '\. (BID NOW|PLAY NOW|LICITEAZĂ ACUM|JOACĂ ACUM)(?:\.|$)'}
}
function Save-Results {
    [IO.File]::WriteAllText("$out/observations.json",($results|ConvertTo-Json -Depth 12)+[char]10)
}
function Table-Case([string]$key,[string]$lang,[int]$count){
    $script:scoreSwipes=0
    $ro=$lang -eq 'RO'
    $new=if($ro){'Joc nou'}else{'New game'}
    $players=if($ro){'Jucători'}else{'Players'}
    $modes=if($ro){'Varianta de joc'}else{'Game type'}
    $mode=if($ro){'Românesc (1–8–1)'}else{'Romanian (1–8–1)'}
    $start=if($ro){'Începe partida'}else{'Start game'}
    $bidText=if($ro){'Licitează'}else{'Place bid'}
    $autoText=if($ro){'Joacă automat mâna curentă'}else{'Auto-play this hand'}
    $score=if($ro){'Mână încheiată'}else{'Hand complete'}
    $next=if($ro){'Mâna următoare'}else{'Next hand'}
    Start-Whist $lang
    Tap (Await-Node ('^'+$new+'$'))
    Select-Spinner $players ([string]$count)
    # The Romanian profile makes the first two hands short at each accepted seat count.
    Select-Spinner $modes $mode
    Tap (Await-Node ('^'+$start+'$'))
    $null=Await-Node ('^'+$bidText+'$') 60
    $before=Capture "$key-bid"
    $anchors=Frames $before
    $beforeBadge=@(ActorNodes $before)
    if($anchors.Count -ne $count -or $beforeBadge.Count -ne 1){throw "Bidding has $($anchors.Count) visible seats and $($beforeBadge.Count) badges"}
    Tap (Find $before ('^'+$bidText+'$'))
    $human='(?:^|\. )(?:Legal card|Carte legală)'
    $null=Await-Node $human 60
    $play=Capture "$key-play"
    $playAnchors=Frames $play
    $playBadge=@(ActorNodes $play)
    if($playAnchors.Count -ne $count -or $playBadge.Count -ne 1){throw "Play has $($playAnchors.Count) seats and $($playBadge.Count) badges"}
    foreach($seat in $anchors.Keys){if($anchors[$seat] -cne $playAnchors[$seat]){throw "Seat changed position: $seat"}}
    $card=Find $play $human
    $box=Box $card
    if($box[2] -le $box[0] -or $box[3] -le $box[1]){throw 'Legal card has no usable bounds'}
    Tap $card
    Await-Score $score
    $manual=Capture "$key-manual-score"
    if(@(ActorNodes $manual).Count){throw 'Actor badge visible on manual result'}
    Tap (Await-Node ('^'+$next+'$'))
    $null=Await-Node ('^'+$bidText+'$')
    $toggle=Find (Observe) ('^'+$autoText+'$')
    if(!$toggle){$toggle=Await-Node '^(AutoGame|Joc automat|Joc Automat)$' 8}
    Tap $toggle
    Await-Score $score
    $auto=Capture "$key-auto-score"
    if(@(ActorNodes $auto).Count){throw 'Actor badge visible on automatic result'}
    Tap (Await-Node ('^'+$next+'$'))
    $null=Await-Node ('^'+$bidText+'$')
    $return=Capture "$key-return"
    if(!(Find $return ('^'+$autoText+'$'))){throw 'AutoGame did not return to an available manual bid'}
    [ordered]@{status='PASS';seats=$count;language=$lang;fontScale=1.3;anchors=$anchors;legalCardBounds=$box;
        manualBadgeCount=$beforeBadge.Count+$playBadge.Count;scoreBadgeCount=0;scoreSwipes=$script:scoreSwipes;scope='bid, play, one-hand AutoGame and returned control';
        evidence=@('bid','play','manual-score','auto-score','return'|ForEach-Object {Pair "$key-$_"})}
}
function Await-Score([string]$score){
    $until=[DateTimeOffset]::UtcNow.AddSeconds(70)
    do{
        $current=Observe
        if(Find $current ('^'+$score+'$')){return}
        $close=Find $current '^(CLOSE|ÎNCHIDE)$'
        if($close){Tap $close}
    }while([DateTimeOffset]::UtcNow -lt $until)
    throw 'Hand did not end on the native score'
}
function Name-Case([string]$key,[string]$lang){
    if(!$installedProbe){throw 'The native input runner is unavailable'}
    $actual=Device shell am instrument --user $user -w -e profile $user -e language $lang "$probe/.NameProbe"
    [IO.File]::WriteAllText("$out/$key-instrumentation.log",$actual+[char]10)
    if($actual -notmatch 'INSTRUMENTATION_CODE: -1' -or
       $actual -notmatch 'acceptedCodePoints=10' -or $actual -notmatch 'selectionAndFocus=PASS'){throw $actual}
    Start-Whist $lang
    $prefix=if($lang -eq 'RO'){'Numele tău: '}else{'Your name: '}
    $null=Await-Node ('^'+$prefix+'.+')
    $home=Capture "$key-home"
    $name=(Find $home ('^'+$prefix)).'content-desc'.Substring($prefix.Length)
    $codePoints=0
    for($i=0;$i -lt $name.Length;$i++){if([char]::IsHighSurrogate($name[$i])){$i++};$codePoints++}
    if($codePoints -ne 10 -or $name.Length -ne 20){throw 'Unicode value did not persist across activity restart'}
    [ordered]@{status='PASS';language=$lang;fontScale=1.3;name=$name;codePoints=$codePoints;utf16Units=$name.Length;
        evidence=@(Pair "$key-home");instrumentation="$key-instrumentation.log"}
}
try{
    & $adapter @isol -Phase Prepare -ApkPath $apk -ApkSha256 $signed.sha256|Out-Null
    $prepared=$true
    $ready=Get-Content "$out/data-isolation-ready.json" -Raw|ConvertFrom-Json
    $user=[string]$ready.testUserId
    if((Device shell am get-current-user) -cne $user -or $ready.installedApkSha256 -cne $signed.sha256){throw 'APK or profile admission failed'}
    $api=Device shell getprop ro.build.version.sdk
    $size=Device shell wm size
    $density=Device shell wm density
    $oldSize=if($size -match '(?m)^Override size: (\d+x\d+)$'){$Matches[1]}else{'reset'}
    $oldDensity=if($density -match '(?m)^Override density: (\d+)$'){$Matches[1]}else{'reset'}
    $displayChanged=$true
    Device shell wm size 720x1280|Out-Null
    Device shell wm density 360|Out-Null
    Device shell settings --user $user put system font_scale 1.3|Out-Null
    if((Device shell wm size) -notmatch 'Override size: 720x1280' -or
        (Device shell wm density) -notmatch 'Override density: 360' -or
        (Device shell settings --user $user get system font_scale) -ne '1.3'){throw 'Native profile could not be established'}
    if(Test-Path $runner){
        Device install --no-streaming -t --user $user $runner|Out-Null
        $installedProbe=$true
    }
    foreach($lang in 'EN','RO'){
        foreach($key in @("name-$lang","seat-3-$lang","seat-4-$lang","seat-5-$lang","seat-6-$lang")){
            if($Cases.Count -and $key -cnotin $Cases){continue}
            try {
                "$key started at $([DateTimeOffset]::Now)"
                $results[$key]=if($key -match '^seat-(\d)'){Table-Case $key $lang ([int]$Matches[1])}else{Name-Case $key $lang}
            }catch{
                $results[$key]=[ordered]@{status='FAIL';error=$_.Exception.Message}
                try{Capture "$key-failure"|Out-Null; $results[$key].evidence=@(Pair "$key-failure")}catch{}
            }
            Save-Results
            "$key $($results[$key].status)"
        }
    }
}finally{
    try{
        if($prepared){
            if($displayChanged){Device shell wm size $oldSize|Out-Null; Device shell wm density $oldDensity|Out-Null}
            if($installedProbe){Device shell pm uninstall --user $user $probe|Out-Null}
            Device shell rm -f "$remote.xml" "$remote.png"|Out-Null
            & $adapter @isol -Phase Teardown|Out-Null
        }
    }finally{Remove-AtfDeviceLease $leasePath $lease}
}
$passed=@($results.Values|Where-Object status -eq 'PASS').Count
[IO.File]::WriteAllText("$out/receipt.json",([ordered]@{status=if($passed -eq $results.Count){'PASS'}else{'PARTIAL'};
    version=$signed.version;apkSha256=$signed.sha256;api=$api;profile='720x1280@360';observed=$results.Count;passed=$passed;
    cleanupSha256=(Get-FileHash "$out/data-isolation-cleanup.json").Hash.ToLowerInvariant()}|ConvertTo-Json)+[char]10)
