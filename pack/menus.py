# Every other menu: advancements, books, lists, friends, statistics, pop-ups, small buttons and icons. Runs inside make.py after items.py.
GOLD, SKY, RED, GREEN, ICE = (255, 206, 104), (120, 190, 255), (255, 104, 112), (128, 224, 132), (242, 242, 240)
K4 = 4
def at(n):      # item screens have two screen pixels for each GUI pixel, everything else three
    global S; S = 2 if n.startswith(('container/', 'recipe_book/')) else 3
def canvas(w, h): return Image.new('L', (w * S * K4, h * S * K4), 0)
def pen(w, h, f):
    """Draws in GUI pixels with soft edges."""
    m = canvas(w, h); d = ImageDraw.Draw(m); u = S * K4
    f(d, u); return m.resize((w * S, h * S), Image.LANCZOS)
def strokes(w, h, lines, t):
    def f(d, u):
        for l in lines:
            d.line([(x * u, y * u) for x, y in l], fill=255, width=round(t * u), joint='curve')
            for x, y in l: d.ellipse(((x - t / 2) * u, (y - t / 2) * u, (x + t / 2) * u, (y + t / 2) * u), fill=255)
    return pen(w, h, f)
def bbox(n): return spr(n).getchannel('A').getbbox()
def boxed(n, w, h, r, f, l, border, inset=0): put(n, glass(w, h, r, f, l, inset), w, h, border)
def within(n, r, f, l, corners=(1, 1, 1, 1)):
    """Glass exactly where the old picture was."""
    w, h = spr(n).size; a, b, c, d = bbox(n); o = Image.new('RGBA', (w * S, h * S), (0, 0, 0, 0)); o.paste(glass(c - a, d - b, r, f, l, corners=corners), (a * S, b * S)); redo(n, o)
def outline(n, fill, a, line, la):
    m = smooth(spr(n).getchannel('A').point(lambda v: 255 if v > 60 else 0)); from PIL import ImageFilter
    inner = m.filter(ImageFilter.MinFilter(3)); o = tint(m, fill, a); o.alpha_composite(tint(ImageChops.subtract(m, inner), line, la)); redo(n, o)

# ---- advancements
w = raw(TEX + 'advancements/window.png'); a, b, c, d = w.getchannel('A').getbbox(); g = glass(c - a, d - b, 11, FLAT, (255, 0x78)); hole = Image.new('RGBA', (234 * S, 113 * S), (0, 0, 0, 0))
g.paste(hole, (9 * S, 18 * S)); g.alpha_composite(glass(234, 113, 1, ((0, 0, 0), 0), EDGE, sheen=0), (9 * S, 18 * S)); o = Image.new('RGBA', (w.width * S, w.height * S), (0, 0, 0, 0)); o.paste(g, (a * S, b * S)); save(TEX + 'advancements/window.png', o)
for n in ('adventure', 'end', 'husbandry', 'nether', 'stone'): save(TEX + 'advancements/backgrounds/%s.png' % n, Image.new('RGBA', (16, 16), (12, 14, 20, 120)))
SIDES = {'above': (1, 1, 0, 0), 'below': (0, 0, 1, 1), 'left': (1, 0, 0, 1), 'right': (0, 1, 1, 0)}
for n in every('advancements/tab_'):
    e = n.split('/')[-1]; sel = 'selected' in e; side = e.split('_')[1]; tw, th = spr(n).size; g = glass(tw, th, 6, ((255, 255, 255), 52) if sel else FLAT, STRONG if sel else LINE, corners=SIDES[side])
    cut = {'above': (0, th - 4, tw, th), 'below': (0, 0, tw, 4), 'left': (tw - 4, 0, tw, th), 'right': (0, 0, 4, th)}[side]; g.paste((0, 0, 0, 0), tuple(v * S for v in cut)); redo(n, g)      # stops at the window, so nothing shows twice
