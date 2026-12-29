# Inventory screens and the bar at the bottom of the screen. Runs inside make.py.
import math
from PIL import ImageChops
from collections import deque
from slotmap import SL
S = 2      # item screens are drawn at two screen pixels for each GUI pixel (see Small.java in the mod)
TEX = 'assets/minecraft/textures/gui/'
FLAT = (TINT, 34); SLOT, EDGE = ((255, 255, 255), 26), (255, 0xD0); IN = 2 / 3      # IN: how much smaller each box is than its place

def raw(name): return Image.open(jar.open(name)).convert('RGBA')
def save(path, img):
    b = io.BytesIO(); img.save(b, 'PNG'); out[path] = b.getvalue()
def smooth(mask):
    """A pixel shape (GUI pixels) as a soft shape in screen pixels."""
    w, h = mask.size; k = 4
    from PIL import ImageFilter
    m = Image.new('L', (w + 4, h + 4), 0); m.paste(mask, (2, 2))
    m = m.resize(((w + 4) * S * k, (h + 4) * S * k), Image.NEAREST).filter(ImageFilter.GaussianBlur(S * k * .55)).point(lambda v: 255 if v > 118 else 0)
    return m.resize(((w + 4) * S, (h + 4) * S), Image.LANCZOS).crop((2 * S, 2 * S, (w + 2) * S, (h + 2) * S))
