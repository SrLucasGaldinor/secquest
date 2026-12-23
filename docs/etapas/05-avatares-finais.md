# Relatório Técnico — Etapa 05: Avatares Finais (20 WebP)

---

## Identificação

| Campo                 | Informação                                                    |
| --------------------- | ------------------------------------------------------------- |
| **Título do Projeto** | SecQuest — os 20 avatares finais, um por rank                 |
| **Data de Execução**  | 21 e 22 de Dezembro de 2026                                   |
| **Responsável**       | Galdino                                                       |
| **Ambiente**          | Windows 11, JDK 21, Node.js 24, PostgreSQL 18 (cluster temporário), Python com Pillow |
| **Status**            | Concluído. O Galdino aprovou os 20 avatares na página de conferência; a conferência no app real (PC e celular) ainda não foi registrada (ver seção 6) |

---

## 1. Objetivo

> Trocar os 10 avatares PNG do app pelos 20 avatares finais aprovados pelo Galdino, em WebP, e ajustar o precache do PWA para incluí-los. Esta etapa não tem migração, não muda o backend e não toca no banco.

---

## 2. O que foi implementado

| Onde | O que mudou |
| ---- | ----------- |
| `frontend/src/arte/avatar-01.webp` a `avatar-20.webp` | Os 20 avatares: 400×400, com transparência (alfa), um por rank. Os 10 `avatar-NN.png` antigos foram apagados. |
| `frontend/src/arte.ts` | Importa os 20 WebP e monta `AVATARES`. `avatarDoRank(indice)` continua com `Math.min(indice, AVATARES.length - 1)`. |
| `frontend/vite.config.ts` | `globPatterns` do Workbox passou a incluir `webp`. Nada mais mudou no service worker; continua sem cache de `/api`. |
| `docs/arte/avatares/` | `manifesto-avatares.json` (tamanho e SHA-256 de cada PNG mestre e de cada WebP), `gerar-webp-avatares.py`, `recortar-avatar.py`, `gerar-avatar-18.py` e `previa-avatares-1-a-20.png`. |

Nenhum CSS mudou. O tamanho do avatar na tela é o do protótipo: 92 px dentro do anel de 120 px (tela inicial), 112 px com borda de 1 px `#2b3a4a` (Loja) e 136 px (Perfil).

