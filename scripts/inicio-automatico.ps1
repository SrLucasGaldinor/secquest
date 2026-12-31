<#
  Início automático do SecQuest com o Windows, pelo Agendador de Tarefas.

  Uso (PowerShell, na raiz do repositório; não precisa de administrador):
    .\scripts\inicio-automatico.ps1 -Instalar   cria a tarefa "SecQuest" (ao entrar no Windows)
    .\scripts\inicio-automatico.ps1 -Remover    apaga a tarefa (não apaga jar, banco nem logs)
    .\scripts\inicio-automatico.ps1 -Status     mostra a tarefa, a porta 8080 e os logs (só lê)
    .\scripts\inicio-automatico.ps1 -Iniciar    inicia agora (não faz nada se a 8080 já estiver ocupada)
    .\scripts\inicio-automatico.ps1 -Parar      encerra SÓ o app que a tarefa iniciou, pelo identificador

  A tarefa roda: javaw -jar backend\target\secquest-backend-<versão>.jar (javaw.exe fica na pasta do
  java.exe e não cria janela de console; o java.exe criaria), com a pasta de trabalho
  backend (é de lá que o Spring Boot lê config\application-local.properties, como hoje).
  Nada de senha na tarefa: a senha do banco continua só no arquivo não versionado.

  A tarefa chama este mesmo script com -Executar (uso interno). Ele:
    - confere se a 8080 está livre (senão, não sobe uma segunda instância);
    - guarda os logs da execução anterior (secquest.anterior.log e secquest.erro.anterior.log) e começa
      logs novos em %LOCALAPPDATA%\SecQuest\logs (fora do repositório): a saída normal do app vai para
      secquest.log e a de erro para secquest.erro.log;
    - anota o PID do próprio javaw em %LOCALAPPDATA%\SecQuest\secquest.pid e espera o app terminar;
    - devolve o código de saída do app: se for diferente de 0, o Agendador tenta de novo
      (até 3 vezes, com 1 minuto de intervalo).

  Este script nunca usa Stop-Process por nome nem taskkill /IM, e não mexe no Tailscale.

  Parâmetros -Jar, -Trabalho, -DadosApp e -Porta existem só para testar o próprio script
  com um jar de mentira; não use com -Instalar. (-Java é o caminho do java.exe, que o -Instalar grava na tarefa.)
#>
[CmdletBinding()]
param(
    [switch]$Instalar,
    [switch]$Remover,
    [switch]$Status,
    [switch]$Iniciar,
    [switch]$Parar,
    [switch]$Executar,
    [string]$Java,
    [string]$Jar,
    [string]$Trabalho,
    [string]$DadosApp,
    [int]$Porta = 8080
)
$ErrorActionPreference = 'Stop'

$NomeDaTarefa = 'SecQuest'
$raiz = Split-Path -Parent $PSScriptRoot
if (-not $Trabalho) { $Trabalho = Join-Path $raiz 'backend' }
if (-not $DadosApp) { $DadosApp = Join-Path $env:LOCALAPPDATA 'SecQuest' }
$PastaLogs = Join-Path $DadosApp 'logs'
$ArquivoLog = Join-Path $PastaLogs 'secquest.log'
$ArquivoLogAnterior = Join-Path $PastaLogs 'secquest.anterior.log'
$ArquivoLogErro = Join-Path $PastaLogs 'secquest.erro.log'
$ArquivoLogErroAnterior = Join-Path $PastaLogs 'secquest.erro.anterior.log'
$ArquivoPid = Join-Path $DadosApp 'secquest.pid'
$modoTeste = [bool]($Jar -or $PSBoundParameters.ContainsKey('Trabalho') -or $PSBoundParameters.ContainsKey('DadosApp') -or $PSBoundParameters.ContainsKey('Porta'))

$acoes = @($Instalar, $Remover, $Status, $Iniciar, $Parar, $Executar) | Where-Object { $_ }
if ($acoes.Count -ne 1) {
    Write-Host 'Escolha uma ação: -Instalar, -Remover, -Status, -Iniciar ou -Parar.' -ForegroundColor Yellow
    exit 1
}
if ($Instalar -and $modoTeste) {
    Write-Host 'Os parâmetros de teste não valem com -Instalar.' -ForegroundColor Red
    exit 1
}

function Get-DonoDaPorta([int]$porta) {
    $c = Get-NetTCPConnection -State Listen -LocalPort $porta -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($c) { return [int]$c.OwningProcess }
    return $null
}

