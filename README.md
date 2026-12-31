# SecQuest — Monitoramento Gamificado de Estudos

---

## Identificação

| Campo                 | Informação                                                  |
| --------------------- | ----------------------------------------------------------- |
| **Título do Projeto** | SecQuest: app gamificado de estudos de Segurança da Informação |
| **Responsável**       | Galdino                                                     |
| **Ambiente**          | Aplicação local (Windows 11 testado; Linux como roteiro não testado), uso pessoal, sem login |
| **Versão**            | 1.0 (Etapa 07)                                              |
| **Licença**           | Código: MIT ([LICENSE](LICENSE)). Artes: domínio público, CC0 1.0 ([LICENSE-ARTE.md](LICENSE-ARTE.md)) |
| **Status**            | Em uso diário; documentação pública concluída (Etapa 08); dependências atualizadas (Etapa 09); proteção contra requisições de outros sites concluída (Etapa 10) |

---

## Sumário

1. [Finalidade do aplicativo](#1-finalidade-do-aplicativo)
2. [Recursos necessários](#2-recursos-necessários)
3. [Como funciona](#3-como-funciona)
4. [Início rápido](#4-início-rápido)
5. [Instalação passo a passo no Windows 11](#5-instalação-passo-a-passo-no-windows-11)
6. [Uso diário](#6-uso-diário)
7. [Celular (Tailscale e PWA)](#7-celular-tailscale-e-pwa)
8. [Backup, restauração e migração para outra máquina](#8-backup-restauração-e-migração-para-outra-máquina)
9. [Servidor dedicado (Windows e Linux)](#9-servidor-dedicado-windows-e-linux)
10. [Segurança](#10-segurança)
11. [Solução de problemas](#11-solução-de-problemas)
12. [Como testar](#12-como-testar)
13. [API, telas, estrutura e stack](#13-api-telas-estrutura-e-stack)
14. [Etapas e roteiro](#14-etapas-e-roteiro)
15. [O que foi testado e o que não foi](#15-o-que-foi-testado-e-o-que-não-foi)
16. [Licença e créditos](#16-licença-e-créditos)

**Convenções deste documento.** Os comandos são para o PowerShell, salvo quando a seção diz o contrário. Cada comando diz em que pasta roda. Tudo que aparece entre `<` e `>` é um espaço que você preenche (cada um é explicado onde aparece). O marcador **[Não testado]** significa que o passo foi escrito a partir da documentação oficial, mas nunca foi executado neste projeto. Qualquer passo sem esse marcador foi executado e conferido (a seção 15 diz quando e onde).

---

## 1. Finalidade do aplicativo

> O SecQuest é um app pessoal para acompanhar, de forma gamificada, os estudos de Segurança da Informação. Você cadastra atividades, registra sessões de estudo (manualmente ou com cronômetro) e acompanha XP, nível, rank, ofensiva, semana e bloqueio semanal, cumpre as missões do dia, ganha circuitos, gasta-os na Loja (badges e bônus de XP) e desbloqueia 50 conquistas, pelo computador e pelo celular Android (PWA instalado, via Tailscale).

**Para quem:** uma pessoa só, estudando por conta própria. O app foi feito para o autor e é publicado como está, sem garantia.

**O que faz (versão 1.0):**

- atividades por categoria, sessões de estudo com cronômetro ou tempo manual;
- XP, 20 níveis/ranks com avatar, ofensiva (dias seguidos) e bloqueio semanal (descanso);
- 3 missões por dia, circuitos (a moeda do app), Loja com badges e bônus de XP;
- 50 conquistas;
- tudo igual ao protótipo visual original (a matriz de paridade está em [docs/paridade-prototipo.md](docs/paridade-prototipo.md)).

**O que NÃO faz:**

- **Não tem login nem vários usuários.** Quem alcança o endereço do app, vê e altera tudo (por isso a seção 10).
- **Não apaga registros**: só edita. Não existe rota de apagar.
- **Não tem quiz, trilha de aprendizado nem aviso diário.** Ficam para uma atualização futura (seção 14).
- Não faz backup sozinho (seção 8) e não sincroniza entre máquinas.

---

## 2. Recursos necessários

| Componente | Versão | Para que serve | Gerar o pacote | Rodar |
| ---------- | ------ | -------------- | :------------: | :---: |
| **JDK** (Java Development Kit: Java para desenvolver e executar) | 21 | Compila o backend e executa o app (`java`, `javaw`, `jar`) | Sim | Sim |
| **Node.js** (executa o build da tela) com o `npm` | 24 | Compila a tela (React + Vite) | Sim | Não |
| **PostgreSQL** (o banco de dados) | 18 | Guarda todos os dados | Não | Sim, sempre |
| **Git** | qualquer recente | Baixar o código | Sim | Não |
| **Tailscale** (rede privada entre seus aparelhos) | cliente atual | Acessar do celular, com HTTPS | Não | Só para o celular |
| **Maven** | não precisa instalar | Vem no projeto (`mvnw`, o Maven Wrapper, que baixa o Maven 3.10.2 na primeira vez) | (automático) | Não |

Notas:

- **Quem só roda** (já tem o `.jar` pronto, por exemplo copiado de outra máquina) precisa só de JDK 21 e PostgreSQL 18. Node e Git são para quem gera o pacote.
- **PostgreSQL 18 nas duas pontas.** O backup (dump) feito pelo `pg_dump` 18 deve ser restaurado em um PostgreSQL 18. O formato do arquivo e o SQL de um `pg_dump` mais novo não são garantidos em versões mais antigas do servidor. Documentação oficial: <https://www.postgresql.org/docs/current/app-pgdump.html>. Se for migrar de máquina, instale a mesma versão principal (18) na nova.
- **Internet:** o primeiro `mvnw` baixa o Maven e as bibliotecas Java; o `npm ci` baixa as bibliotecas da tela. Depois disso o app roda sem internet (só o Tailscale precisa dela).
- **Disco e memória medidos no PC do autor** (Windows 11, JDK 21.0.13, Node 24, PostgreSQL 18.4), em 31/12/2026. São medidas de um computador, não garantias:

| Medida | Valor | Como foi medido |
| ------ | ----- | --------------- |
| Tamanho do `.jar` | 52,7 MB (55 253 904 bytes) | `backend\target\secquest-backend-0.1.0.jar` |
| Clone do repositório (sem `node_modules` nem `target`) | 5,5 MB de arquivos mais 6,4 MB de histórico do Git (`.git`) | pasta do clone limpo |
| `frontend\node_modules` depois do `npm ci` | 148,8 MB | pasta do clone limpo |
| Memória do processo Java do app (idle, depois de subir e responder) | cerca de 294 MB (`WorkingSet`) logo depois de subir e atender algumas requisições; o Java usa mais conforme o uso | `WorkingSet` do processo, app com banco de teste |

---

## 3. Como funciona

```
 Celular (PWA)  ─── HTTPS, só na tailnet ───►  Tailscale Serve (porta 8443)
 Navegador do PC ──────── http ──────────────┐            │
                                             ▼            ▼
                                   localhost:8080  (o app: API + tela, num único .jar)
                                             │
                                             ▼
                                   PostgreSQL em localhost:5432  (o único lugar com dados)
```

- **O app é um único `.jar`** (um pacote Java executável) que serve a API (`/api/...`) e a tela (React, instalável como PWA, "aplicativo web progressivo") na porta 8080, **só em `localhost`** (`server.address=localhost`).
- **O celular** acessa pelo Tailscale: o comando `tailscale serve` publica o `localhost:8080` com HTTPS, **somente para os aparelhos da sua conta** (a "tailnet" é essa rede privada).
- **Onde ficam os dados:**
  - **Só o banco PostgreSQL guarda dados** de estudo. O `.jar` não guarda nada: pode ser apagado e gerado de novo.
  - **A senha do banco** fica em `backend\config\application-local.properties` (ou em variáveis de ambiente), **fora do Git e fora do `.jar`**.
  - **Os logs** do início automático ficam em `%LOCALAPPDATA%\SecQuest\logs`, fora do repositório.
  - **Backups** ficam onde você escolher, sempre fora do repositório.
- **Regra do dia:** o dia vira à 00:00 no fuso `America/Sao_Paulo`. Ofensiva, missões e bloqueio semanal usam essa virada.
- **Flyway** (ferramenta que cria e atualiza as tabelas do banco por arquivos de migração versionados) roda sozinho quando o app sobe. As migrações `V1` a `V8` já foram aplicadas; **nunca edite uma migração existente** (seção 11).

### Estrutura de pastas

```
secquest/
  backend/          Spring Boot (Java 21)
  backend/config/   Configuração local do banco (o arquivo real não é versionado; só o .example)
  frontend/         React + Vite + TypeScript (PWA)
  scripts/          gerar-pacote.ps1 (gera o .jar completo) e inicio-automatico.ps1 (início com o Windows)
  docs/etapas/      Documentação de cada etapa
  docs/arte/        Manifestos, scripts e prévias das artes (os PNG mestres ficam fora do repositório)
  docs/api-e-telas.md  Tabela das rotas da API e das telas
  SECURITY.md  LICENSE  LICENSE-ARTE.md
```

---

## 4. Início rápido

Para quem já tem JDK 21, Node 24, Git e PostgreSQL 18 instalados e o `psql` no PATH ou usa o caminho completo (`C:\Program Files\PostgreSQL\18\bin\psql.exe`). Detalhes e explicações na seção 5.

```powershell
git clone https://github.com/SrLucasGaldinor/secquest.git
cd secquest
```

1. Crie o usuário e o banco (seção 5.3), com uma senha forte.
2. Crie a configuração local (seção 5.4): copie `backend\config\application-local.properties.example` para `application-local.properties` e troque a senha.
3. Gere o pacote e suba:

```powershell
.\scripts\gerar-pacote.ps1
cd backend
java -jar target\secquest-backend-0.1.0.jar
```

4. Em outro terminal, confira: `Invoke-RestMethod http://localhost:8080/api/saude` deve mostrar `status: ok` e `banco: ok`. Abra `http://localhost:8080/`.

---

## 5. Instalação passo a passo no Windows 11

Testado em Windows 11, PowerShell 5.1 (o que vem com o Windows).

### 5.1 Conferir os requisitos

| O que | Comando de conferência | Deve mostrar |
| ----- | ---------------------- | ------------ |
| Java | `java -version` | `openjdk version "21...` (qualquer 21) |
| Compilador Java | `javac -version` | `javac 21...` (prova que é o JDK, não só o JRE) |
| Node | `node -v` | `v24...` |
| npm | `npm -v` | um número de versão |
| Git | `git --version` | `git version ...` |
| PostgreSQL | `& "C:\Program Files\PostgreSQL\18\bin\psql.exe" --version` | `psql (PostgreSQL) 18...` |

Se faltar algo, instale antes (JDK 21 Temurin em <https://adoptium.net/>, Node em <https://nodejs.org/>, Git em <https://git-scm.com/>, PostgreSQL em <https://www.postgresql.org/download/windows/>). Na instalação do PostgreSQL anote a senha do usuário administrador `postgres`: ela só é usada no passo 5.3.

### 5.2 Baixar o código

Em qualquer pasta (por exemplo `C:\Users\<seu-usuario>\projetos`, onde `<seu-usuario>` é o nome da sua conta do Windows). Evite pastas sincronizadas (OneDrive), porque o `npm` e o Maven criam milhares de arquivos:

```powershell
git clone https://github.com/SrLucasGaldinor/secquest.git
cd secquest
```

Deve criar a pasta `secquest` e entrar nela. Todos os comandos seguintes, salvo aviso, rodam **na raiz do projeto** (a pasta `secquest`).

### 5.3 Criar o usuário e o banco (uma única vez)

O app usa um usuário próprio do banco, **sem superusuário**, dono de um banco só dele.

1. Abra o `psql` como administrador do PostgreSQL (pede a senha do usuário `postgres`):

```powershell
& "C:\Program Files\PostgreSQL\18\bin\psql.exe" -U postgres -h localhost
```

2. Crie o usuário (sem senha ainda):

```sql
CREATE ROLE secquest WITH LOGIN;
```

3. Defina a senha. O `psql` pergunta duas vezes e a senha não vai para o histórico de comandos. Use uma senha forte e longa, **sem barra invertida e sem acento**:

```
\password secquest
```

4. Crie o banco, com esse usuário como dono, e saia:

```sql
CREATE DATABASE secquest OWNER secquest ENCODING 'UTF8';
\q
```

5. Confira (pede a senha do usuário `secquest`). Deve mostrar uma linha com `secquest | secquest`:

```powershell
& "C:\Program Files\PostgreSQL\18\bin\psql.exe" -U secquest -h localhost -d secquest -c "SELECT current_user, current_database();"
```

As tabelas **não** são criadas por você: o Flyway as cria quando o app sobe pela primeira vez.

### 5.4 Configurar a conexão local

Isso diz ao app em que banco conectar e com que senha. O arquivo real **nunca** vai para o Git. Na raiz do projeto:

```powershell
Copy-Item backend\config\application-local.properties.example backend\config\application-local.properties
notepad backend\config\application-local.properties
```

No Bloco de Notas, troque `TROQUE_PELA_SUA_SENHA` pela senha do passo 5.3 e salve. O arquivo tem três linhas úteis: `spring.datasource.url` (endereço do banco; a porta padrão é 5432), `spring.datasource.username` (`secquest`) e `spring.datasource.password`.

- O Spring Boot lê `./config/` **a partir da pasta onde o app é iniciado**, que tem de ser a pasta `backend`.
- No formato `.properties` a barra invertida precisa ser escrita em dobro; por isso, evite-a (e acentos) na senha.
- **Alternativa sem arquivo:** defina as variáveis de ambiente `SECQUEST_DB_URL`, `SECQUEST_DB_USER` e `SECQUEST_DB_PASSWORD` antes de subir o app. Exemplo para a sessão atual do PowerShell (valem só nessa janela; `<porta>` é a porta do PostgreSQL, 5432 por padrão, e `<senha>` a senha do passo 5.3):

```powershell
$env:SECQUEST_DB_URL = "jdbc:postgresql://localhost:<porta>/secquest"
$env:SECQUEST_DB_USER = "secquest"
$env:SECQUEST_DB_PASSWORD = "<senha>"
```

### 5.5 Gerar o pacote (o `.jar` com API e tela)

Na raiz do projeto:

```powershell
.\scripts\gerar-pacote.ps1
```

O script faz, em ordem: `npm ci` (instala as bibliotecas da tela exatamente como travadas), `npm run lint` (confere o estilo do código), `npm run build` (gera a tela em `frontend\dist`), `mvnw -Pempacotar clean package` (roda os testes do backend e junta API e tela num `.jar`) e confere que o `.jar` **tem** a tela e **não tem** `application-local.properties`. Pode levar alguns minutos na primeira vez. Sucesso: a última linha é `Pacote pronto: ...\backend\target\secquest-backend-0.1.0.jar`.

Se o PowerShell recusar rodar o script ("a execução de scripts foi desabilitada"), rode uma vez, só para esta janela: `Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass`.

**Equivalente manual** (sem o script; é o que o script faz):

```powershell
cd frontend
npm ci
npm run lint
npm run build
cd ..\backend
.\mvnw.cmd -Pempacotar clean package
cd ..
```

Deve terminar com `BUILD SUCCESS`. O perfil `empacotar` copia `frontend\dist` para dentro do `.jar`, em `static\`.

### 5.6 Subir o app

O app precisa ser iniciado **dentro da pasta `backend`**:

```powershell
cd backend
java -jar target\secquest-backend-0.1.0.jar
```

Deve aparecer o banner do Spring Boot e, no fim, `Tomcat started on port 8080` e `Started SecquestApplication`. A janela fica ocupada com o app: não a feche. Para parar, `Ctrl+C` nela.

### 5.7 Conferir

Em **outro** terminal:

```powershell
Invoke-RestMethod http://localhost:8080/api/saude
```

Deve mostrar `status: ok`, `banco: ok` e `versao: 0.1.0`. Depois abra `http://localhost:8080/` no navegador: aparece a tela do SecQuest.

---

## 6. Uso diário

### 6.1 Subir e parar

**Subir:** como no passo 5.6 (na pasta `backend`, `java -jar target\secquest-backend-0.1.0.jar`), ou pelo início automático (6.3).

**Parar:** `Ctrl+C` na janela onde o `.jar` foi iniciado. Se não souber qual é a janela, ache o processo que está na porta 8080 e pare **pelo identificador (PID), nunca pelo nome** (parar por nome encerraria qualquer Java do computador):

```powershell
Get-NetTCPConnection -State Listen -LocalPort 8080 | Select-Object OwningProcess
Get-Process -Id <PID>
Stop-Process -Id <PID>
```

`<PID>` é o número que o primeiro comando mostrou. O segundo comando mostra o processo (confira que é o `java` do SecQuest antes de parar).

### 6.2 Atualizar o app (a ordem correta)

No Windows, um `.jar` em execução fica travado e não pode ser sobrescrito. O `gerar-pacote.ps1` apaga e recria `backend\target`, então **falha se o app estiver no ar**. A ordem:

1. **Parar o app** (6.1; com o início automático instalado, `.\scripts\inicio-automatico.ps1 -Parar`). Feche também qualquer `npm run dev` aberto: ele trava arquivos que o `npm ci` precisa trocar.
2. **Baixar a versão nova:** `git pull`.
3. **Backup**, se a atualização trouxer migração nova (seção 8.1). Sem migração nova o backup não é obrigatório, mas continua sendo o procedimento seguro.
4. **Gerar o pacote:** `.\scripts\gerar-pacote.ps1`.
5. **Subir de novo** (6.1; com o início automático, `.\scripts\inicio-automatico.ps1 -Iniciar`).
6. **Atualizar o app no celular** (7.5).

**Ao atualizar da Etapa 09 para a 10 (ou mais nova):** antes do passo 5, acrescente o nome da máquina no Tailscale à lista de nomes permitidos (7.3). Sem isso o PC continua funcionando, mas o celular passa a receber `403`.

### 6.3 Início automático com o Windows (opcional)

O script `scripts\inicio-automatico.ps1` usa o Agendador de Tarefas do Windows. A tarefa se chama `SecQuest`, é do seu usuário, dispara ao entrar no Windows e **não precisa de administrador** (se o Windows exigir, o script para e avisa, sem contornar). Ela roda `javaw -jar backend\target\secquest-backend-0.1.0.jar` com a pasta de trabalho `backend` e o caminho completo do `java.exe` resolvido na hora da instalação (o `javaw.exe` fica na mesma pasta e **não cria janela de console**). A configuração do banco vem do mesmo mecanismo da seção 5.4; **a tarefa não guarda senha**, nem na linha de comando nem em variável de ambiente.

| Comando (na raiz do projeto) | O que faz |
| ---------------------------- | --------- |
| `.\scripts\inicio-automatico.ps1 -Instalar` | Cria a tarefa. Não inicia nada. Precisa do `.jar` já gerado. |
| `.\scripts\inicio-automatico.ps1 -Status` | Só lê: mostra a tarefa, quem está na porta 8080, os logs, o jar e o java. |
| `.\scripts\inicio-automatico.ps1 -Iniciar` | Inicia a tarefa agora. Se a 8080 já estiver ocupada, avisa e não faz nada. |
| `.\scripts\inicio-automatico.ps1 -Parar` | Encerra só o app que a tarefa iniciou, pelo identificador do processo. |
| `.\scripts\inicio-automatico.ps1 -Remover` | Apaga a tarefa. Não apaga jar, banco nem logs. |

- **Logs** (fora do repositório, em `%LOCALAPPDATA%\SecQuest\logs`): `secquest.log` (saída normal do app, mais uma linha com o código de saída no fim) e `secquest.erro.log` (saída de erro). A cada início, cada um vira `secquest.anterior.log` e `secquest.erro.anterior.log`; só esses quatro ficam.
- **Como saber que deu certo:** `-Status` mostra a tarefa `Ready` ou `Running`, a porta 8080 "ocupada pelo app iniciado pela tarefa" e o `secquest.log` com a linha de início do Spring Boot; `http://localhost:8080/api/saude` responde.
- **A janela do PowerShell:** depois de entrar no Windows aparece uma janela do PowerShell vazia. É o `powershell.exe` que o Agendador abre para rodar o script e ficar esperando o app terminar (o app em si, o `javaw`, não tem janela). Causa provável: o `-WindowStyle Hidden` só esconde o console depois que ele foi criado e, com o Windows Terminal como terminal padrão, o pedido pode ser ignorado. Ela pode ser minimizada ou fechada **sem derrubar o app** (testado pelo autor com o app real em 31/12/2026).
- **Depois de fechar essa janela,** o `-Status` mostra a tarefa `Ready` (e não `Running`), o resultado `3221225786` (código `0xC000013A`, console encerrado) e a 8080 "ocupada pelo app iniciado pela tarefa" com o PID certo; o `-Parar` continua achando o app pelo PID gravado e encerrando só ele. Sem a janela, o Agendador não vê mais se o app cai: o reinício automático após falha não vale nesse caso, e o app precisa ser iniciado de novo com `-Iniciar`.
- **Se o app cair com a janela aberta:** o Agendador tenta de novo até 3 vezes, com 1 minuto de intervalo (**[Não testado]**, configurado mas nunca provocado).
- **Atualizar com a tarefa instalada:** `-Parar`, depois `.\scripts\gerar-pacote.ps1`, depois `-Iniciar` (**[Não testado]** em conjunto; cada passo foi testado separado).
- **Não mexe no Tailscale:** o `tailscale serve --bg` já fica guardado no Tailscale.

---

## 7. Celular (Tailscale e PWA)

Só para quem quer usar no celular. O app **nunca** é aberto para a internet: só para os seus aparelhos, pela tailnet.

### 7.1 Tailscale

1. Crie a conta no Tailscale (plano pessoal gratuito) e instale o cliente no PC e o app no celular, **com a mesma conta**: <https://tailscale.com/download>.
2. No painel de administração do Tailscale, dê ao PC um **nome neutro** (por exemplo `estudos`). Esse nome aparece no endereço HTTPS e em certificados públicos (seção 10). Na página **DNS**, confira **MagicDNS** e **HTTPS Certificates** ligados.

### 7.2 Publicar o app na tailnet

Com o app rodando (seção 6), no PC:

```powershell
tailscale serve --bg --https=8443 8080
tailscale serve status
```

O primeiro comando publica `localhost:8080` com HTTPS na porta 8443 da tailnet (`--bg` o deixa guardado, mesmo depois de reiniciar). O segundo deve mostrar `(tailnet only)` e, na porta 8443, `proxy http://127.0.0.1:8080`. O endereço do app é:

```
https://<nome-da-maquina>.<nome-da-tailnet>.ts.net:8443/
```

`<nome-da-maquina>` é o nome neutro do passo 7.1 e `<nome-da-tailnet>` é o nome da sua tailnet, ambos mostrados pelo próprio Tailscale (o `tailscale serve status` imprime o endereço pronto). **Nunca use `tailscale funnel`** (publicaria o app na internet, sem login) nem `tailscale serve reset`.

### 7.3 Liberar o nome da máquina (obrigatório para o celular)

Desde a Etapa 10, o app confere o cabeçalho `Host` de cada requisição (o nome do servidor que o navegador está acessando) e só aceita `localhost`, `127.0.0.1`, `[::1]` e os nomes que você listar. Isso barra o "DNS rebinding" (seção 10). **Sem este passo, o celular recebe `403` com o texto "o nome deste servidor não está na lista permitida"**; no PC, em `http://localhost:8080`, nada muda.

1. **Descubra o nome.** É a parte do endereço do passo 7.2 entre `https://` e `:8443`, a mesma que você digita no celular: `<nome-da-maquina>.<nome-da-tailnet>.ts.net`. Só o nome: sem `https://`, sem `:8443` e sem barra. Nunca use `*`.
2. **Coloque o nome na configuração**, de um destes dois jeitos (vale o mesmo para vários nomes: separe por vírgula):
   - **No arquivo** `backend\config\application-local.properties` (o mesmo da seção 5.4, que não vai para o Git), acrescente uma linha. O modelo está comentado no `.example`:

   ```
   app.hosts-permitidos=<nome-da-maquina>.<nome-da-tailnet>.ts.net
   ```

   - **Ou pela variável de ambiente** `SECQUEST_HOSTS_PERMITIDOS`, com o mesmo valor (por exemplo, na janela do PowerShell antes de subir o app: `$env:SECQUEST_HOSTS_PERMITIDOS = '<nome-da-maquina>.<nome-da-tailnet>.ts.net'`).
3. **Reinicie o app** (6.1; com o início automático: `-Parar` e depois `-Iniciar`). A lista só é lida na partida.
4. **Confira.** Abra o endereço do passo 7.2 no celular: a tela deve carregar. Se aparecer `403`, abra o log (`%LOCALAPPDATA%\SecQuest\logs\secquest.log`) e procure a linha `Requisição recusada: Host '...' fora da lista`: ela mostra o nome exato que o servidor recebeu. Copie esse nome para a lista (passo 2) e reinicie.

Se você escrever uma entrada inválida (vazia, com `*`, `://`, `/` ou espaço), o app **ignora** a entrada, avisa no log (`app.hosts-permitidos: entrada ... ignorada`) e sobe normalmente.

**Esse nome não pode ir para o Git, para capturas de tela públicas nem para issues.** O arquivo `application-local.properties` já é ignorado pelo Git; o `.example` só leva o marcador.

### 7.4 Instalar no Android

Com o Tailscale ligado no celular, abra o endereço acima (com `https://` e `:8443`) no navegador (testado no Brave e no Chrome para Android), use **Instalar app** ou **Adicionar à tela inicial** e abra pelo ícone novo. Para funcionar: PC ligado, app rodando e Tailscale ligado no PC e no celular. Em iPhone: **[Não testado]**.

### 7.5 Atualizar o app no celular

Depois de gerar um pacote novo e subir o `.jar` (passo 5 da seção 6.2):

1. Feche o app instalado e abra de novo. Pode ser preciso abrir duas vezes: a primeira baixa a versão nova, a segunda a mostra.
2. Se ainda aparecer a tela antiga, use **Forçar parada** nas informações do app e abra de novo.

**Defeito corrigido na Etapa 03B:** dentro de um `.jar` todo arquivo tem a data de 1980; o servidor respondia "não mudou" para o `sw.js` (service worker, o arquivo que controla o PWA) novo e o app instalado não atualizava. Agora a tela é revalidada pelo conteúdo (ETag, sem `Last-Modified`), com teste de regressão. Detalhes em [03b-fidelidade.md](docs/etapas/03b-fidelidade.md), seção 5.4, e em [03-publicacao-android.md](docs/etapas/03-publicacao-android.md).

---

## 8. Backup, restauração e migração para outra máquina

O backup contém **todos os seus estudos**: trate como dado pessoal. **Guarde-o fora do repositório** (por exemplo `C:\Users\<seu-usuario>\backups-secquest\`). O `.gitignore` já ignora `*.dump` e `backups-secquest/`, mas a regra é não colocar backup dentro da pasta do projeto. O `pg_dump` pede a senha: **não a coloque em comando nem em arquivo**.

### 8.1 Backup manual

`pg_dump` é a ferramenta do PostgreSQL que exporta um banco para um arquivo. O formato `-F c` (custom) é compacto e restaurável com `pg_restore`. Crie a pasta uma vez e faça o dump (troque `AAAA-MM-DD` pela data):

```powershell
New-Item -ItemType Directory -Force "$env:USERPROFILE\backups-secquest" | Out-Null
& "C:\Program Files\PostgreSQL\18\bin\pg_dump.exe" -U secquest -h localhost -F c -f "$env:USERPROFILE\backups-secquest\secquest-AAAA-MM-DD.dump" secquest
```

Pede a senha do usuário `secquest` e, se der certo, não imprime nada; o arquivo `.dump` aparece na pasta.

### 8.2 Restaurar (em um banco vazio)

Crie um banco vazio (pelo `psql` como `postgres`, como no passo 5.3), restaure nele e confira. Nunca restaure por cima de um banco em uso:

```powershell
& "C:\Program Files\PostgreSQL\18\bin\psql.exe" -U postgres -h localhost -c "CREATE DATABASE secquest_restaurado OWNER secquest ENCODING 'UTF8';"
& "C:\Program Files\PostgreSQL\18\bin\pg_restore.exe" -U secquest -h localhost -d secquest_restaurado --no-owner "$env:USERPROFILE\backups-secquest\secquest-AAAA-MM-DD.dump"
```

`--no-owner` faz os objetos ficarem com o dono `secquest`, o usuário que restaura. Não deve imprimir erros.

### 8.3 Migrar para outra máquina (PC para notebook)

**O que muda de máquina:** o **dump** do banco. **O que NÃO se copia:** o arquivo `application-local.properties` (recrie na máquina nova, com uma **senha nova**) nem o `.jar` do repositório (veja a escolha abaixo).

**Duas formas de obter o `.jar` na máquina nova:**

- **Gerar lá:** instale os requisitos (seção 2), clone o repositório e rode `.\scripts\gerar-pacote.ps1`. É a forma mais simples e a que não depende de copiar arquivos.
- **Copiar do PC** (a máquina nova só roda, só precisa de JDK 21 e PostgreSQL 18): copie `backend\target\secquest-backend-0.1.0.jar` e **confira que chegou igual** com o SHA-256 (uma "impressão digital" do arquivo). No PC:

```powershell
Get-FileHash backend\target\secquest-backend-0.1.0.jar -Algorithm SHA256
```

Na máquina nova, rode o mesmo comando no arquivo copiado: **as duas sequências de letras e números devem ser idênticas**. Se não forem, copie de novo.

**Ordem segura (não pule passos):**

1. **Máquina antiga: pare o app** (6.1 ou `-Parar`). Assim nada grava durante a migração.
2. **Anote as contagens por tabela** (para comparar depois), no `psql`:

```powershell
& "C:\Program Files\PostgreSQL\18\bin\psql.exe" -U secquest -h localhost -d secquest -c "SELECT 'app_meta' t, count(*) FROM app_meta UNION ALL SELECT 'atividade', count(*) FROM atividade UNION ALL SELECT 'registro', count(*) FROM registro UNION ALL SELECT 'descanso', count(*) FROM descanso UNION ALL SELECT 'dia_perfeito', count(*) FROM dia_perfeito UNION ALL SELECT 'compra_bonus', count(*) FROM compra_bonus UNION ALL SELECT 'badge_comprado', count(*) FROM badge_comprado UNION ALL SELECT 'conquista', count(*) FROM conquista UNION ALL SELECT 'flyway_schema_history', count(*) FROM flyway_schema_history ORDER BY 1;"
```

3. **Backup final** (8.1) com o app parado.
4. **Leve o `.dump`** para a máquina nova (pendrive, por exemplo). Métodos como Taildrop ou `scp`: **[Não testado]**. Confira o SHA-256 do `.dump` nas duas pontas, como acima.
5. **Máquina nova:** instale PostgreSQL 18, crie o usuário e o banco **vazio** (passo 5.3, com senha nova) e **restaure** (8.2, mas usando o nome `secquest` no `CREATE DATABASE` e no `-d`, porque o app procura o banco `secquest`).
6. **Confira as contagens** com o mesmo comando do passo 2: **devem ser iguais** às anotadas, tabela por tabela.
7. **Configure** (5.4, senha nova) e **suba o app** na máquina nova (5.6). Confira `/api/saude` (5.7). O Flyway vê que as migrações já foram aplicadas e não muda nada.
8. **Tailscale na máquina nova** (seção 7): instale, nome neutro, `tailscale serve`, e **atualize `app.hosts-permitidos` (7.3) com o nome da máquina nova**: o nome no Tailscale muda e, sem isso, o celular recebe `403`. Se o endereço mudou (nome da máquina diferente), **o PWA precisa ser reinstalado no celular**: o app instalado é preso ao endereço antigo e não "se muda" sozinho.
9. **Só depois de tudo conferido**, desligue o app na máquina antiga e mantenha o `.dump` guardado por um tempo.

**Nunca deixe duas instâncias gravando ao mesmo tempo** (uma em cada máquina): os dois bancos passariam a ter dados diferentes e não existe junção automática. A migração é "mudança", não "cópia". Se o celular apontar para a máquina antiga por engano, você registra estudos num banco que vai ser abandonado.

**Como voltar atrás:** enquanto você não desligar a máquina antiga e não tiver registrado nada novo na nova, basta parar o app novo e subir o antigo (o banco antigo não foi tocado). Se já registrou na máquina nova, faça um novo backup dela e restaure-o na antiga (repetindo esta lista no sentido contrário).

---

## 9. Servidor dedicado (Windows e Linux)

Para usar um notebook como servidor que fica ligado. O sistema ainda não foi decidido: o Windows foi testado; o Linux é um roteiro **[Não testado]**.

### 9.1 Windows (testado)

Siga as seções 5 a 8: instalação, `.\scripts\inicio-automatico.ps1 -Instalar` (a tarefa sobe o app ao entrar no Windows; **só ao entrar na conta**, então o notebook precisa fazer logon, por exemplo com logon automático configurado por você, que não foi testado aqui) e Tailscale. Desligue a suspensão do notebook ao fechar a tampa nas opções de energia do Windows, se quiser que ele continue servindo.

### 9.2 Linux (roteiro, **[Não testado]**)

Nada desta seção foi executado neste projeto. Os comandos vêm da documentação oficial (links em cada passo); confira-os antes de usar. Escrito para Ubuntu Server LTS.

1. **JDK 21.** **[Não testado]** Pelo repositório do Eclipse Temurin (<https://adoptium.net/installation/linux/>):

```bash
sudo apt install -y wget apt-transport-https gpg
wget -qO - https://packages.adoptium.net/artifactory/api/gpg/key/public | gpg --dearmor | sudo tee /etc/apt/trusted.gpg.d/adoptium.gpg > /dev/null
echo "deb https://packages.adoptium.net/artifactory/deb $(awk -F= '/^VERSION_CODENAME/{print$2}' /etc/os-release) main" | sudo tee /etc/apt/sources.list.d/adoptium.list
sudo apt update
sudo apt install temurin-21-jdk
java -version
```

2. **PostgreSQL 18** pelo repositório oficial do PostgreSQL (<https://www.postgresql.org/download/linux/ubuntu/>). **[Não testado]**

```bash
sudo apt install -y postgresql-common
sudo /usr/share/postgresql-common/pgdg/apt.postgresql.org.sh
sudo apt install postgresql-18
```

   Depois crie o usuário e o banco como no passo 5.3, trocando o comando de abertura por `sudo -u postgres psql` (o usuário do sistema `postgres` administra o banco). Deixe o PostgreSQL escutando só em `localhost` (é o padrão do pacote; confira `listen_addresses` na documentação do PostgreSQL).

3. **Usuário e pasta do app, sem root.** **[Não testado]** Crie um usuário do sistema sem login (`sudo useradd --system --create-home --home-dir /opt/secquest --shell /usr/sbin/nologin secquest-app`), clone o repositório em `/opt/secquest/secquest` e deixe a pasta `backend/config` legível só por esse usuário (`chmod 700 backend/config`, `chmod 600 backend/config/application-local.properties`).

4. **Gerar o pacote: o equivalente manual do `gerar-pacote.ps1`** (comandos testados no Windows; veja a seção 15; no Linux o `mvnw` precisa de `chmod +x backend/mvnw`, que já vem marcado como executável no Git). **[Não testado]** no Linux:

```bash
cd frontend && npm ci && npm run lint && npm run build && cd ../backend
./mvnw -Pempacotar clean package
jar tf target/secquest-backend-0.1.0.jar | grep -c "BOOT-INF/classes/static/index.html"   # deve mostrar 1
jar tf target/secquest-backend-0.1.0.jar | grep -c "application-local"                      # deve mostrar 0
```

   O `pwsh` (PowerShell para Linux) também poderia rodar o `gerar-pacote.ps1` (**[Não testado]**, o script usa `mvnw.cmd`, então use o equivalente acima).

5. **Serviço systemd** (o gerenciador de serviços do Linux), arquivo `/etc/systemd/system/secquest.service`. **[Não testado]** Documentação: <https://www.freedesktop.org/software/systemd/man/latest/systemd.service.html> e <https://www.freedesktop.org/software/systemd/man/latest/systemd.exec.html> (`User=`, `WorkingDirectory=`):

```ini
[Unit]
Description=SecQuest
After=network.target postgresql.service

[Service]
User=secquest-app
WorkingDirectory=/opt/secquest/secquest/backend
ExecStart=/usr/bin/java -jar target/secquest-backend-0.1.0.jar
Restart=on-failure
RestartSec=60

[Install]
WantedBy=multi-user.target
```

   A `WorkingDirectory` é a pasta `backend`, de onde o Spring lê `config/application-local.properties`. Confira o caminho do `java` com `which java`. Ative e inicie: `sudo systemctl daemon-reload && sudo systemctl enable --now secquest`. Logs: `journalctl -u secquest` (documentação do journalctl: <https://www.freedesktop.org/software/systemd/man/latest/journalctl.html>).

6. **Firewall** bloqueando a entrada. **[Não testado]** O `ufw` do Ubuntu vem desativado (<https://ubuntu.com/server/docs/how-to/security/firewalls/>). Libere só o que precisa (por exemplo o SSH: `sudo ufw allow 22`), consulte `man ufw` para a política padrão de negar entrada e só depois `sudo ufw enable`. As portas 8080 e 5432 **não** devem ser liberadas: o app e o banco escutam só em `localhost`.

7. **Tailscale** (<https://tailscale.com/kb/1031/install-linux>). **[Não testado]**

```bash
curl -fsSL https://tailscale.com/install.sh | sh
sudo tailscale up
tailscale serve --bg --https=8443 8080
tailscale serve status
```

   Depois, **[Não testado]** no Linux, acrescente o nome da máquina no Tailscale à lista permitida (7.3): coloque a linha `app.hosts-permitidos=<nome-da-maquina>.<nome-da-tailnet>.ts.net` em `config/application-local.properties` (dentro da pasta `backend`, a `WorkingDirectory` do serviço) e reinicie com `sudo systemctl restart secquest`. Sem isso o celular recebe `403`.

   A sintaxe do `serve` está em <https://tailscale.com/kb/1242/tailscale-serve>. `sudo tailscale up` mostra um endereço para autenticar a máquina na sua tailnet. Se o `serve` pedir permissão de administrador, repita-o com `sudo`.

---

## 10. Segurança

**O modelo.** O app **não tem login por desenho**: é de uma pessoa só, e a proteção é de rede e de origem. O servidor escuta só em `localhost` e o celular chega pela tailnet. Quem alcança o endereço, tem acesso total ao app. Desde a Etapa 10, o app também confere **de onde vem cada requisição** (veja "Proteção contra requisições de outros sites", abaixo). Veja também [SECURITY.md](SECURITY.md) (como reportar um problema).

**Regras que nunca se quebram:**

- **Nunca use `tailscale funnel`.** Ele publica o app na internet aberta, sem login.
- **Nunca abra a porta 8080 (nem a 5432) no roteador** nem libere-as no firewall.
- **Nunca mude `server.address`** (em `backend/src/main/resources/application.properties`) de `localhost`.
- **PostgreSQL só em `localhost`**, com um **usuário dedicado e sem superusuário** (passo 5.3) e uma **senha forte e única**.
- **Backups fora do repositório** (seção 8). Nunca versione `.env`, `application-local.properties`, dumps, logs nem chaves (o `.gitignore` já cobre os mais comuns).
- **Nome neutro para a máquina no Tailscale.** O certificado HTTPS que o Tailscale emite entra em logs públicos de transparência de certificados: qualquer pessoa pode ver o nome da máquina e da tailnet. Não use seu nome, empresa ou local de trabalho.

**Se uma senha vazar:** troque a senha do usuário do banco (`\password secquest` no `psql` como administrador), atualize `application-local.properties` (ou as variáveis de ambiente), reinicie o app e faça um backup novo. Se a senha apareceu no Git (mesmo apagada depois), considere-a vazada: troque-a antes de qualquer outra coisa. Se foi a conta do Tailscale, troque a senha dela, saia dos aparelhos que você não reconhece no painel e ative a verificação em duas etapas.

### Proteção contra requisições de outros sites (Etapa 10)

Como não há login, a única prova de que um pedido é legítimo é de onde ele vem. O filtro `ProtecaoDeOrigem` (em `backend/src/main/java/com/secquest/http/`) confere duas coisas:

| Ataque | Como funciona | O que o filtro faz |
| ------ | ------------- | ------------------ |
| **DNS rebinding** | O atacante usa um domínio dele que passa a apontar para `127.0.0.1`; o navegador trata o app local como "do mesmo site" da página dele e ela consegue **ler e alterar** os dados. | **Regra 1, em toda requisição:** o cabeçalho `Host` precisa ser `localhost`, `127.0.0.1`, `[::1]` ou um nome da lista `app.hosts-permitidos` (7.3). Qualquer outro recebe `403`. |
| **CSRF** (requisição forjada entre sites) | Uma página maliciosa faz o navegador enviar um `POST` ou `PATCH` para `http://localhost:8080` (por exemplo, usar o descanso ou comprar na Loja). | **Regra 2, só em `POST`, `PUT`, `PATCH` e `DELETE`:** vale o cabeçalho `Sec-Fetch-Site` (só `same-origin` ou `none` passam); se ele não existir, vale o `Origin` (o nome da máquina precisa ser o do `Host`). Sem nenhum dos dois, o pedido não veio de um navegador (curl, scripts) e passa. Outro site recebe `403`. |

Toda resposta também leva `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY` e `Content-Security-Policy: frame-ancestors 'none'`, que impedem a tela de ser aberta dentro de um quadro (iframe) de outro site (clickjacking). **Não há CORS** de propósito: sem `Access-Control-Allow-Origin`, outro site não consegue ler as respostas. Não há Spring Security, token, sessão nem cookie.

**O que a proteção não cobre (riscos residuais):**

- Um navegador muito antigo, sem `Sec-Fetch-Site`, cai na regra do `Origin`, que compara **só o nome da máquina** e não a porta: outro programa no mesmo nome de máquina e em outra porta passaria nesse caso.
- Clientes que não são navegador (curl, scripts) não são restringidos.
- Quem já tem acesso à tailnet e à porta continua podendo usar o app, porque não há login.

Se o celular receber `403` depois de configurar o Tailscale, veja 7.3 e a seção 11.

---

## 11. Solução de problemas

| Sintoma | Causa | O que fazer |
| ------- | ----- | ----------- |
| O app não sobe e o log diz que a porta 8080 já está em uso | Já há um app (ou outro programa) na 8080 | Descubra o dono: `Get-NetTCPConnection -State Listen -LocalPort 8080 \| Select-Object OwningProcess`, confira com `Get-Process -Id <PID>` e, se for o SecQuest antigo, pare **por PID** (6.1). Nunca por nome. Para rodar em **outra porta** (por exemplo para testar sem parar o app em uso), acrescente `--server.port=<porta>` ao `java -jar`. |
| `/api/saude` responde 503 com `"banco":"falha"` | O PostgreSQL parou ou a senha/URL está errada | Confira se o serviço do PostgreSQL está rodando e se `application-local.properties` está certo. O 503 chega em cerca de 3 s. Com o banco parado **antes** de subir, o app nem inicia (o Flyway precisa do banco). |
| O app não conecta (erro de autenticação) com senha que "está certa" | Senha com barra invertida ou acento no `.properties` | Use uma senha sem `\` e sem acento (ou escreva `\\`). Alternativa: variáveis de ambiente `SECQUEST_DB_*` (5.4). |
| `gerar-pacote.ps1` falha ao apagar `backend\target` | O `.jar` está em execução e o Windows o trava | Pare o app antes (6.2) e rode de novo. |
| `npm ci` falha por arquivo travado ou em uso | Há um `npm run dev` aberto travando arquivos | Feche o `npm run dev` e rode de novo. |
| `403` com o texto "o nome deste servidor não está na lista permitida" (no celular, pelo endereço do Tailscale) | O nome da máquina no Tailscale não está em `app.hosts-permitidos` (o PC por `localhost` continua funcionando) | Abra `%LOCALAPPDATA%\SecQuest\logs\secquest.log`, ache a linha `Requisição recusada: Host '...' fora da lista` e acrescente esse nome (só o nome, sem `https://` e sem porta) em `app.hosts-permitidos` (7.3). Reinicie o app. |
| `403` com o texto "Requisição bloqueada: ela não veio desta página" ao usar um `POST` | O navegador disse que o pedido veio de outro site (`Sec-Fetch-Site: cross-site`), ou o `Origin` não bate com o `Host` | Abra o app pelo endereço dele (`http://localhost:8080` ou o do Tailscale), não por outra página. Se vier de um script seu, use `curl` sem `Origin` ou com o `Origin` igual ao `Host`. |
| O celular continua mostrando a tela antiga | O PWA ainda não pegou a versão nova | Feche e abra o app duas vezes; se persistir, **Forçar parada** e abra de novo (7.5). |
| `tailscale serve status` não mostra nada **[Não reproduzido]** | O `serve` não está configurado nesta máquina | Rode de novo `tailscale serve --bg --https=8443 8080` com o app rodando (7.2). |
| Uma janela do PowerShell vazia aparece ao entrar no Windows | É o `powershell.exe` do Agendador, que espera o app terminar | Pode minimizar ou fechar: o app continua (6.3). |
| Não sei onde estão os logs | O início automático grava fora do repositório | `%LOCALAPPDATA%\SecQuest\logs` (6.3). Com `java -jar` manual, os logs saem na própria janela. |
| `Migration checksum mismatch` ao subir  (reproduzido em 31/12/2026 com banco temporário) | Uma migração `V1` a `V8` foi editada depois de aplicada, ou o banco veio de outra versão | **Nunca edite `V1` a `V8`.** Restaure o arquivo original da migração (`git checkout -- backend/src/main/resources/db/migration`) e gere o pacote de novo. Mudança de tabela vira uma migração **nova** (`V9`, `V10`...). |
| `UnsupportedClassVersionError` ou "class file version" ao subir  **[Não reproduzido]** | O `java` do terminal é mais antigo que o 21 | `java -version` deve mostrar 21. Instale o JDK 21 ou aponte `JAVA_HOME` para ele. |
| `.\scripts\...ps1` "a execução de scripts foi desabilitada" | Política de execução do PowerShell | `Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass` na janela atual. |

---

## 12. Como testar

Na pasta `backend` (243 testes do backend, contra um banco H2 em memória: **não tocam o seu PostgreSQL**):

```powershell
cd backend
.\mvnw.cmd test
```

Deve terminar com `Tests run: 243, Failures: 0, Errors: 0` e `BUILD SUCCESS` (alguns testes da tela aparecem como `Skipped` quando o pacote não foi montado com o perfil `empacotar`; com a tela empacotada, nenhum fica ignorado). Na pasta `frontend` (lint e build da tela):

```powershell
cd frontend
npm ci
npm run lint
npm run build
```

O `lint` não deve mostrar erros e o `build` deve terminar sem erros de TypeScript, gerando `frontend\dist`. O `gerar-pacote.ps1` já roda tudo isso.

---

## 13. API, telas, estrutura e stack

| Componente   | Tecnologia                               |
| ------------ | ---------------------------------------- |
| **Backend**  | Java 21, Spring Boot 4.2.0, Spring Data JPA, Maven Wrapper |
| **Banco**    | PostgreSQL 18, Flyway (H2 nos testes)    |
| **Frontend** | React 19, Vite 8, TypeScript, PWA        |

- **API:** 22 rotas, todas só de leitura, criação e edição (não existe rota de apagar). A tabela completa está em [docs/api-e-telas.md](docs/api-e-telas.md). Para conferir que o app está no ar: `GET /api/saude`. Qualquer rota (e a tela) responde `403` em texto simples se o `Host` não estiver na lista permitida, e as rotas que alteram dados respondem `403` se o pedido vier de outro site (seção 10).
- **Telas** (iguais ao protótipo): abas Missões, Logs, Perfil e Loja; telas internas Iniciar atividade, Cronômetro, Tempo manual, Concluídas e Conquistas; modal da atividade.
- **Migrações:** `V1` a `V8`. Só acrescentam; nunca edite uma já aplicada.
- **Artes:** os 20 avatares, as 50 conquistas, os 31 badges e os 2 bônus de XP ficam em `frontend/src/arte/` (WebP). Manifestos com SHA-256, scripts e prévias em `docs/arte/`. Os PNG mestres **não** estão no repositório. Licença das artes: seção 16.

---

## 14. Etapas e roteiro

| Etapa | Descrição                                  | Status    | Documento                                        |
| ----- | ------------------------------------------ | --------- | ------------------------------------------------ |
| 01    | Esqueleto do projeto (backend, banco, PWA) | Concluída | [01-esqueleto.md](docs/etapas/01-esqueleto.md)   |
| 02    | Núcleo de monitoramento (regras, API, telas) | Concluída | [02-nucleo-monitoramento.md](docs/etapas/02-nucleo-monitoramento.md) |
| 03    | Pacote único, HTTPS pelo Tailscale e PWA no Android | Concluída | [03-publicacao-android.md](docs/etapas/03-publicacao-android.md) |
| 03B   | Fidelidade ao protótipo (telas e regras) | Concluída (conferência de ações que gravam dados pendente) | [03b-fidelidade.md](docs/etapas/03b-fidelidade.md) |
| 04    | Missões do dia, circuitos, Loja e 50 conquistas | Concluída | [04-missoes-loja-conquistas.md](docs/etapas/04-missoes-loja-conquistas.md) |
| 05    | Avatares finais (20 WebP, um por rank) | Concluída | [05-avatares-finais.md](docs/etapas/05-avatares-finais.md) |
| 05B   | Arte final de 50 conquistas, 31 badges e 2 bônus de XP (WebP) | Concluída | [05b-arte-conquistas-badges.md](docs/etapas/05b-arte-conquistas-badges.md) |
| 07    | Fechamento do SecQuest 1.0: uso diário e início automático com o Windows | Concluída | [07-fechamento.md](docs/etapas/07-fechamento.md) |
| 08    | README público, preparação de segurança e teste de clone limpo | Concluída | [08-documentacao-publica.md](docs/etapas/08-documentacao-publica.md) |
| 09    | Alertas do Dependabot e atualização segura de dependências | Concluída | [09-dependencias.md](docs/etapas/09-dependencias.md) |
| 10    | Proteção contra requisições de outros sites (CSRF e DNS rebinding) | Concluída | [10-protecao-de-origem.md](docs/etapas/10-protecao-de-origem.md) |

O inventário de itens do protótipo e o status de cada um estão em [paridade-prototipo.md](docs/paridade-prototipo.md). **A versão 1.0 é a Etapa 07**; o número 06 fica reservado para o quiz e a trilha.

### Fora da 1.0 / Futuro

| Item | Do que depende |
| ---- | -------------- |
| Etapa 05C: ícones do app (PWA, item A6 da matriz) | Das imagens finais, que são do Galdino. Os ícones atuais são provisórios. |
| Atualização futura: quiz e trilha de aprendizado | De o Galdino decidir o conteúdo e o formato. |
| Atualização futura: aviso diário (notificação) | De o Galdino decidir horário e canal. |
| Atualização futura: servidor próprio (notebook) | De o Galdino escolher o sistema e preparar o equipamento (seção 9). |
| Atualização futura: backup automático | De o Galdino decidir onde guardar e com que frequência. Hoje o backup é manual (seção 8). |

---

## 15. O que foi testado e o que não foi

| O que | Resultado | Quando e onde |
| ----- | --------- | ------------- |
| 107 testes do backend, lint e build do frontend | Passam | Etapa 08, 31/12/2026, Windows 11, JDK 21.0.13, Node 24.18 |
| Instalação do zero seguindo este README (clone limpo, banco temporário, app na porta de teste) | Passou: banco e usuário (5.3), configuração (5.4), `gerar-pacote.ps1` (107 testes, `BUILD SUCCESS`), subir (5.6) e `/api/saude` com `status: ok` e `banco: ok` (5.7) | 31/12/2026, Windows 11, PostgreSQL 18.4 temporário |
| `gerar-pacote.ps1` e o equivalente manual (5.5): jar com tela e sem `application-local.properties` | Passou: o equivalente manual gerou um `.jar` com o mesmo SHA-256 do gerado pelo script (474 entradas, com `static/index.html` e sem `application-local.properties`) | 31/12/2026, Windows 11 |
| Backup (`pg_dump`), restauração (`pg_restore`) e migração entre dois bancos (8.3), com dados criados pelo app de teste | Passou: dados criados pela API (2 atividades, 3 registros), dump, restauração em banco vazio, contagens iguais nas 9 tabelas, app subiu no banco restaurado (`/api/saude` ok, Flyway "up to date") | 31/12/2026, dois clusters PostgreSQL 18.4 temporários no mesmo PC |
| Uso real no PC, Android (PWA via Tailscale), Loja, conquistas, ofensiva | Funciona; conferido pelo autor | Etapas 03 a 07, PC e celular Android (Brave/Chrome) |
| Início automático: `-Instalar`, `-Iniciar`, `-Parar`, ao entrar no Windows, janela do PowerShell fechada com o app no ar | Funciona | 22/12 a 31/12/2026, Windows 11 (PC do autor) |
| Reinício automático do Agendador após falha; `-Remover`; atualização do pacote com a tarefa instalada (em conjunto) | **[Não testado]** | - |
| Linux (seção 9.2) e `pwsh` rodando o `gerar-pacote.ps1` | **[Não testado]** | - |
| iPhone / Safari | **[Não testado]** | - |
| Transferência do dump por Taildrop ou `scp` | **[Não testado]** | - |
| Proteção de origem (Etapa 10): 136 testes novos (Host aceito e recusado, as 10 rotas que alteram dados com 4 pedidos hostis cada, caminhos legítimos, GET, CORS e pré-voo, cabeçalhos de defesa, lista inválida); total 243 | Passam; os 107 testes antigos passam sem alteração | Etapa 10, 31/12/2026, Windows 11, JDK 21.0.13 |
| Proteção de origem no clone limpo, com `curl.exe`, banco temporário e nome **falso** na lista: `Host` estranho e simulação de DNS rebinding dão `403`; `POST` com `Origin` de outro site e `Sec-Fetch-Site: cross-site` dá `403` sem gravar nada; `POST` do próprio site dá `201`; tela, `sw.js` e manifesto com os três cabeçalhos; pré-voo sem `Access-Control-Allow-Origin`; com a lista, `Host` e `Origin` do tipo Tailscale Serve (porta 8443, `https`) passam | Passou | Etapa 10, 31/12/2026, Windows 11, app na porta 18081 |
| Proteção de origem no **celular real**, pelo Tailscale Serve, com o nome verdadeiro da máquina na lista | PC e celular carregam a tela e gravam normalmente | Etapa 10, 31/12/2026, app em uso, Windows 11 e Android |
| Lista `app.hosts-permitidos` pelo arquivo `application-local.properties` (o teste no clone usou a variável de ambiente) | Passou (app em uso, configurado pelo arquivo, como no passo 7.3) | Etapa 10, 31/12/2026, app em uso |
| Uso com `npm run dev` (servidor de desenvolvimento do Vite) depois da Etapa 10 | **[Não testado]** | - |
| Capturas de tela no README | Pendência opcional do autor | - |

---

## 16. Licença e créditos

- **Código:** licença **MIT** ([LICENSE](LICENSE)). Você pode usar, copiar, modificar e distribuir, mantendo o aviso de copyright.
- **Artes** (avatares, conquistas, badges, bônus de XP e ícones): dedicadas ao **domínio público** com **CC0 1.0 Universal** ([LICENSE-ARTE.md](LICENSE-ARTE.md)). **Ninguém precisa pedir permissão nem dar crédito.** As imagens foram geradas com a ferramenta de criação de imagens do Gemini (Google); a dedicação não cobre marcas ou obras de terceiros, e os termos do serviço que gerou as imagens continuam valendo para quem as usar (detalhes no `LICENSE-ARTE.md`).
- **Sem garantia:** o projeto é pessoal e é fornecido "como está", sem garantia de nenhum tipo. Relatos de problemas de segurança: [SECURITY.md](SECURITY.md).

---

*Documento do projeto SecQuest — Portfólio Galdino*
