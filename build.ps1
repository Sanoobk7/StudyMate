# Offline build of StudyMate.apk using only the Android SDK build-tools and a JDK (no Gradle, no internet).
# Usage:  powershell -ExecutionPolicy Bypass -File build.ps1
param(
  [string]$Sdk = $(if ($env:ANDROID_HOME) { $env:ANDROID_HOME } else { "C:\Program Files (x86)\Android\android-sdk" }),
  [string]$Jdk = $(if ($env:JAVA_HOME) { $env:JAVA_HOME } else { "C:\Program Files\Android\openjdk\jdk-21.0.8" }),
  [string]$Platform = "android-35",
  [string]$BuildTools = "36.0.0"
)
$ErrorActionPreference = 'Stop'
$root = $PSScriptRoot
$src = "$root\app\src\main"
$out = "$root\build"
$bt = "$Sdk\build-tools\$BuildTools"
$jar = "$Sdk\platforms\$Platform\android.jar"
$env:JAVA_HOME = $Jdk
$env:PATH = "$Jdk\bin;$env:PATH"

function Run($exe, [string[]]$argv) {
  $ErrorActionPreference = 'Continue'
  & $exe @argv 2>&1 | ForEach-Object { "$_" }
  if ($LASTEXITCODE -ne 0) { throw "$exe failed ($LASTEXITCODE)" }
}

Remove-Item $out -Recurse -Force -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force "$out\res", "$out\gen", "$out\classes", "$out\dex" | Out-Null

"1/5 compile resources"
Run "$bt\aapt2.exe" @('compile', '--dir', "$src\res", '-o', "$out\res\res.zip")

"2/5 link resources + manifest"
Run "$bt\aapt2.exe" @('link', '-o', "$out\unsigned.apk", '-I', $jar, '--manifest', "$src\AndroidManifest.xml",
  '--java', "$out\gen", '--auto-add-overlay', "$out\res\res.zip")

"3/5 compile Java"
$java = @(Get-ChildItem "$src\java", "$out\gen" -Recurse -Filter *.java | ForEach-Object FullName)
Run "$Jdk\bin\javac.exe" (@('-encoding', 'UTF-8', '--release', '11', '-classpath', $jar, '-d', "$out\classes", '-Xlint:-options') + $java)

"4/5 dex"
$classes = @(Get-ChildItem "$out\classes" -Recurse -Filter *.class | ForEach-Object FullName)
Run "$bt\d8.bat" (@('--release', '--min-api', '26', '--lib', $jar, '--output', "$out\dex") + $classes)
Push-Location "$out\dex"
Run "$Jdk\bin\jar.exe" @('uf', "$out\unsigned.apk", 'classes.dex')
Pop-Location

"5/5 align + sign"
$ks = "$root\debug.keystore"
if (-not (Test-Path $ks)) {
  Run "$Jdk\bin\keytool.exe" @('-genkeypair', '-keystore', $ks, '-storepass', 'android', '-keypass', 'android', '-alias', 'androiddebugkey',
    '-keyalg', 'RSA', '-keysize', '2048', '-validity', '10000', '-dname', 'CN=StudyMate Debug,O=StudyMate,C=VN')
}
Run "$bt\zipalign.exe" @('-f', '-p', '4', "$out\unsigned.apk", "$out\aligned.apk")
Run "$bt\apksigner.bat" @('sign', '--ks', $ks, '--ks-pass', 'pass:android', '--key-pass', 'pass:android', '--out', "$out\StudyMate.apk", "$out\aligned.apk")
Run "$bt\apksigner.bat" @('verify', "$out\StudyMate.apk")
"Built: $out\StudyMate.apk ($([int]((Get-Item "$out\StudyMate.apk").Length/1KB)) KB)"