function Get-Tarefa {
    Get-ScheduledTask -TaskName $NomeDaTarefa -ErrorAction SilentlyContinue
}

function Get-JarDoApp {
    if ($Jar) { return $Jar }
    $alvo = Join-Path $raiz 'backend\target'
    $achado = Get-ChildItem $alvo -Filter 'secquest-backend-*.jar' -ErrorAction SilentlyContinue |
        Where-Object { $_.Name -notlike '*-plain.jar' } | Select-Object -First 1
    if (-not $achado) { return $null }
    return $achado.FullName
}

function Get-JavaDoApp {
    if ($Java) { return $Java }
    if ($env:JAVA_HOME -and (Test-Path (Join-Path $env:JAVA_HOME 'bin\java.exe'))) {
        return (Join-Path $env:JAVA_HOME 'bin\java.exe')
    }
    $cmd = Get-Command java.exe -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($cmd) { return $cmd.Source }
    return $null
}

# O PID guardado só vale se o processo ainda existe, é um java e foi iniciado com o jar do SecQuest.
function Get-PidDoApp {
    if (-not (Test-Path $ArquivoPid)) { return $null }
    $texto = (Get-Content $ArquivoPid -ErrorAction SilentlyContinue | Select-Object -First 1)
    $idApp = 0
    if (-not [int]::TryParse($texto, [ref]$idApp)) { return $null }
    $p = Get-CimInstance Win32_Process -Filter "ProcessId = $idApp" -ErrorAction SilentlyContinue
    if (-not $p) { return $null }
    if ($p.CommandLine -notlike '*secquest-backend*' -and -not ($Jar -and $p.CommandLine -like "*$Jar*")) { return $null }
    return $idApp
}

function Escrever-NoLog([string]$texto) {
    $linha = '[{0}] inicio-automatico: {1}' -f (Get-Date -Format 'yyyy-MM-dd HH:mm:ss'), $texto
    [IO.File]::AppendAllText($ArquivoLog, $linha + [Environment]::NewLine, (New-Object Text.UTF8Encoding $false))
}

# ----- -Executar (chamado pela tarefa) -----
if ($Executar) {
    New-Item -ItemType Directory -Force $PastaLogs | Out-Null
    if (Test-Path $ArquivoLog) { Move-Item -LiteralPath $ArquivoLog -Destination $ArquivoLogAnterior -Force }
    Escrever-NoLog 'tarefa iniciada'
    $dono = Get-DonoDaPorta $Porta
    if ($dono) {
        Escrever-NoLog "a porta $Porta ja esta ocupada (PID $dono): nao sobe outra instancia."
        exit 0
    }
    $javaExe = Get-JavaDoApp
    $jarApp = Get-JarDoApp
    if (-not $javaExe -or -not (Test-Path $javaExe)) { Escrever-NoLog 'java.exe nao encontrado.'; exit 2 }
    if (-not $jarApp -or -not (Test-Path $jarApp)) { Escrever-NoLog 'jar nao encontrado em backend\target (rode scripts\gerar-pacote.ps1).'; exit 2 }
    if (-not $modoTeste -and -not (Test-Path (Join-Path $Trabalho 'config\application-local.properties'))) {
        Escrever-NoLog 'aviso: backend\config\application-local.properties nao existe; o app depende das variaveis SECQUEST_DB_*.'
    }
    # javaw.exe (mesma pasta do java.exe) não cria console: nenhuma janela, mesmo com o Windows Terminal como padrão.
    $javawExe = Join-Path (Split-Path -Parent $javaExe) 'javaw.exe'
    if (-not (Test-Path $javawExe)) { Escrever-NoLog "javaw.exe nao encontrado ao lado de $javaExe."; exit 2 }
    # Guarda o log de erro anterior; o Start-Process cria o log de saída e o de erro do zero.
    if (Test-Path $ArquivoLogErro) { Move-Item -LiteralPath $ArquivoLogErro -Destination $ArquivoLogErroAnterior -Force }
    $app = Start-Process -FilePath $javawExe -ArgumentList '-jar', ('"{0}"' -f $jarApp) `
        -WorkingDirectory $Trabalho -WindowStyle Hidden -PassThru `
        -RedirectStandardOutput $ArquivoLog -RedirectStandardError $ArquivoLogErro
    $null = $app.Handle   # sem isso o ExitCode pode vir vazio
    # O Start-Process recria secquest.log do zero: o log passa a ter a saída do app e, no fim, a linha do código de saída.
    Set-Content -LiteralPath $ArquivoPid -Value $app.Id -Encoding ASCII
    $app.WaitForExit()
    $codigo = $app.ExitCode
    Remove-Item -LiteralPath $ArquivoPid -ErrorAction SilentlyContinue
    Escrever-NoLog "o app terminou com codigo $codigo"
    exit $codigo
}

