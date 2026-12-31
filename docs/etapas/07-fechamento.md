# Relatório Técnico — Etapa 07: Fechamento do SecQuest 1.0 (uso diário)

---

## Identificação

| Campo                 | Informação                                                    |
| --------------------- | ------------------------------------------------------------- |
| **Título do Projeto** | SecQuest — fechamento da versão 1.0 para uso diário            |
| **Data de Execução**  | 22 de Dezembro de 2026                                        |
| **Responsável**       | Galdino                                                       |
| **Ambiente**          | Windows 11, JDK 21, PowerShell 5.1 e Agendador de Tarefas do Windows |
| **Status**            | Concluída. O Galdino conferiu a 05B no app real (PC e celular); o início automático foi instalado em 22/12/2026, o disparo ao entrar no Windows foi testado por ele em 30/12/2026 (app no ar sozinho); o reinício após falha, o `-Remover` e a atualização do pacote com a tarefa instalada continuam sem teste (ver seção 4) |

---

## 1. Objetivo

> Deixar o app pronto para o uso diário com o que já existe, registrar a conferência no app real, corrigir o roteiro de uso do README e preparar o início automático com o Windows. Esta etapa não tem migração, não muda o backend nem o frontend e não toca no banco.

**Escopo da 1.0:** registro de atividades com cronômetro, missões do dia, ofensiva e bloqueio semanal, circuitos, Loja (badges e bônus de XP), 50 conquistas, 20 avatares e ranks, e uso no PC e no celular. Ficam **fora** de propósito (seção 6): quiz, trilha de aprendizado, aviso diário, servidor próprio e backup automático. Não há tela, botão nem texto que prometa essas funções.

---

## 2. O que foi implementado

| Onde | O que mudou |
| ---- | ----------- |
| `docs/etapas/05b-arte-conquistas-badges.md` e `docs/paridade-prototipo.md` | A conferência da 05B no app real (PC e celular, PWA atualizado, 22/12/2026: correto, sem problemas) substituiu o "não conferido". Nota nova **V6** na matriz. |
| `docs/paridade-prototipo.md` | Os 15 itens `Verificar` da 03B **continuam `Verificar`**: o Galdino respondeu "sim" sem listar os códigos. A contagem por status não mudou (Igual 75, Verificar 15, Fora 3, A6 pendente na 05C, Divergente 0, Falta 0). |
| `README.md` | Linha da Etapa 07 na tabela; parágrafo da 1.0 e seção **Fora da 1.0 / Futuro** (cada item com o que o destrava); explicação de que o número 06 fica reservado para o quiz e a trilha; seção **5.11** (subir, parar e atualizar, com a ordem correta escrita uma vez); seção **5.12** (início automático); aviso do backup da Etapa 04 reescrito. |
| `docs/etapas/04`, `05` e `05b` | "Etapa 06: quiz e trilha" virou "atualização futura: quiz e trilha". Nenhuma etapa foi renumerada e nenhuma tag foi mexida. |
| `scripts/inicio-automatico.ps1` | Script novo, com as ações `-Instalar`, `-Remover`, `-Status`, `-Iniciar` e `-Parar` (e `-Executar`, de uso interno, que a tarefa chama). |

**O script de início automático:**