for n in every('advancements/'):
    e = n.split('/')[-1]
    if 'frame' in e: outline(n, *(((122, 96, 48), 255, (255, 222, 140), 255) if '_obtained' in e else ((40, 43, 54), 255, (255, 255, 255), 120)))      # solid, so the lines between them stay behind
    elif e == 'title_box': boxed(n, 200, 26, 7, ((16, 18, 24), 215), LINE, 10)
    elif e.startswith('box_'): boxed(n, 200, 26, 7, ((150, 108, 30), 215) if e == 'box_obtained' else ((30, 74, 140), 215), STRONG, 10)
# ---- books stay light, because the game writes in them with black
p = raw(TEX + 'book.png'); a, b, c, d = p.getchannel('A').getbbox(); o = Image.new('RGBA', (p.width * S, p.height * S), (0, 0, 0, 0)); o.paste(glass(c - a, d - b, 9, ((236, 240, 248), 226), (255, 0xFF)), (a * S, b * S)); save(TEX + 'book.png', o)
for n in ('page_forward', 'page_backward'):
    for q, col in (('', (70, 80, 108)), ('_highlighted', (46, 116, 222))):
        x = 'widget/' + n + q; redo(x, tint(smooth(spr(x).getchannel('A').point(lambda v: 255 if v > 60 else 0)), col))
# ---- game mode picker, lines above and below lists
p = raw(TEX + 'container/gamemode_switcher.png'); a, b, c, d = p.getchannel('A').getbbox(); o = Image.new('RGBA', (p.width * S, p.height * S), (0, 0, 0, 0)); o.paste(glass(c - a, d - b, 9, CARD, LINE), (a * S, b * S)); save(TEX + 'container/gamemode_switcher.png', o)
rule = Image.new('RGBA', (96, 6), (0, 0, 0, 0)); rule.paste((255, 255, 255, 60), (0, 2, 96, 4))
for n in ('footer_separator', 'header_separator', 'inworld_footer_separator', 'inworld_header_separator'): save(TEX + n + '.png', rule)
redo('friends/list_separator_top', rule)
# ---- glass boxes and long buttons
for n in ('friends/background', 'friends/background_dark', 'social_interactions/background'): boxed(n, 236, 34, 8, ((16, 18, 24), 130), LINE, 9)
redo('friends/background_light', Image.new('RGBA', (48, 48), (255, 255, 255, 26)))
for q, f, l in (('', INK, LINE), ('_highlighted', UP, STRONG), ('_selected', ((255, 255, 255), 44), LINE), ('_focused', ((255, 255, 255), 44), STRONG)): boxed('friends/tab' + q, 200, 20, 7, f, l, 8)
for q, f, l in (('', ((116, 82, 226), 130), LINE), ('_highlighted', ((140, 108, 255), 170), STRONG), ('_disabled', OFF, OFFL)): boxed('widget/realms_button' + q, 200, 20, 7, f, l, 8)
boxed('friends/toast_background', 160, 32, 7, CARD, LINE, 8); boxed('widget/slot_frame', 80, 80, 8, ((255, 255, 255), 10), LINE, 9)
g = glass(160, 64, 7, CARD, LINE); g.alpha_composite(tint(strokes(160, 64, [[(9.5, 8.5), (9.5, 13.5)], [(9.5, 17), (9.5, 17.05)]], 2), GOLD)); put('toast/system', g, 160, 64, {"left": 17, "top": 30, "right": 8, "bottom": 8})
o = Image.new('RGBA', (36, 15), (0, 0, 0, 0)); o.paste(glass(12, 4, 2, ((14, 18, 30), 150), (255, 0x55), sheen=0), (0, 2)); put('hud/locator_bar_background', o, 12, 5, {"left": 5, "right": 5, "top": 2, "bottom": 2})
dot, edge = Image.new('L', (450, 450), 0), Image.new('L', (450, 450), 0)      # the crosshair: a plain white dot, 7 pixels wide at GUI scale 3
ImageDraw.Draw(dot).ellipse((190, 190, 259, 259), fill=255); ImageDraw.Draw(edge).ellipse((182, 182, 267, 267), fill=45)      # with a faint dark edge, so it can be seen on snow
c = tint(edge.resize((45, 45), Image.BOX), (0, 0, 0), 255); c.alpha_composite(tint(dot.resize((45, 45), Image.BOX), (255, 255, 255), 255)); put('hud/crosshair', c, 15, 15)
# ---- bundles
S = 2
put('container/bundle/slot_background', glass(24, 24, 5, SLOT, EDGE, 1), 24, 24, 7); put('container/bundle/slot_highlight_back', glass(24, 24, 5, ((255, 255, 255), 38), (255, 0), 1, sheen=0), 24, 24, 7)
put('container/bundle/slot_highlight_front', Image.new('RGBA', (48, 48), (0, 0, 0, 0)), 24, 24, 7); put('container/bundle/bundle_progressbar_border', glass(12, 12, 3, INK, LINE, sheen=0), 12, 12, 4)
for n, c in (('fill', SKY), ('full', RED)): put('container/bundle/bundle_progressbar_' + n, glass(6, 6, 2, (c, 255), (255, 0)), 6, 6, 2)
S = 3
# ---- small square buttons, each with a drawn symbol
def LOCK(op):
    def f(d, u):
        x = 2.6 * u if op else 0; r = lambda *q: d.rectangle(tuple(v * u for v in q), fill=255)
        d.arc((7 * u + x, 4 * u, 13 * u + x, 10 * u), 180, 360, fill=255, width=round(1.5 * u)); d.rectangle((7 * u + x, 7 * u, 8.5 * u + x, 10 * u), fill=255)
        if not op: r(11.5, 7, 13, 10)
        d.rounded_rectangle((5.5 * u, 9 * u, 14.5 * u, 15.5 * u), 1.6 * u, fill=255); d.ellipse((9.1 * u, 11.2 * u, 10.9 * u, 13 * u), fill=0)
    return f
