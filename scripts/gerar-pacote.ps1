<#
  Gera o pacote completo do SecQuest: um único .jar com a API e a tela.

  Uso (na raiz do repositório):   .\scripts\gerar-pacote.ps1
  Resultado:                      backend\target\secquest-backend-<versão>.jar

  Passos: npm ci, npm run lint, npm run build (frontend) e mvnw -Pempacotar clean package (backend).
  O perfil Maven "empacotar" copia frontend\dist para dentro do jar, em static\.
  No fim, confere que o jar tem a tela e NÃO tem application-local.properties.
#>
$ErrorActionPreference = 'Stop'
$raiz = Split-Path -Parent $PSScriptRoot

function Executar([string]$descricao, [scriptblock]$comando) {
    Write-Host "==> $descricao" -ForegroundColor Cyan
    # npm e mvn escrevem avisos em stderr; quem decide se falhou é o código de saída.
    $ErrorActionPreference = 'Continue'
    & $comando
    $ErrorActionPreference = 'Stop'
    if ($LASTEXITCODE -ne 0) { throw "Falhou: $descricao (código $LASTEXITCODE)" }
}

if (-not $env:JAVA_HOME -and -not (Get-Command java -ErrorAction SilentlyContinue)) {
    throw 'Java não encontrado. Instale o JDK 21 e confira com: java -version'
}

Push-Location (Join-Path $raiz 'frontend')
try {
    Executar 'npm ci'        { npm ci }
    Executar 'npm run lint'  { npm run lint }
    Executar 'npm run build' { npm run build }
} finally { Pop-Location }

if (-not (Test-Path (Join-Path $raiz 'frontend\dist\index.html'))) {
    throw 'frontend\dist\index.html não existe: o build do frontend não gerou a tela.'
}

Push-Location (Join-Path $raiz 'backend')
try {
    # clean apaga target\, inclusive artefatos antigos; package roda os testes (H2) com a tela no classpath.
    Executar 'mvnw -Pempacotar clean package' { .\mvnw.cmd -Pempacotar clean package }
} finally { Pop-Location }

$jar = Get-ChildItem (Join-Path $raiz 'backend\target') -Filter 'secquest-backend-*.jar' |
    Where-Object { $_.Name -notlike '*-plain.jar' } | Select-Object -First 1
if (-not $jar) { throw 'O .jar não foi gerado em backend\target.' }

Write-Host '==> Conferindo o conteúdo do jar' -ForegroundColor Cyan
$entradas = & jar tf $jar.FullName
if (-not ($entradas -contains 'BOOT-INF/classes/static/index.html')) {
    throw 'O jar não contém a tela (static/index.html).'
}
if ($entradas | Where-Object { $_ -like '*application-local*' }) {
    throw 'O jar contém application-local.properties: não distribua este pacote.'
}

Write-Host "Pacote pronto: $($jar.FullName)" -ForegroundColor Green
Write-Host 'Para subir (na pasta backend):  java -jar target\' -NoNewline
Write-Host $jar.Name
