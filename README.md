# SecQuest — Monitoramento Gamificado de Estudos

---

## Identificação

| Campo                 | Informação                                                  |
| --------------------- | ----------------------------------------------------------- |
| **Título do Projeto** | SecQuest: app gamificado de estudos de Segurança da Informação |
| **Responsável**       | Galdino                                                     |
| **Ambiente**          | Aplicação local (Windows 11), uso pessoal, sem login        |
| **Status**            | Em desenvolvimento                                          |

---

## 1. Objetivo

> O SecQuest é um app pessoal para acompanhar, de forma gamificada, os estudos de Segurança da Informação. Já é possível cadastrar atividades, registrar sessões de estudo (manualmente ou com cronômetro) e acompanhar XP, nível, rank, ofensiva, semana e bloqueio semanal, cumprir as missões do dia, ganhar circuitos, gastá-los na Loja (badges e bônus de XP) e desbloquear 50 conquistas, pelo computador e pelo celular Android (PWA instalado, via Tailscale).

---

## 2. Etapas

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

O inventário de itens do protótipo e o status de cada um estão em [paridade-prototipo.md](docs/paridade-prototipo.md). **A versão 1.0 é a Etapa 07**: o app já faz tudo o que é preciso para o uso diário (registro de atividades com cronômetro, missões do dia, ofensiva e bloqueio semanal, circuitos, Loja com badges e bônus de XP, 50 conquistas, 20 avatares e ranks, no PC e no celular). O número 06 fica reservado para o quiz e a trilha, que entram numa atualização futura; por isso a 1.0 é a Etapa 07.

### Fora da 1.0 / Futuro

| Item | Do que depende |
| ---- | -------------- |
| Etapa 05C: ícones do app (PWA, item A6 da matriz) | Das imagens finais, que são do Galdino. Não bloqueia a 1.0. |
| Atualização futura: quiz e trilha de aprendizado | De o Galdino decidir o conteúdo e o formato. Hoje não há tela, botão nem texto que prometa essas funções. |
| Atualização futura: aviso diário (notificação) | De o Galdino decidir horário e canal do aviso. |
| Atualização futura: servidor próprio (notebook) | De o Galdino preparar o equipamento. Hoje o app roda no PC dele. |
| Atualização futura: backup automático | De o Galdino decidir onde guardar e com que frequência. Hoje o backup é manual (seção 5.9). |

**Avatares:** os 20 WebP que o app usa ficam em `frontend/src/arte/` (`avatar-01.webp` a `avatar-20.webp`). O manifesto com o SHA-256, os scripts que os geram e a prévia ficam em `docs/arte/avatares/`. Os PNG mestres **não** vão ao Git: ficam fora do repositório, em `referencia\avatares\png\`.

**Conquistas, badges e bônus de XP:** os 83 WebP (50 ícones de conquista `conquista-<id>.webp`, 31 badges `badge-<id>.webp` e 2 imagens de bônus de XP `bonus-xp-x2.webp` e `bonus-xp-x3.webp`) ficam em `frontend/src/arte/loja/`; o troféu continua o `icone-trophy.svg` do protótipo. O manifesto com o SHA-256 (e o ajuste vertical do badge equipado), o script que gera os WebP e as prévias ficam em `docs/arte/loja/`. Os PNG mestres **não** vão ao Git: ficam fora do repositório, nas pastas `Achiviments\` (conquistas) e `Badges\` (badges) do Galdino.

---

## 3. Stack

| Componente   | Tecnologia                               |
| ------------ | ---------------------------------------- |
| **Backend**  | Java 21, Spring Boot 4.2.0, Spring Data JPA, Maven Wrapper |
| **Banco**    | PostgreSQL 18, Flyway (H2 nos testes)    |
| **Frontend** | React 19, Vite 8, TypeScript, PWA        |

### Estrutura

```
secquest/
  backend/       Spring Boot
  backend/config/  Configuração local do banco (o arquivo real não é versionado)
  frontend/      React + Vite + TypeScript (PWA)
  scripts/       gerar-pacote.ps1 (gera o .jar completo) e inicio-automatico.ps1 (início com o Windows)
  docs/etapas/   Documentação de cada etapa
  docs/arte/     Manifesto, scripts e prévias dos avatares e das conquistas e badges (os PNG mestres ficam fora)
