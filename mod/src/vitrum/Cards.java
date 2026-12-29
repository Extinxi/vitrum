package vitrum;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.*;
import net.minecraft.client.core.registries.BuiltInClientRegistries;

/** Everything the normal page knows, sorted into glass cards. */
final class Cards {
    private static final int ROW = 21, PAD = 14, GAP = 8;

    static final class Card implements Comparable<Card> {
        final DebugGroup group;
        final String title;
        final List<String[]> rows = new ArrayList<>();
        final List<DebugCustomRenderer> drawn = new ArrayList<>();
        Card(DebugGroup g) { group = g; title = g == null ? "" : g.title().getString(); }
        int height(int gui) {
            int h = 2 * PAD - 4 + (title.isEmpty() ? 0 : 24) + rows.size() * ROW;
            for (var d : drawn) h += d.height() * gui + 6;
            return h;
        }
        public int compareTo(Card o) { return 0; }
    }

    private static List<Card> cards;
    private static long builtAt;
    private static int leftWidth, rightWidth;

    static void forget() { cards = null; leftWidth = rightWidth = 0; }

    private static List<Card> collect(Minecraft mc, Access a, boolean onlyDrawn) {
        Card first = new Card(null);
        Map<DebugGroup, Card> map = new LinkedHashMap<>();
        DebugScreenDisplayer d = new DebugScreenDisplayer() {
            private Card of(DebugGroup g) { return map.computeIfAbsent(g, Card::new); }
            public void addPriorityLine(String s) { first.rows.add(new String[] {s, ""}); }
            public void addToGroup(DebugGroup g, Collection<String> l) { for (String s : l) addToGroup(g, s); }
            public void addToGroup(DebugGroup g, String s) { of(g).rows.add(new String[] {s, ""}); }
            public void addFactToGroup(DebugGroup g, String name, Consumer<DebugFact> c) {
                DebugFact f = new DebugFact();
                c.accept(f);
                of(g).rows.add(new String[] {name, f.result().getString()});
            }
            public void addToGroup(DebugGroup g, DebugCustomRenderer r) { of(g).drawn.add(r); }
        };
        DebugScreenDisplayer shown = withSodium(d, first);
        var level = a.vitrum$level();
        for (var key : List.copyOf(mc.debugEntries.getCurrentlyEnabled())) {
            DebugScreenEntry e = BuiltInClientRegistries.DEBUG_SCREEN_ENTRY.getValue(key);
            if (e == null || BROKEN.contains(key.toString())) continue;
            try {
                e.display(shown, level, a.vitrum$clientChunk(), a.vitrum$serverChunk());
            } catch (RuntimeException | LinkageError x) {      // another mod's line must never stop the game
                BROKEN.add(key.toString());
                System.err.println("[Vitrum] left out " + key + ": " + x);
            }
        }
        List<Card> l = new ArrayList<>();
        if (!first.rows.isEmpty()) l.add(first);
        l.addAll(map.values());
        l.removeIf(c -> onlyDrawn ? c.drawn.isEmpty() : c.rows.isEmpty() && c.drawn.isEmpty());
        if (onlyDrawn) for (Card c : l) c.rows.clear();
        return l;
    }

    private static final java.util.Set<String> BROKEN = new java.util.HashSet<>();
    private static Class<?> sodium;
    private static boolean looked;

    /** Sodium adds lines of its own to the FPS entry, and asks the page for a method to do it with. */
    private static DebugScreenDisplayer withSodium(DebugScreenDisplayer d, Card first) {
        if (!looked) {
            looked = true;
            try { sodium = Class.forName("net.caffeinemc.mods.sodium.client.util.DebugScreenOverlayExtension", false, Cards.class.getClassLoader()); }
            catch (ClassNotFoundException | LinkageError x) { sodium = null; }
        }
        if (sodium == null) return d;
        return (DebugScreenDisplayer) java.lang.reflect.Proxy.newProxyInstance(Cards.class.getClassLoader(), new Class<?>[] {DebugScreenDisplayer.class, sodium}, (p, m, args) -> {
            if (m.getName().startsWith("sodium$")) {
                if (args != null && args.length == 1 && args[0] instanceof String s) first.rows.add(new String[] {s, ""});
                return null;
            }
            try { return m.invoke(d, args); }
            catch (java.lang.reflect.InvocationTargetException x) { throw x.getCause(); }
        });
    }