- **Tarefa `SecQuest`**, do seu usuário, disparada ao entrar no Windows, **sem administrador** (`RunLevel Limited`). Se o Windows exigir administrador, o script para, mostra o erro e **não tenta contornar** (código de saída 3).
- **Ação:** a tarefa roda o PowerShell oculto com `inicio-automatico.ps1 -Executar -Java "<caminho completo do java.exe>"`; o caminho é resolvido na hora de instalar (`JAVA_HOME` ou `java.exe` do PATH), porque o Agendador não herda o PATH do mesmo jeito. O `-Executar` roda `javaw -jar backend\target\secquest-backend-<versão>.jar` (sem console) com a pasta de trabalho `backend`, que é de onde o Spring Boot já lê `config\application-local.properties`. **A tarefa não tem senha** (nem na linha de comando, nem em variável de ambiente).
- **Logs fora do repositório:** `%LOCALAPPDATA%\SecQuest\logs\secquest.log` (saída normal) e `secquest.erro.log` (saída de erro); a cada início cada um vira `secquest.anterior.log` e `secquest.erro.anterior.log` (só esses quatro).
- **Reinício:** até 3 tentativas, com 1 minuto de intervalo (a intenção é o Agendador reiniciar quando o `-Executar` termina com código diferente de 0, que é o código de saída do java; esse comportamento do Agendador **não foi testado** nesta etapa).
- **Uma instância só:** se a 8080 estiver ocupada, o `-Executar` e o `-Iniciar` avisam e não fazem nada; a tarefa também não aceita duas execuções ao mesmo tempo (`MultipleInstances IgnoreNew`).
- **`-Parar` só pelo identificador:** o `-Executar` grava o PID do java em `%LOCALAPPDATA%\SecQuest\secquest.pid`. O `-Parar` confere que o PID existe e que a linha de comando tem o jar do SecQuest, para a tarefa (para o Agendador não contar como falha e reiniciar) e depois encerra esse PID. O que estiver na 8080 e **não** tiver sido iniciado pela tarefa não é tocado. Não há `Stop-Process -Name` nem `taskkill /IM`.
- **Tailscale:** o script não o toca; o `tailscale serve --bg` já fica guardado nele.

---

## 3. Como rodar

O roteiro completo (subir, parar, a ordem correta para atualizar e o início automático) está no **README, seções 5.11 e 5.12**. Ele fica escrito só lá.

Resumo para instalar o início automático (feito em 22/12/2026; para refazer, depois de ler o script):

```powershell
.\scripts\inicio-automatico.ps1 -Status      # só lê
.\scripts\inicio-automatico.ps1 -Instalar    # cria a tarefa, não inicia nada
.\scripts\inicio-automatico.ps1 -Status      # tarefa "Ready", porta livre
```

Para subir agora, com o `.jar` antigo parado: `-Iniciar`. Para testar de verdade: saia do Windows e entre de novo, ou reinicie.

---

## 4. Como testar

| Verificação | Resultado |
| ----------- | --------- |
| Sintaxe de `inicio-automatico.ps1` (analisador do PowerShell) | Sem erros. |
| `-Status` | Sem tarefa instalada, mostra "não instalada", a porta, os caminhos dos logs, o jar e o java. Só lê. |
| `-Executar` com um jar de mentira (JDK 21, porta de teste 18080, pasta de dados em área temporária) | Saída padrão e saída de erro caem no mesmo `secquest.log`; o código de saída do java (3) volta como código do script; na segunda execução o log vira `secquest.anterior.log`; o PID é gravado e apagado no fim. |
| `-Parar` com o jar de mentira em execução | Encerrou o java pelo PID gravado; o PID gravado era do `java.exe` (um primeiro teste pegou o `conhost` filho do `cmd`, e isso foi corrigido). O processo e o arquivo de PID sumiram. Sem PID da tarefa, não para nada. |
| Porta ocupada (servidor de teste na 18080) | `-Executar` e `-Iniciar` avisam e não sobem outra instância (código 0). |
| **Instalação real** (`-Instalar`, sem administrador, 22/12/2026) | Tarefa `SecQuest` criada, estado `Ready`. Lida de volta: usuário `Test_`, logon interativo, nível de execução `Limited`, gatilho "ao entrar" do mesmo usuário, `RestartCount` 3, `RestartInterval` 1 minuto, sem limite de tempo, `MultipleInstances IgnoreNew`. Ação: PowerShell oculto com `inicio-automatico.ps1 -Executar -Java "<caminho completo do java.exe>"` e pasta de trabalho `backend`. **Nenhuma ocorrência de `password`, `senha` ou `pwd` na definição da tarefa.** |
| **`-Iniciar` real com a 8080 livre** | O app subiu pela tarefa em cerca de 10 segundos (`Started SecquestApplication in 7.812 seconds` no log). O `-Status` disse "ocupada pelo app iniciado pela tarefa" e deu o PID; `GET /api/saude` respondeu 200 (`status` ok, `banco` ok, versão 0.1.0). O arquivo de PID existe e aponta para um `java`. O `secquest.log` tem 51 linhas e **0 linhas com `password` ou `senha`**. O app achou `backend\config` iniciado pela tarefa (a conexão com o banco funcionou). |
| **Estado da 8080 no teste** | Estava livre (a instância manual do Galdino não estava no ar), então não houve instância para trocar. O teste usou só leituras (GET). |
| **Disparo ao entrar no Windows** (teste do Galdino, 30/12/2026) | Depois de reiniciar, o app subiu sozinho: `/api/saude` respondeu 200 no PC (`localhost:8080`) e no celular. Uma janela do PowerShell, vazia, ainda aparece (é o `powershell.exe` do Agendador; o `javaw` não tem janela). |
| **Janela fechada com o app real** (Galdino, 31/12/2026) | Ele fechou a janela do PowerShell e o app continuou funcionando. Leitura somente de 31/12/2026: `-Status` com a tarefa `Ready`, resultado `3221225786` (`0xC000013A`), 8080 "ocupada pelo app iniciado pela tarefa" (PID 15012, igual ao do arquivo de PID), nenhum `powershell.exe` da tarefa vivo, `javaw` sem janela. |
| **Ainda NÃO testado** | O **reinício automático após falha** do Agendador (e, com a janela fechada, ele nem se aplica: ver abaixo); o **`-Remover`**; e a **atualização do pacote com a tarefa instalada** (`-Parar`, `gerar-pacote.ps1`, `-Iniciar`). |
| Fora do teste real | As demonstrações das portas 8081 e 8082 e o cluster temporário não foram tocados. Os testes com o jar de mentira usaram a porta 18080 e uma pasta temporária. |