```

---

## 4. API e Telas

| Método e rota | O que faz |
| ------------- | --------- |
| `GET /api/saude` | Status do servidor e do banco |
| `GET /api/resumo` | Hoje, fim do dia, XP (com o bônus da Loja), nível, rank, ofensiva, semana, totais, minutos de hoje, circuitos, badge equipado, dias perfeitos e as 3 missões do dia |
| `GET /api/titulos` | Lista dos 20 títulos |
| `POST /api/atividades` | Cria uma atividade |
| `GET /api/atividades?categoria=&concluida=` | Lista atividades, com minutos, sessões e última sessão |
| `GET /api/atividades/{id}` | Detalhe da atividade e as 6 últimas sessões |
| `PATCH /api/atividades/{id}` | Edita nome, total e, em Projeto, concluída |
| `POST /api/registros` | Registra uma sessão no dia de hoje; devolve também o bônus da Loja, as missões cumpridas e os circuitos ganhos |
| `GET /api/registros/previa?categoria=&minutos=&paginas=` | XP, bônus e circuitos que a sessão daria, sem gravar |
| `GET /api/registros?mes=AAAA-MM` ou `?dia=AAAA-MM-DD` | Registros, mais recentes primeiro |
| `PATCH /api/registros/{id}` | Edita minutos e nota |
| `POST /api/descansos` | Usa o bloqueio semanal hoje |
| `GET /api/descansos?mes=AAAA-MM` | Dias de descanso do mês |
| `GET /api/loja` | Saldo, ofensiva, compras da semana e limite, badges, bônus e fila |
| `POST /api/loja/badges/{id}/comprar`, `/equipar`, `/remover` | Compra (e equipa), equipa ou remove um badge |
| `POST /api/loja/bonus/{id}/comprar` | Compra um bônus de XP (Megabit ou Gigabit); entra na fila |
| `GET /api/conquistas` | As 50 conquistas, desbloqueadas e bloqueadas, com progresso |
| `GET /api/conquistas/novas` | Conquistas ainda não avisadas na tela |
| `POST /api/conquistas/avisadas` | Marca conquistas como avisadas (204) |

Não há rota para apagar.

**Telas** (iguais ao protótipo): abas Missões, Logs, Perfil e Loja; telas internas Iniciar atividade, Cronômetro, Tempo manual, Concluídas e Conquistas; modal da atividade.

**Migrações:** `V1` a `V4` (Etapas 01 e 02) e `V5` a `V8` (Etapa 04: bônus de XP no registro, dias perfeitos, Loja e conquistas). Só acrescentam; nunca edite uma migração já aplicada.

---

## 5. Como Rodar

### 5.1 Pré-requisitos

- JDK 21 ativo no terminal (`java -version` deve mostrar 21)
- Node.js 24
- PostgreSQL 18 rodando em `localhost:5432`

### 5.2 Criar o banco e o usuário (uma única vez)

**Passos:**

1. No PowerShell, abrir o `psql` como administrador (pede a senha do usuário `postgres`, definida na instalação do PostgreSQL):

```powershell
& "C:\Program Files\PostgreSQL\18\bin\psql.exe" -U postgres -h localhost
```

2. Criar o usuário do app:

```sql
CREATE ROLE secquest WITH LOGIN;
```

3. Definir a senha dele (o `psql` pergunta duas vezes e a senha não fica no histórico):

```
\password secquest
```

4. Criar o banco, tendo o novo usuário como dono, e sair:

```sql
CREATE DATABASE secquest OWNER secquest ENCODING 'UTF8';
\q
```

5. Conferir o acesso (pede a senha do usuário `secquest`):

```powershell
& "C:\Program Files\PostgreSQL\18\bin\psql.exe" -U secquest -h localhost -d secquest -c "SELECT current_user, current_database();"
```

As tabelas são criadas pelo Flyway quando o backend sobe.

### 5.3 Configurar a conexão local

A partir da raiz do projeto:

```powershell
cd backend\config
Copy-Item application-local.properties.example application-local.properties
notepad application-local.properties
```

Trocar `TROQUE_PELA_SUA_SENHA` pela senha criada no passo 3. O arquivo não é versionado e fica fora do `.jar`. O Spring Boot lê `./config/` a partir da pasta `backend`, onde `mvnw spring-boot:run` e `java -jar` são iniciados. Alternativa sem arquivo: as variáveis de ambiente `SECQUEST_DB_URL`, `SECQUEST_DB_USER` e `SECQUEST_DB_PASSWORD`.

> No formato `.properties`, a barra invertida (`\`) precisa ser escrita em dobro. Evite também acentos na senha.

### 5.4 Subir o backend

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Disponível em `http://localhost:8080/api/saude`.

