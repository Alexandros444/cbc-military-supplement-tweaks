# Compiles against jars you already have installed, so no Gradle or downloads are needed.
#
#   .\build.ps1 -Mods "path\to\instance\mods"
#
# -Mods       mods folder with Create, Create Big Cannons, CBC Military Supplement and their dependencies
# -Libraries  launcher libraries folder containing NeoForge 21.1.x (default: Modrinth App)
# -Jdk        JDK 21 or newer (default: newest Eclipse Adoptium install)
param(
    [Parameter(Mandatory)][string]$Mods,
    [string]$Libraries = "$env:APPDATA\ModrinthApp\meta\libraries",
    [string]$Jdk = (Get-ChildItem 'C:\Program Files\Eclipse Adoptium' -Directory | Sort-Object Name | Select-Object -Last 1).FullName
)
$ErrorActionPreference = 'Stop'
$libs = $Libraries
$build = Join-Path $PSScriptRoot 'build'
$classes = Join-Path $build 'classes'
if (Test-Path $classes) { Remove-Item $classes -Recurse -Force -Confirm:$false }
New-Item -ItemType Directory -Force $classes, "$build\deps" | Out-Null

function Get-ModJar([string]$pattern) {
    $jar = Get-ChildItem -LiteralPath $Mods | Where-Object { $_.Name -like $pattern } | Select-Object -First 1
    if (-not $jar) { throw "No mod matching $pattern in $Mods" }
    $jar.FullName
}
$create = Get-ModJar 'create-1.21.1-*.jar'

# The config library (in ponder) and MixinExtras ship as nested jars.
Add-Type -AssemblyName System.IO.Compression.FileSystem
function Expand-NestedJar([string]$outer, [string]$pattern, [string]$target) {
    $zip = [IO.Compression.ZipFile]::OpenRead($outer)
    $entry = $zip.Entries | Where-Object { $_.Name -like $pattern } | Select-Object -First 1
    [IO.Compression.ZipFileExtensions]::ExtractToFile($entry, $target, $true)
    $zip.Dispose()
}
Expand-NestedJar $create 'ponder-*.jar' "$build\deps\ponder.jar"
$neoforge = (Get-ChildItem "$libs\net\neoforged\neoforge\21.1.*" -Recurse -Filter *-universal.jar | Select-Object -Last 1).FullName
Expand-NestedJar $neoforge 'mixinextras-neoforge-*.jar' "$build\deps\mixinextras.jar"

$cp = @("$build\deps\ponder.jar", "$build\deps\mixinextras.jar", $create)
$cp += 'createbigcannons-*.jar', 'CBC-Military-Supplement-*.jar', 'shaolib-*.jar', 'shaolib_munitions-*.jar', 'ritchiesprojectilelib-*.jar' | ForEach-Object { Get-ModJar $_ }
# The patched NeoForge jar must come before the vanilla one.
$cp += Get-ChildItem "$libs\net\neoforged\neoforge\21.1.*" -Recurse -Filter *.jar | ForEach-Object FullName
$cp += Get-ChildItem "$libs\net\minecraft\client\1.21.1-*" -Recurse -Filter *-srg.jar | ForEach-Object FullName
$cp += Get-ChildItem $libs -Recurse -Filter *.jar | Where-Object { $_.FullName -notmatch '\\net\\(minecraft|neoforged\\neoforge)\\' } | ForEach-Object FullName

$sources = Get-ChildItem "$PSScriptRoot\src\main\java" -Recurse -Filter *.java | ForEach-Object { '"' + $_.FullName.Replace('\', '/') + '"' }
$lines = @('--release 21', '-proc:none', '-nowarn', '-encoding UTF-8', ('-d "' + $classes.Replace('\', '/') + '"'), ('-cp "' + ($cp -join ';').Replace('\', '/') + '"')) + $sources
[IO.File]::WriteAllLines("$build\javac.args", $lines)
& "$Jdk\bin\javac.exe" "@$build\javac.args"
if ($LASTEXITCODE) { throw 'Compilation failed' }

Copy-Item "$PSScriptRoot\src\main\resources\*" $classes -Recurse -Force
[IO.File]::WriteAllText("$build\manifest.txt", "MixinConfigs: cbcms_tweaks.mixins.json`n")
$toml = Get-Content "$PSScriptRoot\src\main\resources\META-INF\neoforge.mods.toml" -Raw
$version = [regex]::Match($toml, '(?m)^version = "(.+)"').Groups[1].Value
$jar = "$build\cbcms_tweaks-$version.jar"
& "$Jdk\bin\jar.exe" --create --file $jar --manifest "$build\manifest.txt" -C $classes .
if ($LASTEXITCODE) { throw 'Packaging failed' }
Write-Host "Built $jar"