### Defeito encontrado depois de reiniciar o Windows: janela CMD vazia (30/12/2026)

- **O que o Galdino viu:** depois de reiniciar, apareceu um CMD vazio e o servidor pareceu não ter subido. Na verdade subiu: os logs de 29/12 e 30/12 mostram banco conectado, Flyway sem migração nova, `Tomcat started on port 8080` e `Started SecquestApplication`, sem nenhum `ERROR`. O CMD era a janela que segurava o `java.exe` (a saída ia para o arquivo, por isso ficava sem texto), e **fechá-la mataria o servidor**. O script prometia janela oculta.
- **Diagnóstico (só leitura):** o app da tarefa estava no ar (PID 15676, dono da 8080, `/api/saude` 200). O `cmd.exe` da tarefa (`cmd /d /s /c ""java.exe" -jar ... >> secquest.log 2>&1"`) era pai do `java.exe` e tinha um `conhost.exe` filho, ou seja, o `java.exe` era um programa de console dentro de um console. A chave `HKCU:\Console\%%Startup` existe **sem** `DelegationConsole` nem `DelegationTerminal`, isto é, "deixar o Windows decidir"; no Windows 11 atual isso costuma resultar no Windows Terminal como terminal padrão. O processo `PowerShell` da tarefa (pai do `cmd`) já tinha terminado (resultado `0xC000013A`, console encerrado) e o app seguiu órfão, com a tarefa em `Ready`.
- **Causa: provável, não reproduzida.** Quando o terminal padrão é o Windows Terminal, o pedido de "janela oculta" do `Start-Process` pode ser ignorado e o console do `cmd`/`java` aparece. Na hora do diagnóstico a janela do `cmd` já estava invisível (`IsWindowVisible` falso e `MainWindowHandle` 0), então **não consegui reproduzir a janela visível**; o que está confirmado é que havia um console (`cmd.exe` + `conhost.exe`) em volta do java.
- **Correção (`fix`, commit `6f87f9f`):** o `-Executar` não usa mais `cmd.exe`. Inicia o `javaw.exe` (pasta do `java.exe` gravado na tarefa) direto, com `Start-Process -WindowStyle Hidden -PassThru` e `-RedirectStandardOutput secquest.log -RedirectStandardError secquest.erro.log`. O PID gravado é o do próprio `javaw`; o código que procurava o filho do `cmd` (e ignorava o `conhost`) foi removido. Cada log tem sua versão anterior. Se não houver `javaw.exe`, escreve no log e sai com código 2. O `-Status` lista os quatro logs. **Efeito colateral:** o `Start-Process` recria o `secquest.log` do zero, então as linhas que o script escrevia antes da partida ("tarefa iniciada") não ficam no log de uma execução bem-sucedida; ficam as linhas de recusa (porta ocupada) e a do código de saída no fim.
- **Testado com o jar de mentira** (porta 18080, pasta temporária): entre os processos novos, só o PowerShell do wrapper (e o `conhost` dele), e o `javaw`; **nenhum `cmd.exe` nem `conhost.exe` do app**; `MainWindowHandle` 0; saída normal no `secquest.log` e erro no `secquest.erro.log`; PID gravado = PID do `javaw`; `-Parar` o encerra pelo número e apaga o PID; código 3 repassado; segunda execução gira os dois logs; com a porta ocupada, `-Executar` e `-Iniciar` avisam e não sobem outra instância (código 0).
- **Testado no app real:** `-Parar` (encerrou o PID 15676 pelo identificador gravado, 8080 liberada) e `-Iniciar` (subiu em cerca de 10 s). Depois: `-Status` com a 8080 "ocupada pelo app iniciado pela tarefa" (PID 15060), `/api/saude` 200, processo `javaw` com `MainWindowHandle` 0, **sem `cmd.exe` com redirecionamento para o log**, `secquest.erro.log` vazio e 0 ocorrências de `ERROR`, `password` ou `senha` nos logs. Isso também fechou a lacuna "`-Parar` com a tarefa real".
- **Resultado do reinício (Galdino, 30/12/2026):** o app subiu sozinho e `/api/saude` respondeu no PC e no celular. A janela do `cmd` sumiu, mas uma janela vazia do `powershell.exe` do Agendador ainda aparece (o `-WindowStyle Hidden` do PowerShell só esconde o console depois de criado; com o Windows Terminal como padrão o pedido pode ser ignorado). **Decisão do Galdino: aceita a janela; nada foi corrigido.** Em 31/12/2026 ele a fechou com o app real e o app continuou funcionando.
- **Efeito de fechar a janela (leitura do script):** ela é o processo que espera o app terminar. Fechada, a tarefa fica `Ready` com resultado `0xC000013A`, mas o app segue no ar, o arquivo de PID continua válido, o `-Status` acha o dono da 8080 e o `-Parar` encerra o app pelo PID (só pula o `Stop-ScheduledTask`). **Inconsistência:** sem o processo que espera, o Agendador não vê o app cair e o reinício após falha deixa de valer; o `-Iniciar` só funciona com a 8080 livre. **Proposta (não implementada):** o `-Status` avisar "tarefa Ready com o app no ar: janela fechada, sem reinício automático", ou o `-Executar` rodar sem console próprio (por exemplo, a ação da tarefa chamar o script por um iniciador sem console).
- **Ainda sem teste:** o reinício automático após falha, o `-Remover` e a atualização do pacote com a tarefa instalada.