**Onde ficam os avatares:** os WebP que o app usa estão em `frontend/src/arte/`. Os PNG mestres **não** vão ao Git: ficam fora do repositório, em `referencia\avatares\png\` (e as artes brutas em `referencia\avatares\brutos\`).

**Os 20 níveis:** do 1 ao 9 sem aura; do 10 ao 20 com aura. O nível 18 (Mr. Robot) é definitivo (arte bruta de 2048 px, recorte e enquadramento de escala 1,08 e deslocamento x=6, y=21, registrados no manifesto).

---

## 3. Como rodar

```powershell
.\scripts\gerar-pacote.ps1
cd backend
java -jar target\secquest-backend-0.1.0.jar
```

Esta etapa não tem migração. Se o pacote da Etapa 04 ainda não estiver no banco real, **faça o backup antes (README, seção 5.9)**: as migrações V5 a V8 rodam na primeira subida.

Para atualizar o app instalado no celular, veja a seção 5.10 do README (fechar e abrir o app, às vezes duas vezes; se não pegar, Forçar parada).

---

## 4. Como testar

| Verificação | Resultado |
| ----------- | --------- |
| `npm run lint` e `npm run build` | Limpos. O `dist/sw.js` lista os 20 `avatar-NN-<hash>.webp` e nenhum PNG de avatar. |
| `mvnw -Pempacotar clean package` | **107 testes, 0 falhas** (H2; nenhum toca a porta 5432). |
| SHA-256 dos 20 WebP contra o manifesto | Batem; tamanho total 629.596 bytes. |
| Blocos de cada WebP | Só `VP8X`, `ALPH` e `VP8`; 400×400 com alfa. |
| Pixels (decodificados no Chrome) | Os 4 cantos de cada avatar têm alfa 0, e as 20 imagens são distintas. |
| `avatarDoRank(0..19)` | Devolve os 20 arquivos, distintos e em ordem; o índice 25 devolve o 20. |
| Jar novo em cluster temporário (porta 8082, só localhost) | Os 20 `/assets/avatar-NN-<hash>.webp` respondem 200, `Content-Type: image/webp` e `Content-Length` igual ao do arquivo. |
| Segredos no `.jar` | Nenhuma senha de banco nem endereço da tailnet dentro do jar (conferido sem imprimir). |
| CSS do `img` do avatar contra o protótipo (linhas 86, 511 e 644) | Igual nos três tamanhos; nenhuma divergência. |

**Peso, antes e depois:**

| | Antes (10 PNG) | Depois (20 WebP) |
| --- | --- | --- |
| Entradas do precache | 45 | 55 |
| Precache | 2397,58 KiB | 1734,90 KiB |
| `dist/assets` | 2.727.099 bytes | 2.048.507 bytes |
| `.jar` | 55.268.839 bytes | 54.637.415 bytes |

**Regenerar os WebP e conferir o SHA-256** (no PC, dentro de `referencia\avatares`):

```powershell
python gerar-webp-avatares.py
```

O script converte `png/avatar-NN.png` (400×400 RGBA) em `webp/avatar-NN.webp` (qualidade 88, alfa 100, método 6), **para** se algum arquivo ganhar bloco que não seja `VP8X`, `ALPH` ou `VP8`, compara cada WebP com o PNG mestre (média abaixo de 4 e máxima abaixo de 120, em 255) e regrava o manifesto. Para conferir antes de copiar ao app, compare o SHA-256 de cada WebP com o `sha256_webp` do manifesto (por exemplo, com `Get-FileHash`). Para refazer o recorte do 18: `python gerar-avatar-18.py brutos/avatar-18-aura-2048.png png/avatar-18.png` (requer `scipy`).

---

## 5. Decisões tomadas

| # | Decisão |
| - | ------- |
| 1 | **A arte final aprovada e centralizada em 21/12/2026 vale**, mesmo sendo mais nova que o protótipo. Registrado como Z14 na matriz (o arquivo é WebP; o desenho e o CSS são os do protótipo). |
| 2 | **Os níveis 10 a 20 têm aura.** |
| 3 | **O nível 18 (Mr. Robot) é definitivo.** Ele entrou como provisório; o Galdino aprovou a arte e o manifesto passou a `provisorio=false` (o script antigo foi substituído por `gerar-avatar-18.py`). O Galdino conferiu o enquadramento do 18, como o dos outros níveis, e aprovou. |
| 4 | **Só WebP no Git.** Os PNG mestres ficam em `referencia\avatares\png\`. O manifesto, os scripts e a prévia vão para `docs/arte/avatares/`, e isso permite refazer os arquivos. |
| 5 | **Nomes `avatar-NN.webp` (01 a 20)**, e só os 10 `avatar-NN.png` antigos de avatar foram apagados. `Math.min(indice, AVATARES.length - 1)` **fica**: se o servidor um dia devolver um rank além do 20º, a tela mostra o último avatar em vez de acessar posição inexistente e quebrar. |
| 6 | **Nenhum CSS muda e nenhum enquadramento é ajustado sem o Galdino.** Se um avatar parecer mal enquadrado, mostro qual e em que tamanho e pergunto. |
| 7 | **Tag `etapa-05`.** |
| 8 | **Acréscimos fora do protótipo entram na matriz como Z** (Z14). |
| 9 | **Os WebP precisam ser gerados no PC e não podem passar por ferramenta que acrescente metadados.** Uma ferramenta da plataforma de chat acrescentou um bloco C2PA de 5.768 bytes a cada WebP, e o SHA-256 deixou de bater com o manifesto (a imagem em si, blocos `VP8X`, `ALPH` e `VP8`, era idêntica). O script agora para se aparecer bloco extra. O SHA-256 do manifesto é o dos arquivos gerados por esse script: o libwebp pode mudar o byte a byte entre versões, e por isso o manifesto é regravado pelo mesmo script. |

---

## 6. O que ficou de fora

- **Conferido pelo Galdino em 22/12/2026:** os 20 avatares, na página de conferência, nos três tamanhos (92, 112 com borda e 136), incluindo o 18, o 13 e o 15. Aprovou todos, sem pedir ajuste.
- **Não conferido visualmente:** os avatares dentro do app real, no PC e no celular (tela inicial, Loja e Perfil, depois de atualizar o PWA). Esta etapa não fez esse registro; a página de conferência usa os mesmos arquivos e os mesmos tamanhos, mas não é o app.
- **Etapa 05B:** as 24 conquistas e os 24 badges com imagem provisória e os ícones do PWA (A6). As imagens finais ainda não existem; são do Galdino.
- **Banco real:** nada desta etapa foi gravado nele.
- **Atualização futura:** quiz e trilha.

---

## 7. Próxima etapa

**Etapa 05B:** as 24 conquistas, os 24 badges e os ícones do PWA, quando as imagens estiverem prontas. Depois, uma **atualização futura**: quiz e trilha.

---

*Documento do projeto SecQuest — Portfólio Galdino*
