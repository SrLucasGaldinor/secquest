"""Gera o PNG mestre do nível 18 (Mr. Robot) a partir da arte bruta com aura de 2048 px.

A arte bruta definitiva está em brutos/avatar-18-aura-2048.png (SHA-256 ec0cd01c...).
1) recorta o fundo escuro (mesma função do recortar-avatar.py) e reduz para 400x400;
2) aplica o enquadramento usado nos níveis 19 e 20: escala 1,08 e deslocamento x=6, y=21,
   cortando o que passar do quadro de 400x400.

Uso (dentro de referencia/avatares):
    python gerar-avatar-18.py brutos/avatar-18-aura-2048.png png/avatar-18.png
Depois rode `python gerar-webp-avatares.py` para refazer o WebP e o manifesto.
Requer: Pillow, NumPy e SciPy (python -m pip install scipy).

Observação: o recorte remove tudo que se parece com o fundo escuro (#0f141a). A barra preta
da direita do padrão de TV da arte tem quase a mesma cor, então ela sai recortada; sobre o
painel escuro do app ela seria invisível de qualquer forma.
"""
import sys
from importlib.machinery import SourceFileLoader

from PIL import Image

recortar = SourceFileLoader('recortar_avatar', 'recortar-avatar.py').load_module().recortar

ESCALA, DX, DY = 1.08, 6, 21
im, _ = recortar(sys.argv[1])
n = int(round(400 * ESCALA))
grande = im.resize((n, n), Image.LANCZOS)
tela = Image.new('RGBA', (400, 400), (0, 0, 0, 0))
tela.paste(grande, (DX, DY), grande)
tela.save(sys.argv[2])
print('gravado', sys.argv[2])
