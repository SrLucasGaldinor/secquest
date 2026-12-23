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
| 05B   | Arte final de 50 conquistas e 31 badges (WebP) | Concluída | [05b-arte-conquistas-badges.md](docs/etapas/05b-arte-conquistas-badges.md) |

O inventário de itens do protótipo e o status de cada um estão em [paridade-prototipo.md](docs/paridade-prototipo.md). A próxima é a Etapa 05C (ícones do PWA, quando as imagens estiverem prontas), depois a 06 (quiz e trilha).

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
  scripts/       gerar-pacote.ps1 (gera o .jar completo)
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

> **Antes de subir o pacote da Etapa 04 no banco real, faça o backup (seção 5.9).** As migrações V5 a V8 rodam uma vez, na primeira subida, e o histórico já existente vira saldo de circuitos e conquistas (sem avisos).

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

O backup contém todos os estudos; guarde-o fora do repositório (por exemplo `C:\Users\Test_\backups-secquest\`), que nunca entra no Git. O `pg_dump` pede a senha; não a coloque em comando nem em arquivo.

```powershell
& "C:\Program Files\PostgreSQL\18\bin\pg_dump.exe" -U secquest -h localhost -F c -f C:\Users\Test_\backups-secquest\secquest-AAAA-MM-DD.dump secquest
```

Restauração em um banco novo (criado antes com `CREATE DATABASE secquest_restaurado OWNER secquest;`):

```powershell
& "C:\Program Files\PostgreSQL\18\bin\pg_restore.exe" -U secquest -h localhost -d secquest_restaurado --no-owner C:\Users\Test_\backups-secquest\secquest-AAAA-MM-DD.dump
```

### 5.10 Atualizar o app instalado (PWA)

Depois de gerar um pacote novo e reiniciar o `.jar`:

1. Fechar o app instalado e abrir de novo. Pode ser preciso abrir duas vezes: a primeira baixa a versão nova, a segunda a mostra.
2. Se ainda aparecer a tela antiga, usar **Forçar parada** nas informações do app e abrir de novo.

**Defeito corrigido na 03B:** dentro de um `.jar` todo arquivo tem a data de 1980; o servidor respondia "não mudou" para o `sw.js` novo e o app instalado não atualizava. Agora a tela é revalidada pelo conteúdo (ETag, sem `Last-Modified`), com teste de regressão. Detalhes em [03b-fidelidade.md](docs/etapas/03b-fidelidade.md), seção 5.4.

Detalhes e verificações em [03-publicacao-android.md](docs/etapas/03-publicacao-android.md).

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
