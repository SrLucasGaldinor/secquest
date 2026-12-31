# Relatório Técnico — Etapa 09: alertas do Dependabot e atualização segura de dependências

---

## Identificação

| Campo                 | Informação                                                    |
| --------------------- | ------------------------------------------------------------- |
| **Título do Projeto** | SecQuest — correção dos alertas do Dependabot no frontend     |
| **Data de Execução**  | 31 de Dezembro de 2026                                        |
| **Responsável**       | Galdino                                                       |
| **Ambiente**          | Windows 11, JDK 21.0.13, Node 24.18.0, npm 11.16.0, PostgreSQL 18.4 (cluster temporário), PowerShell 5.1 |
| **Status**            | Concluída (conferida e liberada pelo Galdino em 31/12/2026) |

---

## 1. Objetivo

> Ler os 4 alertas do Dependabot abertos depois que o repositório ficou público, decidir o que corrigir e aplicar a menor atualização possível, sem mudar o comportamento do app.

---

## 2. O que foi implementado

| Item | Descrição |
| ---- | --------- |
| Leitura dos alertas | Os 4 alertas (#1, #3, #4 e #5) são de dependências **indiretas** e **só de desenvolvimento**, no `frontend/package-lock.json`. O Galdino colou a lista (o `gh` não está instalado). Os alertas de CodeQL, malware e Secret scanning não foram lidos aqui. |
| Correção | `"overrides": { "glob": "^15.0.14" }` no `frontend/package.json`. O `package-lock.json` passou a resolver `glob 15.0.20` e `minimatch 11.0.31`. |
| Efeito no lock | 13 pacotes saíram (só o `glob 11` os usava), 1 entrou (`@isaacs/nonrecursive-glob-match`) e 4 mudaram de versão (`glob`, `minimatch`, `brace-expansion` 5.1.4 para 5.1.6 e `path-scurry` 2.0.2 para 4.1.8). Todos de desenvolvimento; nada fora desse grupo. |
| Backend | Nenhuma mudança: nenhum alerta é do Maven. |

---

## 3. Como rodar

Nada muda no uso. Para o app em uso receber a mudança, siga a ordem do [README, seção 6.2](../../README.md): parar o app, `git pull`, gerar o pacote, subir de novo. Depois, conferir o app no PC e no celular.

---

## 4. Como testar

Num clone limpo temporário (`%TEMP%\secquest-teste-deps`, apagado no fim), com PostgreSQL temporário na porta 55432 e o app na porta 18081. O app real (8080), o banco real (5432), o Tailscale e a tarefa SecQuest não foram tocados.

| Verificação | Resultado |
| ----------- | --------- |
| `npm ci` | `found 0 vulnerabilities` |
| `npm run lint` | sem avisos, código de saída 0 |
| `npm run build` | PWA com **121** entradas de precache, antes e depois |
| `sw.js` antes e depois, como conjunto de (url, revision) e sem olhar a ordem | 0 diferenças |
| `npm audit` (completo) e `npm audit --omit=dev` | 0 vulnerabilidades (antes: 4 moderadas no completo e 0 em produção) |
| `mvnw.cmd -Pempacotar clean package` | 107 testes, 0 falhas, 0 erros |
| Jar | 55 253 906 bytes, com `static/index.html` e `static/sw.js`, 0 entradas `application-local` |
| App na 18081 | `/api/saude` com status `ok`, banco `ok`, versão 0.1.0; `/` e `/sw.js` respondem 200; Flyway aplicou V1 a V8 |

Observação: o `glob 15` exige Node 20 ou 22 em diante (`engines: 20 || >=22`); o Node da máquina é o 24.18.0.

---

## 5. Decisões tomadas

| # | Decisão |
| - | ------- |
| 1 | Corrigir os 4 alertas, mesmo com risco real quase nulo: o `glob` e o `minimatch` só rodam no build, para listar arquivos do precache, com padrões fixos do `vite.config.ts`. A correção é pequena e não afeta o app em execução. |
| 2 | Usar `overrides` do npm. O `vite-plugin-pwa 2.0.0` e o `workbox-build 7.4.1` já são as últimas versões e o `workbox-build` ainda pede `glob ^11`. |
| 3 | Descartar o `npm audit fix --force`: ele rebaixaria o `vite-plugin-pwa` para 1.1.0. |
| 4 | Aceitar o salto de versão principal do `glob` (11 para 15), aprovado pelo Galdino por ser indireto e só de desenvolvimento. O `workbox-build` usa só `globSync`, e o build gerou o mesmo precache. |

**Para lembrar: remover o override quando o `workbox-build` trouxer `glob >= 15.0.14`** (conferir com `npm view workbox-build dependencies.glob`).

---

## 6. O que ficou de fora

| Item | Motivo |
| ---- | ------ |
| Dependabot security updates e `dependabot.yml` | Desligados de propósito: o Galdino revisa cada atualização. |
| Alertas de CodeQL, malware e Secret scanning | Sem o `gh`, não foram lidos nesta etapa. |
| Alerta fechado (provavelmente GHSA-3g3m-2fjr-6pw4, do `glob`) | Não confirmado; o `npm audit` mostra esse aviso na mesma faixa, e ele também some com a correção. |
| Atualizar versões que nenhum alerta pede | Fora do escopo. |
| Endurecimento HTTP (Origin e Host, achado da Etapa 08) | Continua proposto, sem implementação. |

---

## 7. Próxima etapa

A tag `etapa-09` e o push foram feitos após a conferência do Galdino. A atualização do app em uso fica para depois da Etapa 10. Próximos: Etapa 05C (ícones), a migração para o notebook servidor e, se ele aprovar, o endurecimento HTTP.

---

## Conceitos para revisar

1. **Dependência direta e indireta (transitiva).** Direta é a que está no seu `package.json` (por exemplo, `vite-plugin-pwa`). Indireta é a que veio de outra dependência (o `glob` veio do `workbox-build`). Você não a escolhe, e só consegue mudá-la atualizando o pai ou forçando com `overrides`.
2. **Dependência de desenvolvimento versus de execução.** Uma falha no `glob` só importa se alguém controla o que ele lê. Aqui ele roda uma vez, no build, com padrões fixos, e não vai para o jar; por isso o risco é bem menor que numa biblioteca que roda no app e recebe dados de fora.
3. **`overrides` do npm.** Obriga uma versão específica de um pacote indireto. Resolve o alerta, mas o pai não foi testado por quem o escreveu com essa versão; por isso o build e o precache foram comparados antes e depois.

---

*Documento do projeto SecQuest — Portfólio Galdino*