    private static void refresh(Minecraft mc, Access a, boolean onlyDrawn) {
        long now = System.nanoTime();
        if (cards != null && now - builtAt < 100_000_000L) return;
        cards = collect(mc, a, onlyDrawn);
        builtAt = now;
    }

    private static int measure(Ui u, Card c, int gui) {
        int w = 260;
        for (String[] r : c.rows) w = Math.max(w, u.width(Ui.Type.SMALL, r[0]) + u.width(Ui.Type.SMALL, r[1]) + 18 + 2 * PAD);
        for (var d : c.drawn) w = Math.max(w, d.width(200) * gui + 2 * PAD);
        return Math.min(640, (w + 19) / 20 * 20);
    }

    private static int draw(Ui u, Card c, int x, int y, int w, int gui) {
        int h = c.height(gui);
        u.panel(x, y, w, h);
        int ly = y + PAD + 6;
        if (!c.title.isEmpty()) { u.text(Ui.Type.BOLD, c.title, x + PAD, ly, Ui.TEXT); ly += 24; }
        for (String[] r : c.rows) {
            boolean plain = r[1].isEmpty();
            String left = u.fit(Ui.Type.SMALL, r[0], w - 2 * PAD);
            u.text(Ui.Type.SMALL, left, x + PAD, ly, plain ? Ui.TEXT : Ui.DIM);
            if (!plain) u.right(Ui.Type.SMALL, u.fit(Ui.Type.SMALL, r[1], w - 2 * PAD - 10 - u.width(Ui.Type.SMALL, left)), x + w - PAD, ly, Ui.TEXT);
            ly += ROW;
        }
        ly -= 6;
        for (var d : c.drawn) {
            u.g.pose().pushMatrix();
            u.g.pose().translate(x + PAD, ly);
            u.g.pose().scale(gui, gui);
            d.extract(u.g, 0, 0, DebugColumn.Side.LEFT);
            u.g.pose().popMatrix();
            ly += d.height() * gui + 6;
        }
        return h;
    }

    /** The full page: one column on each side, and more columns inwards when a side is full. */
    static void all(Minecraft mc, Ui u, Access a, int bottom) {
        refresh(mc, a, false);
        int gui = Math.max(1, Math.round(mc.getWindow().getGuiScale() / u.k));
        int lx = 16, rx = u.w - 16, ly = 16, ry = 16;
        int lw = leftWidth, rw = rightWidth;
        for (Card c : cards) {
            int h = c.height(gui), w = measure(u, c, gui);
            var side = c.group == null ? java.util.Optional.of(DebugColumn.Side.LEFT) : c.group.preferredColumn();
            boolean left = side.map(s -> s == DebugColumn.Side.LEFT).orElse(ly <= ry);
            if (left && ly + h > bottom && ry + h <= bottom) left = false;
            else if (!left && ry + h > bottom && ly + h <= bottom) left = true;
            if (left) {
                if (ly + h > bottom && ly > 16) { lx += lw + GAP; ly = 16; }
                leftWidth = lw = Math.max(lw, w);
                ly += draw(u, c, lx, ly, lw, gui) + GAP;
            } else {
                if (ry + h > bottom && ry > 16) { rx -= rw + GAP; ry = 16; }
                rightWidth = rw = Math.max(rw, w);
                ry += draw(u, c, rx - rw, ry, rw, gui) + GAP;
            }
        }
    }

    /** Only the pictures, such as the light colours from F3 + 4, below the simple page. */
    static void pictures(Minecraft mc, Ui u, Access a, int x, int y, int w) {
        refresh(mc, a, true);
        int gui = Math.max(1, Math.round(mc.getWindow().getGuiScale() / u.k));
        for (Card c : cards) y += draw(u, c, x, y, Math.max(w, measure(u, c, gui)), gui) + GAP;
    }

    private Cards() {}
}