# ----- -Status (só lê) -----
if ($Status) {
    $t = Get-Tarefa
    Write-Host "Tarefa '$NomeDaTarefa':" -ForegroundColor Cyan
    if (-not $t) {
        Write-Host '  não instalada (use -Instalar).'
    } else {
        $info = Get-ScheduledTaskInfo -TaskName $NomeDaTarefa
        Write-Host ("  estado: {0}" -f $t.State)
        Write-Host ("  usuário: {0}; disparo: ao entrar no Windows; nível: {1}" -f $t.Principal.UserId, $t.Principal.RunLevel)
        Write-Host ("  última execução: {0}; resultado: {1}" -f $info.LastRunTime, $info.LastTaskResult)
        $acao = $t.Actions | Select-Object -First 1
        Write-Host ("  ação: {0} {1}" -f $acao.Execute, $acao.Arguments)
    }
    $dono = Get-DonoDaPorta $Porta
    $meu = Get-PidDoApp
    Write-Host "Porta ${Porta}:" -ForegroundColor Cyan
    if (-not $dono) { Write-Host '  livre.' }
    elseif ($meu -and $dono -eq $meu) { Write-Host "  ocupada pelo app iniciado pela tarefa (PID $dono)." }
    else { Write-Host "  ocupada pelo PID $dono, que NÃO foi iniciado pela tarefa (este script não mexe nele)." }
    Write-Host 'Logs (fora do repositório):' -ForegroundColor Cyan
    foreach ($a in $ArquivoLog, $ArquivoLogAnterior, $ArquivoLogErro, $ArquivoLogErroAnterior) {
        if (Test-Path $a) { $f = Get-Item $a; Write-Host ("  {0}  ({1} bytes, {2})" -f $a, $f.Length, $f.LastWriteTime) }
        else { Write-Host "  $a  (não existe ainda)" }
    }
    $j = Get-JarDoApp
    Write-Host ('Jar: ' + $(if ($j) { $j } else { 'não encontrado em backend\target (rode scripts\gerar-pacote.ps1)' }))
    $jv = Get-JavaDoApp
    Write-Host ('Java: ' + $(if ($jv) { $jv } else { 'não encontrado' }))
    exit 0
}

# ----- -Instalar -----
if ($Instalar) {
    $javaExe = Get-JavaDoApp
    if (-not $javaExe) { Write-Host 'java.exe não encontrado. Instale o JDK 21 e confira com: java -version' -ForegroundColor Red; exit 1 }
    if (-not (Get-JarDoApp)) { Write-Host 'Jar não encontrado em backend\target. Rode antes: .\scripts\gerar-pacote.ps1' -ForegroundColor Red; exit 1 }
    if (Get-Tarefa) {
        Write-Host "A tarefa '$NomeDaTarefa' já existe. Use -Remover antes, se quiser recriar." -ForegroundColor Yellow
        exit 1
    }
    $usuario = "$env:USERDOMAIN\$env:USERNAME"
    $scriptCompleto = Join-Path $PSScriptRoot 'inicio-automatico.ps1'
    # O Agendador não herda o PATH do mesmo jeito: o caminho completo do java.exe é resolvido agora.
    $argumentos = '-NoProfile -NonInteractive -WindowStyle Hidden -ExecutionPolicy Bypass -File "{0}" -Executar -Java "{1}"' -f $scriptCompleto, $javaExe
    $acao = New-ScheduledTaskAction -Execute "$env:SystemRoot\System32\WindowsPowerShell\v1.0\powershell.exe" `
        -Argument $argumentos -WorkingDirectory $Trabalho
    $gatilho = New-ScheduledTaskTrigger -AtLogOn -User $usuario
    $principal = New-ScheduledTaskPrincipal -UserId $usuario -LogonType Interactive -RunLevel Limited
    $config = New-ScheduledTaskSettingsSet -RestartCount 3 -RestartInterval (New-TimeSpan -Minutes 1) `
        -ExecutionTimeLimit ([TimeSpan]::Zero) -MultipleInstances IgnoreNew `
        -AllowStartIfOnBatteries -DontStopIfGoingOnBatteries -StartWhenAvailable
    try {
        Register-ScheduledTask -TaskName $NomeDaTarefa -Action $acao -Trigger $gatilho -Principal $principal -Settings $config `
            -Description 'Sobe o SecQuest (java -jar backend\target\secquest-backend-*.jar) ao entrar no Windows.' | Out-Null
    } catch {
        Write-Host 'Não foi possível criar a tarefa sem administrador:' -ForegroundColor Red
        Write-Host ('  ' + $_.Exception.Message) -ForegroundColor Red
        Write-Host 'Nada foi criado e este script não tenta contornar. Avise o Galdino.' -ForegroundColor Yellow
        exit 3
    }
    Write-Host "Tarefa '$NomeDaTarefa' criada para ${usuario}: sobe o app ao entrar no Windows." -ForegroundColor Green
    Write-Host 'Ela ainda não iniciou nada agora. Para subir já: .\scripts\inicio-automatico.ps1 -Iniciar'
    exit 0
}

