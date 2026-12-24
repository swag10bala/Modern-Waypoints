# Compila o Modern Waypoints (Fabric/Ornithe 1.8.9) com nomes MCP e traduz pros nomes do OneClient (calamus intermediary).
# Defina ORNITHE_TOOLS se a pasta tools estiver em outro lugar. Precisa antes: tools\minecraft-1.8.9-named.jar, tools\mappings-1.8.9.tiny, tools\libs.txt, tools\tiny-remapper-fat.jar
$ErrorActionPreference = 'Stop'
$root  = $PSScriptRoot
$tools = if ($env:ORNITHE_TOOLS) { $env:ORNITHE_TOOLS } else { Join-Path (Split-Path $root) 'tools' }
$named = Join-Path $tools 'minecraft-1.8.9-named.jar'
$maps  = Join-Path $tools 'mappings-1.8.9.tiny'
$libs  = Get-Content (Join-Path $tools 'libs.txt')
$remapper = Join-Path $tools 'tiny-remapper-fat.jar'

$out = Join-Path $root 'build'
if (Test-Path $out) { Remove-Item $out -Recurse -Force }
$classes = Join-Path $out 'classes'
New-Item -ItemType Directory -Force $classes | Out-Null

$cp = (@($named) + $libs) -join ';'
$sources = (Get-ChildItem (Join-Path $root 'src\main\java') -Recurse -Filter '*.java').FullName
& javac --release 8 -encoding UTF-8 -nowarn -proc:none -cp $cp -d $classes $sources
if ($LASTEXITCODE -ne 0) { throw 'javac falhou' }

$devJar = Join-Path $out 'waypoints-dev.jar'
& jar --create --file $devJar -C $classes .
if ($LASTEXITCODE -ne 0) { throw 'jar falhou' }

$finalJar = Join-Path $out 'ModernWaypoints-fabric-1.8.9.jar'
& java -jar $remapper $devJar $finalJar $maps named intermediary $named @libs --mixin
if ($LASTEXITCODE -ne 0) { throw 'tiny-remapper falhou' }

# Recursos (fabric.mod.json, mixins, traducoes) vao sem traducao de nomes.
& jar --update --file $finalJar -C (Join-Path $root 'src\main\resources') .
if ($LASTEXITCODE -ne 0) { throw 'jar update falhou' }
Write-Output "OK $finalJar"