### 5.5 Subir o frontend (em outro terminal)

```powershell
cd frontend
npm install
npm run dev
```

Abrir `http://localhost:5173`.

### 5.6 Gerar o pacote e rodar o .jar (API e tela juntas)

Na raiz do projeto:

```powershell
.\scripts\gerar-pacote.ps1
```

O script roda `npm ci`, lint, build e `mvnw -Pempacotar clean package`, e confere que o jar tem a tela e não tem `application-local.properties`.

> **Para atualizar um app que já está em uso, siga a ordem da seção 5.11:** o `.jar` em execução precisa ser parado antes de gerar o pacote.

Para subir:

```powershell
cd backend
java -jar target\secquest-backend-0.1.0.jar
```

Abrir `http://localhost:8080/`. O backend escuta só em `localhost`.

### 5.7 Acesso pelo celular (Tailscale, só na tailnet)

1. Criar a conta no Tailscale (plano pessoal gratuito) e instalar o cliente no PC e o app no celular, com a mesma conta.
2. Dar ao PC um nome neutro no painel de administração (ele aparece em um certificado HTTPS público) e, na página **DNS**, conferir **MagicDNS** e **HTTPS Certificates** ligados.
3. Com o `.jar` rodando: `tailscale serve --bg --https=8443 8080`.
4. Conferir com `tailscale serve status`: deve aparecer `(tailnet only)`.

O endereço fica `https://<nome-da-maquina>.<nome-da-tailnet>.ts.net:8443/`. Nunca usar `tailscale funnel`: o app não tem login e só pode ser visto dentro da tailnet.

### 5.8 Instalar no Android

Com o Tailscale ligado no celular, abrir o endereço acima (com `https://` e `:8443`) no navegador, usar **Instalar app** ou **Adicionar à tela inicial** e abrir pelo ícone novo. Para funcionar: PC ligado, `.jar` rodando e Tailscale ligado no PC e no celular.

### 5.9 Backup manual do banco

As migrações V1 a V8 já estão aplicadas no banco real. Em atualizações que tragam migração nova, o backup antes continua sendo o procedimento seguro (passo 2 da seção 5.11).