---

## 5. Decisões tomadas

| # | Decisão |
| - | ------- |
| 1 | **A 1.0 é a Etapa 07.** O número 06 fica reservado para o quiz e a trilha; as menções antigas a "Etapa 06" nos documentos viraram "atualização futura". |
| 2 | **Ficam fora da 1.0, de propósito:** quiz, trilha, aviso diário, servidor próprio, backup automático e os ícones do app (05C). Nada disso foi implementado e nenhuma tela promete essas funções. |
| 3 | **Só se documenta o que foi conferido.** Os 15 itens `Verificar` da 03B ficam como estão até o Galdino listar os testados. |
| 4 | **A ordem para atualizar o app fica escrita uma vez** (README 5.11); as outras seções apontam para ela. |
| 5 | **O aviso de backup da Etapa 04 foi reescrito:** V1 a V8 já estão no banco real; em atualizações com migração nova, o backup antes continua sendo o procedimento seguro. |
| 6 | **Agendador de Tarefas, não serviço do Windows.** Uma tarefa ao entrar no Windows roda como o próprio usuário, sem administrador. |
| 7 | **O script de início chama a si mesmo (`-Executar`)** para poder guardar o log, girar o log anterior e anotar o PID, o que uma ação simples do Agendador (`java -jar`) não faz. |
| 8 | **Log fora do repositório** e só os dois últimos; **sem senha na tarefa**: a configuração do banco continua no arquivo não versionado de `backend\config`. |
| 9 | **Reinício limitado** a 3 tentativas com 1 minuto de intervalo, e só quando o app sai com erro. |

---

## 6. O que ficou de fora

