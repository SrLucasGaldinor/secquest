"""Converte os PNG mestres (png/avatar-NN.png, 400x400 RGBA) em WebP (webp/avatar-NN.webp)
e REGRAVA o manifesto (manifesto-avatares.json) com o tamanho e o SHA-256 dos arquivos gerados.

Uso (dentro da pasta referencia/avatares):  python gerar-webp-avatares.py
Requer: Pillow com suporte a WebP e NumPy.

O que o script garante:
- o WebP sai sem nenhum bloco de metadados (só VP8X, ALPH e VP8). Se algum arquivo aparecer com
  bloco extra (por exemplo C2PA, que algumas ferramentas acrescentam), o script PARA;
- cada WebP é comparado com o PNG mestre, os dois compostos sobre a cor do painel do app (#0e141b);
  a diferença média precisa ficar abaixo de 4 e a máxima abaixo de 120 (em 255);
- o manifesto passa a refletir exatamente os arquivos que estão em webp/ e em png/.

O SHA-256 de um WebP com perdas pode mudar se a versão do libwebp mudar. Por isso o manifesto
é regravado aqui: quem confere a integridade depois (por exemplo, antes de copiar para o app)
compara com o manifesto gerado por este mesmo script.
"""
import hashlib
import json
import os
import struct
import sys

import numpy as np
import PIL
from PIL import Image, features

PAINEL = (14, 20, 27)
BLOCOS_PERMITIDOS = {'VP8X', 'ALPH', 'VP8 '}
LIMITE_MEDIA, LIMITE_MAXIMA = 4.0, 120


def sobre_painel(im):
    fundo = Image.new('RGBA', im.size, PAINEL + (255,))
    fundo.alpha_composite(im.convert('RGBA'))
    return np.asarray(fundo.convert('RGB')).astype(float)


def blocos_riff(caminho):
    with open(caminho, 'rb') as f:
        dados = f.read()
    assert dados[:4] == b'RIFF' and dados[8:12] == b'WEBP', f'{caminho}: não é WebP'
    i, tipos = 12, []
    while i < len(dados):
        tipos.append(dados[i:i + 4].decode('latin1'))
        tamanho = struct.unpack('<I', dados[i + 4:i + 8])[0]
        i += 8 + tamanho + (tamanho & 1)
    return tipos


def sha256(caminho):
    with open(caminho, 'rb') as f:
        return hashlib.sha256(f.read()).hexdigest()


with open('manifesto-avatares.json', encoding='utf-8') as f:
    manifesto = json.load(f)
por_nivel = {x['nivel']: x for x in manifesto['niveis']}

os.makedirs('webp', exist_ok=True)
total = 0
for n in range(1, 21):
    png, webp = f'png/avatar-{n:02d}.png', f'webp/avatar-{n:02d}.webp'
    im = Image.open(png).convert('RGBA')
    assert im.size == (400, 400), f'{png}: esperado 400x400, veio {im.size}'
    # Pillow não copia metadados do PNG para o WebP quando exif/icc/xmp não são passados.
    im.save(webp, 'WEBP', quality=88, alpha_quality=100, method=6)
    extras = [t for t in blocos_riff(webp) if t not in BLOCOS_PERMITIDOS]
    if extras:
        sys.exit(f'{webp}: blocos inesperados {extras}. PARE e avise o Galdino.')
    dif = np.abs(sobre_painel(im) - sobre_painel(Image.open(webp)))
    media, maxima = float(dif.mean()), int(dif.max())
    if media > LIMITE_MEDIA or maxima > LIMITE_MAXIMA:
        sys.exit(f'{webp}: diferença alta contra o PNG (média {media:.2f}, máxima {maxima}).')
    tam = os.path.getsize(webp)
    total += tam
    x = por_nivel[n]
    x.update(png_mestre=png, sha256_png=sha256(png), webp=webp, webp_bytes=tam,
             sha256_webp=sha256(webp), diff_media_webp=round(media, 2), diff_max_webp=maxima)
    print(f'{n:02d}  {tam:>7} bytes  diferença média {media:.2f}  máxima {maxima}')

manifesto['total_webp_bytes'] = total
manifesto['gerado_com'] = {'pillow': PIL.__version__, 'libwebp': features.version('webp')}
with open('manifesto-avatares.json', 'w', encoding='utf-8') as f:
    json.dump(manifesto, f, ensure_ascii=False, indent=1)
print('total WebP:', total, 'bytes; manifesto regravado.')