def tint(mask, rgb, a=255):
    i = Image.new('RGBA', mask.size, (*rgb, 0)); i.putalpha(mask.point(lambda v: v * a // 255)); return i

GREY, DARK, WHITE, PANEL = (139, 139, 139), (55, 55, 55), (255, 255, 255), (198, 198, 198)
# Areas the game draws its own parts over, and slots that need drawing by hand (GUI pixels: x, y, w, h)
SKIP = {'villager': [(92, 16, 9, 144)], 'anvil': [(58, 19, 112, 18)], 'enchanting_table': [(59, 13, 110, 60)], 'loom': [(5, 18, 50, 50), (59, 12, 58, 59), (140, 7, 23, 42)],
        'brewing_stand': [(14, 12, 150, 66)], 'crafter': [(20, 12, 140, 62)],
        'stonecutter': [(50, 13, 68, 58)], 'grindstone': [(28, 12, 58, 60)]}
NOGREY = {'beacon': (0, 0, 230, 128)}      # old frames and dividers: only the coloured drawings stay
KEEP = {'anvil': (14, 6, 48, 39), 'smithing': (5, 6, 39, 40)}      # the hammers, exactly as they are
BOXES = {'stonecutter': [(51, 14, 66, 56)], 'loom': [(59, 12, 58, 58), (140, 7, 22, 42)]}
DIVIDE = {'crafting_table', 'inventory', 'dispenser', 'crafter', 'smithing'}      # small grids where each place matters get thin lines between the places
def line(img, x0, y0, x1, y1, a=70):      # GUI pixels, soft white
    img.alpha_composite(Image.new('RGBA', (round((x1 - x0) * S), round((y1 - y0) * S)), (255, 255, 255, a)), (round(x0 * S), round(y0 * S)))
def pane(img, x0, y0, x1, y1, r=6): img.alpha_composite(glass(x1 - x0, y1 - y0, r, SLOT, EDGE), (round(x0 * S), round(y0 * S)))
def trays(img, name, slots):
    """One crisp frame around every group of places, with air around the items. The items float inside it."""
    left = set(slots); groups = []
    while left:
        q = [left.pop()]; group = []
        while q:
            x, y = q.pop(); group.append((x, y))
            for p in ((x + 18, y), (x - 18, y), (x, y + 18), (x, y - 18)):
                if p in left: left.remove(p); q.append(p)
        xs, ys = sorted({p[0] for p in group}), sorted({p[1] for p in group}); groups.append([xs, ys, len(group)])
    bars = [g for g in groups if g[2] == 9 and len(g[1]) == 1]      # the nine places of the hotbar
    for g in groups:
        if g in bars and any(len(o[0]) == 9 and o[1][-1] + 22 == g[1][0] for o in groups): continue
        xs, ys, n = g; x0, y0, x1, y1 = xs[0], ys[0], xs[-1] + 16, ys[-1] + 16
        under = next((o for o in bars if o is not g and len(xs) == 9 and ys[-1] + 22 == o[1][0]), None)
        if under:      # inventory and hotbar share one frame with a thin line between them
            pane(img, x0 - 3, y0 - 3, x1 + 3, y1 + 25); line(img, x0 + 1, y1 + 2.5, x1 - 1, y1 + 3.5, 60)
        elif len(xs) == 9: pane(img, x0 - 3, y0 - 3, x1 + 3, y1 + 3)
        else:
            d = {'loom': 1, 'enchanting_table': 1.5}.get(name, 2); pane(img, x0 - d, y0 - d, x1 + d, y1 + d, 6 if n > 1 else 5)
            if name in DIVIDE and n > 1 and len(xs) > 1:
                for a in xs[1:]: line(img, a - 1.5, y0 - d + .5, a - 1, y1 + d - .5, 190)
                for b in ys[1:]: line(img, x0 - d + .5, b - 1.5, x1 + d - .5, b - 1, 190)
    return len(groups)
def outlined(m, a=200, fill=40):
    """A shape as clear glass with a crisp white edge, like the boxes."""
    from PIL import ImageFilter
    inner = m.filter(ImageFilter.MinFilter(3)); o = tint(inner, (255, 255, 255), fill); o.alpha_composite(tint(ImageChops.subtract(m, inner), (255, 255, 255), a)); return o
def pipes(img):      # brewing stand: from the top place down to the three bottles
    for x, y, u, v in ((82, 35, 83, 60), (74, 59, 83, 60), (87, 35, 88, 57), (92, 35, 93, 60), (92, 59, 101, 60)): line(img, x, y, u, v, 120)
    img.alpha_composite(glass(20, 6, 3, ((0, 0, 0), 50), (255, 0x90), sheen=0), (59 * S, 43 * S))
    for n, x, y, a in (('brew_progress', 97, 16, 60), ('bubbles', 63, 14, 45)):
        o = raw(SPR + 'container/brewing_stand/' + n + '.png'); k = Image.new('L', o.size, 0); k.putdata([255 if p[3] > 60 and min(p[:3]) > 215 else 0 for p in o.getdata()]); img.alpha_composite(outlined(smooth(k)) if n == 'brew_progress' else tint(k.resize((k.width * S, k.height * S), Image.NEAREST), (255, 255, 255), a), (x * S, y * S))
MORE = 6      # the game's menus are this much taller with the mod, to give the text above the inventory room (see TallMixin.java)
TALL = {'generic_54', 'hopper', 'shulker_box', 'dispenser', 'crafter', 'crafting_table', 'furnace', 'blast_furnace', 'smoker', 'brewing_stand', 'enchanting_table', 'anvil', 'smithing', 'grindstone', 'cartography_table', 'loom', 'stonecutter', 'villager', 'horse', 'nautilus'}
def screen(path, keep=()):
    name = path.split('/')[-1][:-4]
    src = raw(path); W, H = src.size; px = src.load()
    seen = [[False] * W for _ in range(H)]
    def flood(x, y, ok):
        q = deque([(x, y)]); seen[y][x] = True; pts = []
        while q:
            a, b = q.popleft(); pts.append((a, b))
            for c, d in ((a + 1, b), (a - 1, b), (a, b + 1), (a, b - 1)):
                if 0 <= c < W and 0 <= d < H and not seen[d][c] and ok(px[c, d]): seen[d][c] = True; q.append((c, d))
        return pts
    # the panels
    panels = []
    for y in range(H):
        for x in range(W):
            if not seen[y][x] and px[x, y][3] > 0:
                pts = flood(x, y, lambda p: p[3] > 0)
                xs = [p[0] for p in pts]; ys = [p[1] for p in pts]; b = (min(xs), min(ys), max(xs) + 1, max(ys) + 1)
                if (b[2] - b[0]) * (b[3] - b[1]) > 8000: panels.append(b)
    img = Image.new('RGBA', (W * S, H * S), (0, 0, 0, 0))
    inside = lambda x, y: any(b[0] <= x < b[2] and b[1] <= y < b[3] for b in panels)
    for y in range(H):
        for x in range(W):
            if px[x, y][3] and not inside(x, y): img.paste(px[x, y], (x * S, y * S, x * S + S, y * S + S))
    more = MORE if name in TALL else 0
    for b in panels:
        g = glass(b[2] - b[0], b[3] - b[1] + more, 11, FLAT, (255, 0x78)); img.paste(g, (b[0] * S, b[1] * S))
    # boxes sunk into the panel: slots, text fields, the window with the player
    seen = [[False] * W for _ in range(H)]; used = set(); slots = 0; places = set(SL[name][1] if name == 'generic_54' else sum(SL[name], [])) if name in SL else set()
    for y in range(H):
        for x in range(W):
            c = px[x, y]
            if seen[y][x] or not inside(x, y) or not c[3] or c[:3] in (PANEL, WHITE, DARK): continue
            pts = flood(x, y, lambda p: p == c)
            xs = [p[0] for p in pts]; ys = [p[1] for p in pts]; x0, y0, x1, y1 = min(xs), min(ys), max(xs) + 1, max(ys) + 1
            w, h = x1 - x0, y1 - y0
            if w >= 12 and h >= 12 and len(pts) >= .72 * w * h and w < 170 and (c[:3] == GREY or sum(c[:3]) < 200):
                put_box = True
                if c[:3] == GREY and w == 16 and h == 16 and name not in SL: places.add((x0, y0)); put_box = False
                if name == 'generic_54' and w == 16: put_box = False
                if any(x0 - 1 <= u + 8 <= x1 and y0 - 1 <= v + 8 <= y1 for u, v in places) and max(w, h) < 30: put_box = False
                if any(a <= x0 < a + u and d <= y0 < d + v for a, d, u, v in SKIP.get(name, ())): put_box = False
                full = len(pts) > .97 * w * h
                sl = glass(w + 2, h + 2 + (161 + more - y1 if name == 'villager' and h > 100 else 0), 4 if w < 30 else 6, SLOT if c[:3] == GREY else ((0, 0, 0), 46), EDGE, IN)
                if w <= 14 and h >= 40: put_box = False      # empty scroll tracks
                if name == 'inventory' and w > 30: put_box = False; pane(img, 28, 6, 74, 80)
                if put_box: img.alpha_composite(sl, ((x0 - 1) * S, (y0 - 1) * S)); slots += 1
                for a in range(x0 - 1, x1 + 1):
                    for d in range(y0 - 1, y1 + 1):
                        if px[a, d][:3] in (c[:3], DARK, WHITE, GREY) or full: used.add((a, d))
    # what is left: arrows, plus signs and coloured drawings
    m = Image.new('L', (W, H), 0); mp = m.load(); col = Image.new('RGBA', (W, H), (0, 0, 0, 0)); cp = col.load()
    for b in panels:
        for y in range(b[1] + 4, b[3] - 4):
            for x in range(b[0] + 4, b[2] - 4):
                c = px[x, y]
                if any(a <= x < a + w and d <= y < d + h for a, d, w, h in SKIP.get(name, ())): continue
                k, n = KEEP.get(name), NOGREY.get(name); flat = max(c[:3]) - min(c[:3]) < 14
                if k and k[0] <= x < k[2] and k[1] <= y < k[3]:
                    if c[3] and c[:3] != PANEL: cp[x, y] = c
                    continue
                if n and n[0] <= x < n[2] and n[1] <= y < n[3]:
                    if c[3] and not flat: cp[x, y] = c
                    continue
                if (x, y) in used or c[3] == 0 or c[:3] in (PANEL, WHITE, DARK): continue
                if max(c[:3]) - min(c[:3]) < 14: mp[x, y] = 255
                else: cp[x, y] = c
    if name == 'recipe_book':      # only the magnifying glass, not the old frame's line
        k = Image.new('L', m.size, 0); k.paste(m.crop((10, 13, 25, 29)), (10, 13)); m = k
    img.alpha_composite(tint(smooth(m), (255, 255, 255), 150) if name == 'recipe_book' else outlined(smooth(m))); img.alpha_composite(col.resize(img.size, Image.NEAREST))
    for a, d, w, h in BOXES.get(name, ()): img.alpha_composite(glass(w, h, 5 if w < 30 else 7, SLOT, EDGE, IN), (a * S, d * S)); slots += 1
    if name == 'brewing_stand': pipes(img)
    if more:
        top = max(p[1] for p in places) - 58; places = {(x, y + more if y >= top else y) for x, y in places}
    slots += trays(img, name, places)
    save(path, img); return slots

names = [n for n in jar.namelist() if n.startswith(TEX + 'container/') and n.endswith('.png') and 'gamemode' not in n] + [TEX + 'recipe_book.png']
print({n.split('/')[-1][:-4]: screen(n) for n in names if n in jar.namelist()})

# ---- small parts of the item screens
def spr(n): return raw(SPR + n + '.png')
def every(prefix): return [n[len(SPR):-4] for n in jar.namelist() if n.startswith(SPR + prefix) and n.endswith('.png')]
def meta(n):
    m = SPR + n + '.png.mcmeta'
    if m in jar.namelist(): out[m] = jar.read(m)
def redo(n, img): put(n, img); meta(n)
def sized(n, r, f, l, inset=0, corners=(1, 1, 1, 1)):
    w, h = spr(n).size; redo(n, glass(w, h, r, f, l, inset, corners))
sized('container/slot', 5, SLOT, EDGE)
redo('container/slot_highlight_back', glass(24, 24, 4, ((255, 255, 255), 64), (255, 0), 4, sheen=0)); redo('container/slot_highlight_front', Image.new('RGBA', (48, 48), (0, 0, 0, 0)))
for n in every('container/slot/'):      # the game's own outline, whole and white, with a soft shadow so it shows on any world
    m = spr(n).getchannel('A').point(lambda v: 255 if v > 30 else 0); m = m.resize((m.width * S, m.height * S), Image.NEAREST); o = Image.new('RGBA', m.size, (0, 0, 0, 0)); o.alpha_composite(tint(ImageChops.offset(m, 1, 1), (8, 10, 18), 110)); o.alpha_composite(tint(m, (255, 255, 255), 190)); redo(n, o)
for n in every('container/'):
    e = n.split('/')[-1]
    if e in ('scroller', 'scroller_disabled'):
        w, h = spr(n).size; redo(n, glass(w, h, 3, ((179, 183, 193), 230 if e == 'scroller' else 0), (255, 0), 1, sheen=0))
    elif e.startswith('tab_top'): sized(n, 6, FLAT if '_selected' in e else OFF, LINE, corners=(1, 1, 0, 0))
    elif e.startswith('tab_bottom'): sized(n, 6, FLAT if '_selected' in e else OFF, LINE, corners=(0, 0, 1, 1))
    elif 'beacon/button' in n or 'loom/pattern' in n or 'stonecutter/recipe' in n or 'enchantment_slot' in n or 'anvil/text_field' in n:
        f, l = (OFF, OFFL) if 'disabled' in e else (UP, STRONG) if 'highlighted' in e else (((255, 255, 255), 52), STRONG) if 'selected' in e else ((SLOT[0], 30), LINE)
        sized(n, 4 if min(spr(n).size) > 15 else 3, f, l)
    elif e == 'burn_progress':      # exactly the arrow that is in the menu, filled
        o = raw(TEX + 'container/furnace.png').crop((79, 34, 103, 50)); w, h = spr(n).size; m = Image.new('L', (w, h), 0); m.putdata([255 if p[:3] == GREY else 0 for p in o.crop((0, 0, w, h)).getdata()]); redo(n, tint(smooth(m), (242, 242, 240)))
    elif e in ('powered_redstone', 'unpowered_redstone'):      # crafter: the same arrow as in the other tables, red when it has power
        w, h = spr(n).size; k = 4; m = Image.new('L', (w * S * k, h * S * k), 0); u = S * k; q = h / 2; ImageDraw.Draw(m).polygon([(a * u, b * u) for a, b in ((.5, q - 1.5), (w - 7, q - 1.5), (w - 7, q - 6), (w - .5, q), (w - 7, q + 6), (w - 7, q + 1.5), (.5, q + 1.5))], fill=255)
        m = m.resize((w * S, h * S), Image.LANCZOS); g = outlined(m); g = g if e[0] == 'u' else tint(m, (255, 84, 84)); redo(n, g)
    elif e == 'brew_progress':      # only the white arrow, not the grey behind it
        o = spr(n); m = Image.new('L', o.size, 0); m.putdata([255 if a > 60 and min(r, g, b) > 225 else 0 for r, g, b, a in o.getdata()]); redo(n, tint(smooth(m), (242, 242, 240)))
    elif e.startswith('effect_background'): sized(n, 6, INK, LINE if 'ambient' not in e else ((143, 219, 239), 0x70))
for n in ('horse/chest_slots',):
    w, h = spr('container/' + n).size; g = Image.new('RGBA', (w * S, h * S), (0, 0, 0, 0)); g.paste(glass(w, h, 5, SLOT, EDGE), (0, 0))
    redo('container/' + n, g)
for n in every('recipe_book/'):
    e = n.split('/')[-1]
    if e in ('tab', 'tab_selected'): sized(n, 6, FLAT if 'sel' in e else OFF, LINE, corners=(1, 0, 0, 1))
    elif e.startswith('slot_'): sized(n, 5, ((150, 44, 52), 90) if 'uncraft' in e else ((255, 255, 255), 8), (255, 0), 1)
    elif e.startswith(('crafting_overlay', 'furnace_overlay')):
        i = glass(*spr(n).size, 4, UP if 'high' in e else INK, STRONG if 'high' in e else LINE); redo(n, i)
    elif e == 'overlay_recipe': redo(n, glass(*spr(n).size, 6, CARD, LINE)) if spr(n).size[0] >= 16 else None
    elif e in ('button', 'button_highlighted'):
        o = spr(n); g = glass(*o.size, 4, UP if 'high' in e else INK, STRONG if 'high' in e else LINE); p = o.load()
        for y in range(2, o.height - 2):
            for x in range(2, o.width - 2):
                c = p[x, y]
                if max(c[:3]) - min(c[:3]) > 25 and c[3]: g.paste(c, (x * S, y * S, x * S + S, y * S + S))
        redo(n, g)

# ---- hotbar
S = 3      # everything on the screen itself has three screen pixels for each GUI pixel
FROST, RIM = (TINT, 78), (255, 0x90)
bar = Image.new('RGBA', (182 * S, 22 * S), (0, 0, 0, 0)); bar.paste(glass(182, 18, 9, FROST, RIM), (0, 2 * S)); redo('hud/hotbar', bar)
# the chosen place: only a short line under the item
sel = Image.new('RGBA', (72, 69), (0, 0, 0, 0)); k = 8
m = Image.new('L', (72 * k, 69 * k), 0); ImageDraw.Draw(m).rounded_rectangle((25 * k, 56 * k, 47 * k - 1, 59 * k - 1), 1.5 * k, fill=255); sel.alpha_composite(tint(m.resize((72, 69), Image.LANCZOS), (255, 255, 255), 250)); redo('hud/hotbar_selection', sel)
for side, x in (('left', 2), ('right', 9)):
    o = Image.new('RGBA', (87, 72), (0, 0, 0, 0)); o.paste(glass(18, 18, 9, FROST, RIM), (x * S, 3 * S)); redo('hud/hotbar_offhand_' + side, o)

# ---- thin bars
def pill(top, bottom, a=255, line=0, w=182, h=5):
    g = glass(w, h, 2.5, ((255, 255, 255), 255), (255, 0)).getchannel('A') if not line else None
    if line: return glass(w, h, 2.5, (top, a), (255, line))
    i = Image.new('RGBA', g.size); p, q = i.load(), g.load()
    for y in range(i.height):
        c = tuple(round(top[k] + (bottom[k] - top[k]) * y / (i.height - 1)) for k in range(3))
        for x in range(i.width): p[x, y] = (*c, q[x, y] * a // 255)
    return i
def slim(img):      # the same thin line as the XP bar, in the middle of the 5 pixel high picture
    o = Image.new('RGBA', img.size, (0, 0, 0, 0)); o.paste(img.resize((img.width, 6), Image.LANCZOS), (0, (img.height - 6) // 2)); return o
back = pill(TINT, TINT, 100)
bars = {'hud/experience_bar': ((186, 255, 150), (98, 210, 88)), 'hud/jump_bar': ((170, 214, 255), (86, 150, 240))}
for n, c in bars.items(): redo(n + '_background', slim(back)); redo(n + '_progress', slim(pill(*c)))
redo('hud/jump_bar_cooldown', slim(pill((255, 150, 150), (222, 84, 84))))
tone = {'pink': (255, 150, 214), 'blue': (120, 180, 255), 'red': (255, 110, 118), 'green': (140, 230, 130), 'yellow': (255, 220, 120), 'purple': (190, 150, 255), 'white': (242, 242, 240)}
for n in every('boss_bar/'):
    e = n.split('/')[-1]
    for k, c in tone.items():
        if e.startswith(k): redo(n, back if 'background' in e else pill(tuple(min(255, v + 30) for v in c), tuple(v * 4 // 5 for v in c)))
for n in ('hud/effect_background', 'hud/effect_background_ambient'): sized(n, 6, INK, LINE if 'ambient' not in n else ((143, 219, 239), 0x90))
for n in every('villager/experience') + every('container/villager/experience'):
    e = n.split('/')[-1]; redo(n, pill(TINT, TINT, 92, 0x60, 102) if 'background' in e else pill((186, 255, 150), (98, 210, 88), 255 if 'current' in e else 150, w=102))

# ---- buttons, text fields and tool tips inside the item screens, at the smaller size
S = 2
for n, f, l in (('', INK, LINE), ('_highlighted', UP, STRONG), ('_disabled', OFF, OFFL)): put('small/widget/button' + n, glass(200, 20, 7, f, l), 200, 20, 8)
for n, l in (('', LINE), ('_highlighted', STRONG)): put('small/widget/text_field' + n, glass(200, 20, 7, INK, l), 200, 20, 8)
put('small/widget/scroller', glass(6, 32, 2, ((179, 183, 193), 200), (255, 0), 1), 6, 32, {"left": 2, "top": 4, "right": 2, "bottom": 4}); put('small/widget/scroller_background', glass(6, 32, 2, ((255, 255, 255), 18), (255, 0), 1), 6, 32, {"left": 2, "top": 4, "right": 2, "bottom": 4})
put('small/tooltip/background', glass(100, 100, 5, TIP, LINE, 6), 100, 100, 13)
put('small/tray', glass(166, 58, 6, SLOT, EDGE), 166, 58, 8)      # chests, see ChestMixin.java
clear = Image.new('RGBA', (400, 40), (0, 0, 0, 0))      # villager trades float; only the one under the mouse gets a soft light
put('small/row', clear, 200, 20, 8); put('small/row_disabled', clear, 200, 20, 8); put('small/row_highlighted', glass(200, 20, 5, ((255, 255, 255), 46), (255, 0), 1, sheen=0), 200, 20, 8)
S = 3
