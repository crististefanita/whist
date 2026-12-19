param([string]$Attempt='native-01',[string[]]$Cases=@())
$ErrorActionPreference='Stop'
$r='C:/work/3/whist/rag-0340'
$src='C:/work/3/whist/feedback-live-en'
$out=Join-Path $r $Attempt
New-Item -ItemType Directory -Path $out|Out-Null
$adb='C:/Users/Cristi/AppData/Local/Android/Sdk/platform-tools/adb.exe'
$serial='127.0.0.1:5555'
$transport=@('-H','192.168.56.1','-P','5038','-s',$serial)
$socket='tcp:192.168.56.1:5038'
$leasePath=if(Test-Path 'C:/work/whist_back/android-ui-lease.json'){'C:/work/whist_back/android-ui-lease.json'}else{'C:/work/3/whist/android-ui-lease.json'}
$app='ro.whistlab.app'
$apk="$r/apk/WhistLab-0.34.0.apk"
$deadline=[DateTimeOffset]::UtcNow.AddMinutes(25)
. "$src/scripts/AtfDeviceLease.ps1"
while(!(Test-Path "$r/signed-apk.json")){
    if([DateTimeOffset]::UtcNow -gt $deadline){throw 'Signed candidate unavailable'}
    Start-Sleep -Seconds 8
}
$signed=Get-Content "$r/signed-apk.json" -Raw|ConvertFrom-Json
if($signed.status -cne 'PASS' -or (Get-FileHash $apk).Hash -ine $signed.sha256){throw 'Candidate identity differs'}
while($true){
    try {$lease=New-AtfDeviceLease $leasePath $serial 'Whist 0.34.0 focused native Android' $out; break}
    catch {
        if($_.Exception.Message -notmatch 'already leased' -or [DateTimeOffset]::UtcNow -gt $deadline){throw}
        Start-Sleep -Seconds 15
    }
}
$remote="/data/local/tmp/whist-$lease"
$adapter="$src/scripts/Invoke-AtfAndroidDisposableUser.ps1"
$isol=@{RunRoot=$out;Serial=$serial;AdbExecutable=$adb;LeasePath=$leasePath;LeaseId=$lease;ServerSocket=$socket;OwnershipJournal="$out/ownership.json";ExistingTransportOnly=$true;AdbCommandTimeoutSeconds=120}
$prepared=$false
$displayChanged=$false
$results=[ordered]@{}
$script:systemWaits=0
function Device {
    Get-AtfActiveDeviceLease $leasePath $lease $serial | Out-Null
    $value=& $adb @transport @args
    if($LASTEXITCODE){throw "Device exit $LASTEXITCODE at $($args -join ' '): $value"}
    ($value -join "`n").Trim()
}
function Observe([string]$File='latest'){
    for($i=0;$i -lt 6;$i++){
        try {
            $dump=Device shell "rm -f $remote.xml && uiautomator dump $remote.xml"
            if($dump -notmatch 'dumped to:'){throw "No fresh hierarchy was published: $dump"}
            Device pull "$remote.xml" "$out/$File.xml"|Out-Null
            [xml]$view=[IO.File]::ReadAllText("$out/$File.xml",[Text.UTF8Encoding]::new($false,$true))
            return ,$view
        } catch { if($i -eq 5){throw}; Start-Sleep -Milliseconds (350*($i+1)) }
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
    for($retry=0;$retry -lt 4;$retry++){
        try {
            if($retry -eq 0){Device shell am force-stop --user $user $app|Out-Null}
            $launch=Device shell am start -W --user $user -n "$app/.MainActivity" --es debug_language $lang
            Add-Content -LiteralPath "$out/activity-readiness.log" -Value $launch
            for($focusAttempt=0;$focusAttempt -lt 6;$focusAttempt++){
                if((Device shell "dumpsys window windows | grep mCurrentFocus") -match 'ro\.whistlab\.app/') {return}
                Start-Sleep -Seconds 2
            }
            throw 'The Whist activity did not gain foreground focus'
        } catch {
            if($retry -eq 3 -or $_.Exception.Message -notmatch 'Broken pipe|Failure calling service activity|DeadObjectException|did not gain foreground focus') {throw}
            Add-Content -LiteralPath "$out/activity-readiness.log" -Value $_.Exception.Message
            Start-Sleep -Seconds (4*($retry+1))
        }
    }
}
function Select-Spinner([string]$label,[string]$value){
    $option='^'+[regex]::Escape($value)+'$'
    for($attempt=0;$attempt -lt 3;$attempt++){
        $view=Observe
        $openOption=$view.SelectNodes('//node')|Where-Object {$_.text -cmatch $option -and $_.class -eq 'android.widget.CheckedTextView'}|Select-Object -First 1
        if($openOption){Tap $openOption;return}
        $named=$view.SelectNodes('//node')|Where-Object {$_.package -eq $app -and
            $_.class -eq 'android.widget.Spinner' -and $_.'content-desc' -like "$label*"}|Select-Object -First 1
        if(!$named){throw "Missing spinner $label"}
        Tap $named
        try{
            Tap (Await-Node $option 16)
            return
        } catch {
            if($attempt -eq 2){throw}
            Add-Content -LiteralPath "$out/activity-readiness.log" -Value "No visible $label option after tap $($attempt+1)"
        }
    }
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
function Compact-Case([string]$key,[string]$lang){
    $ro=$lang -ceq 'RO'
    $new=if($ro){'Joc nou'}else{'New game'}
    $players=if($ro){'Jucători'}else{'Players'}
    $modes=if($ro){'Varianta de joc'}else{'Game type'}
    $mode=if($ro){'Românesc (1–8–1)'}else{'Romanian (1–8–1)'}
    $start=if($ro){'Începe partida'}else{'Start game'}
    $bidText=if($ro){'Licitează'}else{'Place bid'}
    $legal='(?:^|\. )(?:Legal card|Carte legală)'
    Start-Whist $lang
    Tap (Await-Node ('^'+$new+'$') 55)
    Select-Spinner $players '5'
    Select-Spinner $modes $mode
    Tap (Await-Node ('^'+$start+'$'))
    $bid=Await-Node ('^'+$bidText+'$') 60
    Tap $bid
    $null=Await-Node $legal 60
    $first=Capture "$key-first"
    $card=Find $first $legal
    $initial=Box $card
    $hand=Find $first '^(?:Your hand|Your cards|Cărțile tale), '
    if(!$hand){throw 'The private hand is missing from the hierarchy'}
    $handBox=Box $hand
    $center=[int](($handBox[0]+$handBox[2])/2)
    Device shell input swipe $center 1100 $center 725 360|Out-Null
    $second=Capture "$key-scroll"
    $visible=Box (Find $second $legal)
    $delta=$visible[3]-$visible[1]-($initial[3]-$initial[1])
    if(($initial[2]-$initial[0]) -ne ($visible[2]-$visible[0])){throw 'The comparison uses different horizontal card visibility'}
    $evidence=@('first','scroll'|ForEach-Object {Pair "$key-$_"})
    $fullHeight=$visible[3]-$visible[1]
    $complete=$fullHeight -ge 261 -and $initial[3]-$initial[1] -eq $fullHeight
    [ordered]@{status=if($complete){'PASS'}else{'FAIL'};language=$lang;seats=5;fontScale=1.3;
        firstCard=$initial;scrolledCard=$visible;firstHandViewport=$handBox;revealedHeightPx=$delta;
        firstViewportClippingDemonstrated=$delta -gt 0;firstViewportComplete=$complete;expectedMinimumHeightPx=261;evidence=$evidence}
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
    [IO.File]::WriteAllText("$out/display-before.json",([ordered]@{leaseId=$lease;size=$oldSize;density=$oldDensity;observedSize=$size;observedDensity=$density}|ConvertTo-Json)+[char]10)
    $displayChanged=$true
    Device shell wm size 720x1280|Out-Null
    Device shell wm density 360|Out-Null
    Device shell settings --user $user put system font_scale 1.3|Out-Null
    $measuredSize=Device shell wm size
    $measuredDensity=Device shell wm density
    $font=Device shell settings --user $user get system font_scale
    $effectiveDensity=if($measuredDensity -match '(?m)^Override density: (\d+)$'){$Matches[1]}
        elseif($measuredDensity -match '(?m)^Physical density: (\d+)$'){$Matches[1]}else{''}
    [IO.File]::WriteAllText("$out/display-verified.json",([ordered]@{
        api=$api;size=$measuredSize;density=$measuredDensity;effectiveDensity=$effectiveDensity;fontScale=$font
    }|ConvertTo-Json)+[char]10)
    if($api -ne '28' -or $measuredSize -notmatch 'Override size: 720x1280' -or
        $effectiveDensity -ne '360' -or $font -ne '1.3'){throw 'Native profile could not be established'}
    foreach($lang in 'EN','RO'){
        foreach($key in @("compact-face-5-$lang")){
            if($Cases.Count -and $key -cnotin $Cases){continue}
            try {
                "$key started at $([DateTimeOffset]::Now)"
                $results[$key]=Compact-Case $key $lang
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
            Device shell rm -f "$remote.xml" "$remote.png"|Out-Null
            & $adapter @isol -Phase Teardown|Out-Null
        }
    }finally{Remove-AtfDeviceLease $leasePath $lease}
}
$passed=@($results.Values|Where-Object status -eq 'PASS').Count
[IO.File]::WriteAllText("$out/receipt.json",([ordered]@{status=if($passed -eq $results.Count){'PASS'}else{'PARTIAL'};
    version=$signed.version;apkSha256=$signed.sha256;api=$api;profile='720x1280@360';observed=$results.Count;passed=$passed;
    cleanupSha256=(Get-FileHash "$out/data-isolation-cleanup.json").Hash.ToLowerInvariant()}|ConvertTo-Json)+[char]10)
