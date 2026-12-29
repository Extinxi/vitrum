# Hearts, hunger and air as small, sharp pixel symbols, like in PvP packs. Runs inside make.py.
# Empty ones are not drawn. The armour row is drawn by the mod with the real armour you wear, so its ten symbols are empty here.
HEART = [' xx xx ', 'xxxxxxx', 'x.xxx.x', ' xxxxx ', '  xxx  ', '   x   ']
APPLE = ['   g   ', ' xx xx ', 'xxxxxxx', 'xxxxxxx', 'xxxxxxx', ' xxxxx ', '  x x  ']
BUBBLE = ['  xxx  ', ' x   x ', 'x h   x', 'x     x', 'x     x', ' x   x ', '  xxx  ']
RED_HEART = (255, 52, 66)
KIND = {'poisoned_': (150, 196, 58), 'withered_': (84, 84, 96), 'absorbing_': (255, 200, 70), 'frozen_': (160, 222, 248), 'vehicle_': (240, 134, 70)}
blend = lambda a, b, t: tuple(round(a[i] + (b[i] - a[i]) * t) for i in range(3))
def pixels(rows, c, half=None, light=0.0, edge=235):
    """9 x 9 pixels: a dark edge, a lighter upper left side, a darker lower right side and one bright pixel."""
    c = blend(c, (255, 255, 255), light); o = Image.new('RGBA', (9, 9), (0, 0, 0, 0)); p = o.load(); top = 1 + (7 - len(rows)) // 2; n = len(rows)
    cells = {(x + 1, y + top): ch for y, r in enumerate(rows) for x, ch in enumerate(r) if ch != ' '}
    for x, y in cells:
        for a, b in ((x + 1, y), (x - 1, y), (x, y + 1), (x, y - 1)):
            if (a, b) not in cells and 0 <= a < 9 and 0 <= b < 9: p[a, b] = (*blend((8, 8, 14), c, .12), edge)
    for (x, y), ch in cells.items():
        if (half == 'l' and x > 4) or (half == 'r' and x < 4): p[x, y] = (10, 10, 18, 105); continue
        if ch in '.gh': p[x, y] = {'.': (12, 12, 20, 235), 'g': (120, 200, 90, 255), 'h': (255, 255, 255, 235)}[ch]; continue
        t = (x - 1) / 6 * .4 + (y - top) / max(1, n - 1) * .6
        p[x, y] = (*(blend(c, (255, 255, 255), .3 * (1 - 2 * t)) if t < .5 else blend(c, (10, 8, 30), .42 * (2 * t - 1))), 255)
    if half != 'r' and rows is not BUBBLE: p[2, top + 1] = (*blend(c, (255, 255, 255), .85), 255)
    return o.resize((27, 27), Image.NEAREST)
none = Image.new('RGBA', (27, 27), (0, 0, 0, 0)); count = 0
for path in jar.namelist():
    if not path.endswith('.png') or not path.startswith(SPR + 'hud/'): continue
    n = path[len(SPR):-4]; e = n.split('/')[-1]; half = 'half' in e
    if n.startswith('hud/heart/'): img = none if 'container' in e else pixels(HEART, next((c for k, c in KIND.items() if e.startswith(k)), RED_HEART), 'l' if half else None, .45 if 'blinking' in e else 0)
    elif e.startswith('armor_'): img = none
    elif e.startswith('food_'): img = none if 'empty' in e else pixels(APPLE, (168, 186, 84) if 'hunger' in e else (255, 186, 62), 'r' if half else None)
    elif e in ('air', 'air_bursting', 'air_empty'): img = none if e == 'air_empty' else pixels(BUBBLE, (120, 196, 255), light=.6 if 'burst' in e else 0)
    else: continue
    put(n, img); count += 1
print(count, 'symbols')