WARN = lambda d, u: (d.polygon([(10 * u, 4 * u), (16.2 * u, 15.3 * u), (3.8 * u, 15.3 * u)], fill=255), d.rounded_rectangle((9.3 * u, 7.8 * u, 10.7 * u, 11.7 * u), .6 * u, fill=0), d.ellipse((9.2 * u, 12.6 * u, 10.8 * u, 14.2 * u), fill=0))
TALK = lambda d, u: (d.rounded_rectangle((4 * u, 5 * u, 16 * u, 13 * u), 2.4 * u, fill=255), d.polygon([(6.5 * u, 12 * u), (10.5 * u, 12 * u), (6.5 * u, 16 * u)], fill=255), d.rounded_rectangle((6.5 * u, 7.3 * u, 13.5 * u, 8.4 * u), .5 * u, fill=0), d.rounded_rectangle((6.5 * u, 9.6 * u, 11.5 * u, 10.7 * u), .5 * u, fill=0))
for n, f, c in (('widget/locked_button', LOCK(False), ICE), ('widget/unlocked_button', LOCK(True), ICE), ('dialog/warning_button', WARN, GOLD), ('social_interactions/report_button', WARN, GOLD), ('social_interactions/mute_button', TALK, ICE), ('social_interactions/unmute_button', TALK, ICE)):
    for q in ('', '_highlighted', '_disabled'):
        if SPR + n + q + '.png' not in jar.namelist(): continue
        g = glass(20, 20, 6, *((UP, STRONG) if q == '_highlighted' else (OFF, OFFL) if q else (INK, LINE))); g.alpha_composite(tint(pen(20, 20, f), c, 90 if q == '_disabled' else 255))
        if 'unmute' in n: g.alpha_composite(tint(strokes(20, 20, [[(4.5, 15.5), (15.5, 4.5)]], 1.6), RED))
        redo(n + q, g)
for q in ('', '_highlighted'):
    g = glass(14, 14, 4, UP if q else INK, STRONG if q else LINE); g.alpha_composite(tint(strokes(14, 14, [[(4.6, 4.6), (9.4, 9.4)], [(9.4, 4.6), (4.6, 9.4)]], 1.4), ICE)); redo('widget/cross_button' + q, g)