# ----- -Remover -----
if ($Remover) {
    if (-not (Get-Tarefa)) { Write-Host "A tarefa '$NomeDaTarefa' não existe."; exit 0 }
    Unregister-ScheduledTask -TaskName $NomeDaTarefa -Confirm:$false
    Write-Host "Tarefa '$NomeDaTarefa' removida. Jar, banco e logs não foram tocados." -ForegroundColor Green
    if (Get-PidDoApp) { Write-Host 'O app iniciado por ela continua no ar; use -Parar para encerrá-lo (antes de remover, de preferência).' -ForegroundColor Yellow }
    exit 0
}

# ----- -Iniciar -----
if ($Iniciar) {
    $dono = Get-DonoDaPorta $Porta
    if ($dono) {
        Write-Host "A porta $Porta já está ocupada (PID $dono). Não vou iniciar outra instância." -ForegroundColor Yellow
        exit 0
    }
    $t = Get-Tarefa
    if (-not $t) { Write-Host "A tarefa '$NomeDaTarefa' não está instalada. Use -Instalar." -ForegroundColor Yellow; exit 1 }
    if ($t.State -eq 'Running') { Write-Host 'A tarefa já está em execução.' -ForegroundColor Yellow; exit 0 }
    Start-ScheduledTask -TaskName $NomeDaTarefa
    Write-Host 'Tarefa iniciada. Esperando o app responder na porta...' -NoNewline
    for ($i = 0; $i -lt 60; $i++) {
        Start-Sleep -Seconds 2
        if (Get-DonoDaPorta $Porta) { Write-Host ' no ar.' -ForegroundColor Green; exit 0 }
        Write-Host '.' -NoNewline
    }
    Write-Host ' não respondeu em 2 minutos. Veja o log: ' $ArquivoLog -ForegroundColor Yellow
    exit 1
}

# ----- -Parar -----
if ($Parar) {
    $idApp = Get-PidDoApp
    $t = Get-Tarefa
    if (-not $idApp) {
        Write-Host 'A tarefa não tem nenhum app em execução (não há PID dela). Nada foi parado.' -ForegroundColor Yellow
        $dono = Get-DonoDaPorta $Porta
        if ($dono) { Write-Host "A porta $Porta está ocupada pelo PID $dono, que NÃO é da tarefa; este script não mexe nele." }
        if ($t -and $t.State -eq 'Running') { Stop-ScheduledTask -TaskName $NomeDaTarefa }
        exit 0
    }
    # Primeiro a tarefa (assim o Agendador não vê o encerramento como falha e não reinicia), depois o app.
    if ($t -and $t.State -eq 'Running') { Stop-ScheduledTask -TaskName $NomeDaTarefa }
    if (Get-Process -Id $idApp -ErrorAction SilentlyContinue) {
        Stop-Process -Id $idApp -Confirm:$false
        for ($i = 0; $i -lt 30 -and (Get-Process -Id $idApp -ErrorAction SilentlyContinue); $i++) { Start-Sleep -Milliseconds 500 }
    }
    Remove-Item -LiteralPath $ArquivoPid -ErrorAction SilentlyContinue
    Write-Host "App encerrado (PID $idApp, iniciado pela tarefa)." -ForegroundColor Green
    exit 0
}
