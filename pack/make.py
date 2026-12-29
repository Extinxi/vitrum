"""Draws the Vitrum resource pack from the Minecraft you already have.

    python pack/make.py path/to/minecraft-client.jar [Vitrum.zip]

The old pictures are only read, to find out where every place, arrow and button is."""
import io, json, os, sys, zipfile
from PIL import Image, ImageDraw
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
if len(sys.argv) < 2: sys.exit(__doc__)
JAR = sys.argv[1]; ZIP = sys.argv[2] if len(sys.argv) > 2 else 'Vitrum.zip'
S = 3            # one texture pixel per screen pixel at GUI scale 3
SPR = 'assets/minecraft/textures/gui/sprites/'
jar = zipfile.ZipFile(JAR); out = {}

def glass(w, h, r, fill, line, inset=0, corners=(1, 1, 1, 1), width=1, sheen=None):
    """A see-through pane of w x h GUI pixels: tinted fill, light from above and a bright thin edge. Colours are (grey or rgb, alpha)."""
    k = 4; W, H = round(w * S), round(h * S); o = round(inset * S * k)
    def mask(shrink):
        m = Image.new('L', (W * k, H * k), 0)
        ImageDraw.Draw(m).rounded_rectangle((o + shrink, o + shrink, W * k - 1 - o - shrink, H * k - 1 - o - shrink), max(0, r * S * k - shrink), fill=255, corners=tuple(map(bool, corners)))
        return m.resize((W, H), Image.LANCZOS)
    f, fa = fill; l, la = line; f, l = ((c,) * 3 if isinstance(c, int) else c for c in (f, l))
    if sheen is None: sheen = min(44, 12 + la // 4) if la else 0
    outer, inner = mask(0), mask(width * k); img = Image.new('RGBA', (W, H), (0, 0, 0, 0)); px = img.load(); A, B = outer.load(), inner.load()
    def over(c, a, d, b):      # colour d with alpha b laid over colour c with alpha a (0 to 1)
        t = b + a * (1 - b)
        return (tuple((d[i] * b + c[i] * a * (1 - b)) / t for i in range(3)) if t else c), t
    for y in range(H):
        v = y / max(1, H - 1); light = sheen / 255 * max(0, 1 - v / .6) ** 1.6
        for x in range(W):
            cover = A[x, y] / 255
            if not cover: continue
            c, a = over(f, fa / 255, (255, 255, 255), light)
            if la:
                e = max(0, cover - B[x, y] / 255); u = (x / max(1, W - 1) + v) / 2
                c, a = over(c, a, l, min(1, la / 255 * (1.45 - .95 * u)) * e)
            px[x, y] = (*(round(q) for q in c), round(255 * a * cover))
    return img

def put(name, img, w=None, h=None, border=None, inner=True):
    b = io.BytesIO(); img.save(b, 'PNG'); out[SPR + name + '.png'] = b.getvalue()
    if border is not None:
        s = {"type": "nine_slice", "width": w, "height": h, "border": border}
        if inner: s["stretch_inner"] = True
        out[SPR + name + '.png.mcmeta'] = json.dumps({"gui": {"scaling": s}}).encode()

TINT = (20, 22, 30)
INK, LINE, STRONG = (TINT, 92), (255, 0x50), (255, 0xB4)
UP = ((255, 255, 255), 56); OFF = (TINT, 48); OFFL = (255, 0x24); CARD = ((16, 18, 24), 170); TIP = ((18, 20, 28), 232)
for n, f, l in (('', INK, LINE), ('_highlighted', UP, STRONG), ('_disabled', OFF, OFFL)):
    put('widget/button' + n, glass(200, 20, 7, f, l), 200, 20, 8)
put('small/main', glass(200, 20, 7, ((36, 88, 232), 240), LINE), 200, 20, 8); put('small/main_highlighted', glass(200, 20, 7, ((62, 116, 255), 250), STRONG), 200, 20, 8)      # the main button of a screen
for n, l in (('', LINE), ('_highlighted', STRONG)):
    put('widget/slider' + n, glass(200, 20, 7, INK, l), 200, 20, 8)
    put('widget/text_field' + n, glass(200, 20, 7, INK, l), 200, 20, 8)
put('widget/slider_handle', glass(8, 20, 3, ((179, 183, 193), 255), (255, 0), 2), 8, 20, {"left": 3, "top": 6, "right": 3, "bottom": 6})
put('widget/slider_handle_highlighted', glass(8, 20, 3, ((242, 242, 240), 255), (255, 0), 2), 8, 20, {"left": 3, "top": 6, "right": 3, "bottom": 6})
for n, l in (('', LINE), ('_highlighted', STRONG)):
    put('widget/checkbox' + n, glass(20, 20, 6, INK, l, 1))
    c = glass(20, 20, 6, UP, STRONG, 1); big = Image.new('L', (240, 240), 0)
    ImageDraw.Draw(big).line([(70, 125), (105, 160), (172, 85)], fill=255, width=20, joint='curve')
    c.paste((242, 242, 240, 255), mask=big.resize((60, 60), Image.LANCZOS)); put('widget/checkbox_selected' + n, c)
tab = {"left": 7, "top": 7, "right": 7, "bottom": 1}
for n, f, l in (('', OFF, LINE), ('_highlighted', INK, STRONG), ('_selected', UP, LINE), ('_selected_highlighted', UP, STRONG)):
    put('widget/tab' + n, glass(130, 24, 6, f, l, corners=(1, 1, 0, 0)), 130, 24, tab)
put('widget/scroller', glass(6, 32, 2, ((179, 183, 193), 200), (255, 0), 1), 6, 32, {"left": 2, "top": 4, "right": 2, "bottom": 4})
put('widget/scroller_background', glass(6, 32, 2, ((255, 255, 255), 18), (255, 0), 1), 6, 32, {"left": 2, "top": 4, "right": 2, "bottom": 4})
put('popup/background', glass(236, 34, 9, CARD, LINE), 236, 34, 10)
put('tooltip/background', glass(100, 100, 5, TIP, LINE, 6), 100, 100, 13)
put('tooltip/frame', Image.new('RGBA', (300, 300), (0, 0, 0, 0)), 100, 100, 13)
put('gamemode_switcher/slot', glass(26, 26, 6, INK, LINE)); put('gamemode_switcher/selection', glass(26, 26, 6, (255, 26), (255, 0xE0)))
for n in ('advancement', 'recipe'): put('toast/' + n, glass(160, 32, 7, CARD, LINE))
put('toast/tutorial', glass(160, 32, 7, CARD, LINE), 160, 32, 8)
put('toast/now_playing', glass(160, 32, 7, CARD, LINE), 160, 32, 8)

exec(compile(open(os.path.join(HERE, 'items.py'), encoding='utf8').read(), 'items.py', 'exec'))
exec(compile(open(os.path.join(HERE, 'symbols.py'), encoding='utf8').read(), 'symbols.py', 'exec'))
exec(compile(open(os.path.join(HERE, 'menus.py'), encoding='utf8').read(), 'menus.py', 'exec'))

out['pack.mcmeta'] = json.dumps({"pack": {"min_format": [102, 0], "max_format": [104, 0], "description": "A glass look for Minecraft. By Extinxi"}}).encode()
for n in ('LICENSE.md', 'CREDITS.md'):
    p = os.path.join(HERE, '..', n)
    if os.path.exists(p): out[n] = open(p, 'rb').read()
with zipfile.ZipFile(ZIP, 'w', zipfile.ZIP_DEFLATED) as z:
    for n, b in out.items(): z.writestr(n, b)
print(len(out), 'files in', ZIP)