- **Quiz e trilha de aprendizado** (atualização futura): dependem de o Galdino decidir conteúdo e formato.
- **Aviso diário (notificação)** (atualização futura): depende de o Galdino decidir horário e canal.
- **Servidor próprio (notebook)** (atualização futura): depende de o Galdino preparar o equipamento.
- **Backup automático** (atualização futura): depende de o Galdino decidir onde guardar e a frequência. Hoje o backup é manual (README 5.9).
- **Etapa 05C, ícones do app (PWA, item A6):** dependem das imagens finais do Galdino; não bloqueiam a 1.0. O troféu continua o do protótipo.
- **Os 15 itens `Verificar` da 03B:** continuam assim até o Galdino listar os que testou.
- **Do início automático, ainda sem teste real:** o disparo ao entrar no Windows, o reinício automático após falha, o `-Remover` e a atualização do pacote com a tarefa instalada (`-Parar`, `gerar-pacote.ps1`, `-Iniciar`). O Galdino confere ao reiniciar o Windows e na próxima atualização.
- **Faxina (Parte E):** nada trivial a corrigir. Achados, sem mudança:
  - Nenhum `TODO` nem `FIXME` no código nem nos documentos.
  - Nenhuma imagem sem uso em `frontend/src/arte`, `frontend/src/arte/loja` e `frontend/public` (todas importadas ou referenciadas); o `icone-trophy.svg` fica.
  - As 289 classes de `index.css` estão em uso (as que parecem sem uso, como `cat-*`, `t40` e `t48`, são montadas no código).
  - As menções a "provisório" que sobram são história correta dos documentos das Etapas 05 e 05B e do item A4 da matriz ("arte provisória do protótipo"). A linha 158 do documento da Etapa 04 fala de planos de arte final da época; é história e não foi alterada.

---

## 7. Próxima etapa

**Etapa 05C:** os ícones do app (PWA), quando o Galdino entregar as imagens. Depois, as atualizações futuras que ele decidir: quiz e trilha, aviso diário, servidor próprio e backup automático. A tag `etapa-07` só será criada depois da conferência do Galdino.

---

## Conceitos para revisar

1. **Agendador de Tarefas contra serviço do Windows.** Um serviço roda sem usuário logado, desde a inicialização do Windows, e precisa de instalação com administrador e de um programa que fale o protocolo de serviços do Windows (um `java -jar` comum não fala). Uma tarefa do Agendador é mais simples: ao entrar, roda um programa comum como o seu usuário, sem administrador. O custo é que só sobe depois do logon. É parecido com a diferença entre um servidor de aplicação em Java instalado como daemon e um `main` que você dispara no início da sessão.
2. **Por que o Windows trava um `.jar` em execução e o Linux não.** O Windows abre o arquivo com bloqueio de compartilhamento: enquanto a JVM mantém o `.jar` aberto (ela o lê por demanda, via `ClassLoader`), nenhum outro processo consegue apagar ou sobrescrever o arquivo. No Linux, o nome do arquivo e o conteúdo são coisas separadas: apagar ou substituir o arquivo só remove o nome, e o processo que o tinha aberto continua lendo o conteúdo antigo. Por isso, no Windows, a ordem é parar, gerar e subir de novo.
3. **Log fora do repositório e tarefa sem senha.** O log contém caminhos, nomes de máquina e, às vezes, trechos de erro com dados; um `git add .` distraído o levaria ao Git, e um segredo ou um dado pessoal enviado ao GitHub não se recolhe. O mesmo vale para a senha: se ela estivesse na linha de comando da tarefa, apareceria na lista de processos e no Agendador; se estivesse em variável de ambiente da tarefa, ficaria guardada na definição dela. Mantendo-a só no `application-local.properties`, que o Git ignora e o `.jar` não contém, há um único lugar com o segredo (o `Properties` do Java, lido a partir da pasta de trabalho).
4. **Reiniciar após falha contra loop infinito de reinício.** Reiniciar um app que caiu resolve falhas passageiras (o banco ainda não subiu no logon, por exemplo). Se o erro é permanente (configuração errada, porta ocupada), reiniciar sem limite só enche o log e gasta CPU; por isso o limite de 3 tentativas com 1 minuto entre elas, e só quando o código de saída é diferente de 0. É a mesma ideia de um `retry` com limite e *backoff* em Java, em vez de um `while (true)`.

---

*Documento do projeto SecQuest — Portfólio Galdino*