# ---- ticks, crosses and arrows
for n in ('friends/accept', 'pending_invite/accept', 'container/beacon/confirm', 'friends/reject', 'pending_invite/reject', 'container/beacon/cancel'):
    for q in ('', '_highlighted'):
        if SPR + n + q + '.png' not in jar.namelist(): continue
        at(n); yes = n.endswith(('accept', 'confirm')); c = GREEN if yes else RED; c = tuple((v + 255) // 2 for v in c) if q else c
        redo(n + q, tint(strokes(18, 18, [[(4, 9.5), (7.5, 13), (14, 5.5)]] if yes else [[(5, 5), (13, 13)], [(13, 5), (5, 13)]], 2.2), c))
def arrow(n, way):
    at(n)
    w, h = spr(n).size; a, b, c, d = bbox(n); col = SKY if 'highlighted' in n else ICE; t = 1.7; x0, y0, x1, y1 = a + 1.5, b + 1.5, c - 1.5, d - 1.5
    if way in 'rl': my = (y0 + y1) / 2; pts = [(x0, y0), (x1, my), (x0, y1)] if way == 'r' else [(x1, y0), (x0, my), (x1, y1)]
    else: mx = (x0 + x1) / 2; pts = [(x0, y0), (mx, y1), (x1, y0)] if way == 'd' else [(x0, y1), (mx, y0), (x1, y1)]
    m = strokes(w, h, [pts], t + 2); o = tint(m, (10, 12, 20), 110); o.alpha_composite(tint(strokes(w, h, [pts], t), col)); redo(n, o)
WAYS = {'join': 'r', 'select': 'r', 'page_forward': 'r', 'scroll_right': 'r', 'unselect': 'l', 'page_backward': 'l', 'scroll_left': 'l', 'move_down': 'd', 'sort_down': 'd', 'move_up': 'u', 'sort_up': 'u'}
for n in every('transferable_list/') + every('server_list/') + every('world_list/') + every('recipe_book/page') + every('statistics/sort') + every('spectator/scroll'):
    e = n.split('/')[-1].replace('_highlighted', '')
    if e in WAYS: arrow(n, WAYS[e])
S = 2
# ---- recipe book switch: glass, with the old tick or cross and block on it
for n in every('recipe_book/filter') + every('recipe_book/furnace_filter'):
    o = spr(n); w, h = o.size; p = o.load(); inner = [p[x, y] for x in range(2, w - 2) for y in range(2, h - 2)]; base_c = max(set(inner), key=inner.count); gone = set(); q = deque((x, y) for x in range(w) for y in range(h) if x < 2 or y < 2 or x >= w - 2 or y >= h - 2)
    gone.update(q)
    while q:
        x, y = q.popleft()
        for u, v in ((x + 1, y), (x - 1, y), (x, y + 1), (x, y - 1)):
            if 0 <= u < w and 0 <= v < h and (u, v) not in gone and p[u, v] == base_c: gone.add((u, v)); q.append((u, v))
    i = o.copy(); r = i.load()
    for x, y in gone: r[x, y] = (0, 0, 0, 0)
    on, hi = 'enabled' in n, 'highlighted' in n; g = glass(w, h, 5, ((70, 170, 110), 110) if on else INK if not hi else UP, STRONG if hi else LINE); g.alpha_composite(i.resize(g.size, Image.NEAREST)); redo(n, g)
# ---- parts drawn on top of the glass item screens: no grey behind them any more
def clean(n, keep=lambda c: True):
    o = spr(n); p = o.load()
    for x in range(o.width):
        for y in range(o.height):
            c = p[x, y]
            if c[:3] in (PANEL, GREY) or not keep(c): p[x, y] = (0, 0, 0, 0)
    redo(n, o)
reddish = lambda c: c[0] > 1.4 * max(c[1], c[2]) and c[3] > 0
for n in every('container/'):
    e = n.split('/')[-1]
    if e in ('lit_progress', 'bubbles'): clean(n)
    elif e in ('error', 'out_of_stock') and 'loom' not in n: clean(n, reddish)
    elif e == 'trade_arrow': redo(n, tint(smooth(spr(n).getchannel('A').point(lambda v: 255 if v > 60 else 0)), ICE, 200))
    elif e == 'disabled_slot': redo(n, glass(18, 18, 5, ((0, 0, 0), 120), OFFL, IN))
S = 3
redo('statistics/header', glass(18, 18, 5, SLOT, EDGE, IN))