O backup contém todos os estudos; guarde-o fora do repositório (por exemplo `C:\Users\Test_\backups-secquest\`), que nunca entra no Git. O `pg_dump` pede a senha; não a coloque em comando nem em arquivo.

```powershell
& "C:\Program Files\PostgreSQL\18\bin\pg_dump.exe" -U secquest -h localhost -F c -f C:\Users\Test_\backups-secquest\secquest-AAAA-MM-DD.dump secquest
```

Restauração em um banco novo (criado antes com `CREATE DATABASE secquest_restaurado OWNER secquest;`):

```powershell
& "C:\Program Files\PostgreSQL\18\bin\pg_restore.exe" -U secquest -h localhost -d secquest_restaurado --no-owner C:\Users\Test_\backups-secquest\secquest-AAAA-MM-DD.dump
```

### 5.10 Atualizar o app instalado (PWA)

Depois de gerar um pacote novo e subir o `.jar` (passo 5 da seção 5.11):

1. Fechar o app instalado e abrir de novo. Pode ser preciso abrir duas vezes: a primeira baixa a versão nova, a segunda a mostra.
2. Se ainda aparecer a tela antiga, usar **Forçar parada** nas informações do app e abrir de novo.

**Defeito corrigido na 03B:** dentro de um `.jar` todo arquivo tem a data de 1980; o servidor respondia "não mudou" para o `sw.js` novo e o app instalado não atualizava. Agora a tela é revalidada pelo conteúdo (ETag, sem `Last-Modified`), com teste de regressão. Detalhes em [03b-fidelidade.md](docs/etapas/03b-fidelidade.md), seção 5.4.

Detalhes e verificações em [03-publicacao-android.md](docs/etapas/03-publicacao-android.md).

### 5.11 Uso diário: subir, parar e atualizar

**Subir** (na pasta `backend`, onde fica `config\application-local.properties`):

```powershell
cd backend
java -jar target\secquest-backend-0.1.0.jar
```

Abrir `http://localhost:8080/`. O acesso pelo celular (5.7) continua guardado no Tailscale; confira com `tailscale serve status`. Para o app subir sozinho ao entrar no Windows, veja a seção 5.12.

**Parar:** `Ctrl+C` na janela onde o `.jar` foi iniciado. Se não souber qual janela é, ache o processo que está na porta 8080 e pare **pelo identificador**, nunca pelo nome (`-Name java` pararia qualquer Java):

```powershell
Get-NetTCPConnection -State Listen -LocalPort 8080 | Select-Object OwningProcess
Get-Process -Id <PID>     # conferir que é o java do SecQuest
Stop-Process -Id <PID>
```

**Atualizar o app (a ordem correta, escrita só aqui).** No Windows um `.jar` em execução fica travado e não pode ser sobrescrito; o `gerar-pacote.ps1` apaga e recria `backend\target`, então falha se o app estiver no ar. Por isso:

1. **Parar o app** (acima; se o início automático estiver instalado, `.\scripts\inicio-automatico.ps1 -Parar`). Se houver um `npm run dev` aberto, feche também: ele trava arquivos que o `npm ci` precisa trocar.
2. **Backup**, se a atualização trouxer migração nova (seção 5.9). As migrações V1 a V8 já estão no banco real; sem migração nova, o backup antes não é obrigatório, mas continua sendo o procedimento seguro.
3. **Gerar o pacote:** `.\scripts\gerar-pacote.ps1` (seção 5.6).
4. **Subir de novo** (comando acima; com o início automático, `.\scripts\inicio-automatico.ps1 -Iniciar`).
5. **Atualizar o app no celular** (seção 5.10).

**Backup e restauração:** seção 5.9. Os comandos dela foram testados em cluster temporário na Etapa 03 ([03-publicacao-android.md](docs/etapas/03-publicacao-android.md)).

### 5.12 Início automático com o Windows (opcional)

O script `scripts\inicio-automatico.ps1` usa o Agendador de Tarefas do Windows. A tarefa se chama `SecQuest`, é do seu usuário, dispara ao entrar no Windows e **não precisa de administrador** (se o Windows exigir, o script para e avisa, sem contornar). Ela roda `javaw -jar backend\target\secquest-backend-0.1.0.jar` com a pasta de trabalho `backend` e o caminho completo do `java.exe` resolvido na hora da instalação (o `javaw.exe` fica na mesma pasta e **não cria janela de console**; o `java.exe` criaria, e essa janela aparecia vazia depois de reiniciar o Windows). A configuração do banco vem do mesmo mecanismo de hoje (`backend\config\application-local.properties`, fora do Git); **a tarefa não guarda senha**, nem na linha de comando nem em variável de ambiente.

| Comando (na raiz do projeto) | O que faz |
| ---------------------------- | --------- |
| `.\scripts\inicio-automatico.ps1 -Instalar` | Cria a tarefa. Não inicia nada. |
| `.\scripts\inicio-automatico.ps1 -Status` | Só lê: mostra a tarefa, quem está na porta 8080, os logs, o jar e o java. |
| `.\scripts\inicio-automatico.ps1 -Iniciar` | Inicia a tarefa agora. Se a 8080 já estiver ocupada, avisa e não faz nada. |
| `.\scripts\inicio-automatico.ps1 -Parar` | Encerra só o app que a tarefa iniciou, pelo identificador do processo. |
| `.\scripts\inicio-automatico.ps1 -Remover` | Apaga a tarefa. Não apaga jar, banco nem logs. |

- **Logs** (fora do repositório, em `%LOCALAPPDATA%\SecQuest\logs`): `secquest.log` (saída normal do app, mais uma linha com o código de saída no fim) e `secquest.erro.log` (saída de erro). A cada início, cada um vira `secquest.anterior.log` e `secquest.erro.anterior.log`; só esses quatro ficam. Não há janela para fechar: para encerrar use `-Parar`.
- **Se o app cair:** o Agendador tenta de novo até 3 vezes, com 1 minuto de intervalo. Depois disso, para: veja o log.
- **A janela do PowerShell:** depois de entrar no Windows aparece uma janela do PowerShell vazia. É o `powershell.exe` que o Agendador abre para rodar o `-Executar` e ficar esperando o app terminar (o app em si, o `javaw`, não tem janela). Causa provável: o `-WindowStyle Hidden` só esconde o console depois que ele foi criado e, com o Windows Terminal como terminal padrão, o pedido pode ser ignorado. Ela pode ser minimizada ou fechada **sem derrubar o app** (testado pelo Galdino com o app real em 31/12/2026). Depois que ela é fechada, o `-Status` mostra a tarefa `Ready` (e não `Running`), o resultado `3221225786` (código `0xC000013A`, console encerrado) e a 8080 "ocupada pelo app iniciado pela tarefa" com o PID certo; o `-Parar` continua achando o app pelo PID gravado e encerrando só ele. Sem a janela (que é o processo que espera o app), o Agendador não vê mais se o app cai: o reinício automático após falha não vale nesse caso, e o app precisa ser iniciado de novo com `-Iniciar`.
- **Atualizar o pacote com a tarefa instalada:** `-Parar`, depois `.\scripts\gerar-pacote.ps1`, depois `-Iniciar` (a mesma ordem da seção 5.11).
- **Como saber que deu certo:** `-Status` mostra a tarefa `Ready` ou `Running`, a porta 8080 "ocupada pelo app iniciado pela tarefa" e o `secquest.log` com a linha de início do Spring Boot (o `secquest.erro.log` costuma ficar vazio); `http://localhost:8080/api/saude` responde.
- **Não mexe no Tailscale:** o `tailscale serve --bg` já fica guardado no Tailscale. Nunca use `tailscale funnel` nem `tailscale serve reset`.

> **O que foi testado:** a sintaxe do script, o `-Status`, a lógica de início, log e parada com um jar de mentira numa porta de teste (código de saída repassado, rotação do log, PID, `-Parar` só pelo PID, recusa quando a porta está ocupada) e, na prática, em 22/12/2026, o `-Instalar` (sem administrador) e o `-Iniciar` com a 8080 livre (o app subiu, `/api/saude` respondeu 200, log e PID conferidos); em 30/12/2026, o `-Parar` e o `-Iniciar` reais com o `javaw` e, depois de reiniciar o Windows (teste do Galdino), o app subiu sozinho ao entrar e `/api/saude` respondeu 200 no PC (`localhost:8080`) e no celular; em 31/12/2026, o Galdino fechou a janela do PowerShell com o app real e o app continuou funcionando. **Ainda não testados:** o reinício automático após falha, o `-Remover` e a atualização do pacote com a tarefa instalada.

---

## 6. Como Testar

```powershell
cd backend
.\mvnw.cmd test
```

```powershell
cd frontend
npm run lint
npm run build
```

---

*Documento do projeto SecQuest — Portfólio Galdino*
