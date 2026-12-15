# SecQuest

App pessoal gamificado para monitorar estudos de Segurança da Informação. Um usuário, sem login.

## Stack

- Backend (`backend/`): Java 21 + Spring Boot + PostgreSQL + Flyway.
- Frontend (`frontend/`): React + Vite + TypeScript, PWA.
- Configuração local do banco: `backend/config/application-local.properties` (ignorado pelo git e fora do jar; só o `.example` é versionado). Pacote completo: `scripts/gerar-pacote.ps1`.
- Acesso pelo celular só pela tailnet (`tailscale serve`). NUNCA expor o app com `tailscale funnel`: não há login.
- Persistência: Spring Data JPA com schema só pelo Flyway (`ddl-auto=validate`); regras puras em `com.secquest.regras`; testes em H2.

## Regras do projeto

- As regras do app (XP, nível, ofensiva, missões, Loja, conquistas) ficam no backend, em Java, com testes. O frontend só exibe.
- O dia vira à 00:00 em America/Sao_Paulo (use o bean `Clock`). Não existe apagar registro, só editar.
- Nomes de domínio em português (Atividade, Registro, Conquista); termos técnicos em inglês; comentários e documentação em português.
- Do protótipo NÃO portar: as constantes `TEST_*`, o seletor DEV de nível nem os dados de exemplo (`seedAch`, `seedActs`). Valores, títulos e curvas do protótipo ainda não são finais.
- Nunca versionar segredos, senhas, `.env`, `application-local.properties`, `node_modules`, `target`, `dist`.
- A documentação reflete SOMENTE o que está implementado e foi testado.
- Formato dos documentos: seguir o `README.md` de `C:\Users\Test_\laboratorio-ti\projeto-01-dhcp\` (cabeçalhos, estrutura, tom).

## Referências (somente leitura, fora do repositório)

- `C:\Users\Test_\Downloads\SecQuest\referencia\prototipo\Main.dc.html`: protótipo visual e de regras.

## Fluxo de cada etapa

1. Implementar.
2. Rodar os testes e o build.
3. Smoke test manual (subir backend e frontend e conferir o resultado).
4. Escrever `docs/etapas/NN-nome.md` e atualizar o `README.md` (tabela de etapas com status, como rodar). A etapa tem: Objetivo, O que foi implementado, Como rodar, Como testar, Decisões tomadas, O que ficou de fora, Próxima etapa.
5. Commits pequenos em português com prefixo (`feat`, `fix`, `docs`, `chore`, `test`), sem misturar assuntos.
6. Criar a tag `etapa-NN`.
7. Push da branch `main` e da tag para o GitHub.

## Regras de git

- Nunca fazer force push nem reescrever histórico já enviado.
- Antes de cada commit, mostrar `git status` e o resumo do que vai entrar. Não commitar nada que pareça segredo ou arquivo gerado.
- Se o push falhar por autenticação, PARAR e avisar: não usar token na URL nem outro método por conta própria.
