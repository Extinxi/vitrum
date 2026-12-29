package vitrum;

import vitrum.mixin.PieAccess;
import java.util.List;
import java.util.Locale;
import java.util.function.DoubleFunction;
import java.util.function.IntToDoubleFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.util.debugchart.LocalSampleLogger;
import net.minecraft.util.debugchart.TpsDebugDimensions;
import net.minecraft.util.profiling.ProfileResults;
import net.minecraft.util.profiling.ResultField;

/** The charts from F3 + 1, 2 and 3 as glass cards. */
final class Charts {
    private static final int W = 400, H = 172, PLOT = 84;
    private static final int GOOD = 0xFFF2F2F0, WARN = 0xFFFFCB7D, BAD = 0xFFFF8A8A;
    private static final int[] SLICE = {0xFF8FB8FF, 0xFF9BE3C4, 0xFFFFD39A, 0xFFF3A6B8, 0xFFC5B4FF, 0xFF8EDBEF, 0xFFE9E2A2, 0xFFB3B7C1, 0xFF7F9CC9, 0xFFC99FB5};

    static boolean any(Minecraft mc) {
        var o = mc.gui.hud.getDebugOverlay();
        return o.showProfilerChart() || o.showFpsCharts() || o.showNetworkCharts();
    }

    /** Draws what is on, from the bottom up, and returns the y above it. */
    static int draw(Minecraft mc, Ui u, Access a) {
        var o = mc.gui.hud.getDebugOverlay();
        int y = u.h - 16, top = y;
        if (o.showFpsCharts()) {
            y -= H;
            var f = a.vitrum$frames();
            line(u, 16, y, "Frame time", f, i -> f.get(i) / 1e6, 1000 / 30.0, 1000 / 60.0, 1000 / 30.0, "60 FPS", Charts::ms);
            var t = o.getTickTimeLogger();
            if (t.size() > 0)
                line(u, u.w - 16 - W, y, "Game tick", t, i -> (t.get(i) - t.get(i, TpsDebugDimensions.IDLE.ordinal())) / 1e6, 60, 50, 50, "20 TPS", Charts::ms);
            top = y - 8;
            y = top;
        }
        if (o.showNetworkCharts() && mc.getConnection() != null) {
            y -= H;
            if (!mc.isLocalServer()) {
                var b = o.getBandwidthLogger();
                line(u, 16, y, "Data from the server", b, i -> b.get(i) * 20 / 1024.0, 1024, 256, 1024, "256 KB/s", v -> v < 1024 ? Math.round(v) + " KB/s" : one(v / 1024) + " MB/s");
            }
            var p = o.getPingLogger();
            line(u, u.w - 16 - W, y, "Ping", p, i -> p.get(i), 300, 100, 200, "100 ms", v -> Math.round(v) + " ms");
            top = y - 8;
        }
        if (o.showProfilerChart()) top = Math.min(top, pie(mc, u, top));
        return top;
    }

    private static String one(double v) { return String.format(Locale.ROOT, "%.1f", v); }
    private static String ms(double v) { return one(v) + " ms"; }

    private static void line(Ui u, int x, int y, String title, LocalSampleLogger s, IntToDoubleFunction value,
                             double max, double warn, double bad, String mark, DoubleFunction<String> show) {
        u.panel(x, y, W, H);
        u.text(Ui.Type.BOLD, title, x + 16, y + 22, Ui.TEXT);
        int n = s.size(), base = y + H - 40, room = W - 32;
        double lo = Double.MAX_VALUE, hi = 0, sum = 0;
        int step = Math.max(1, (int) Math.ceil(s.capacity() / (double) room));
        float each = room / (float) s.capacity();
        int guide = base - (int) Math.round(PLOT * Math.min(1, warn / max));
        u.g.fill(x + 16, guide, x + W - 16, guide + 1, Ui.LINE);
        u.g.fill(x + 16, base, x + W - 16, base + 1, Ui.LINE);
        int last = -1;
        for (int i = 0; i < n; i += step) {
            double v = Math.max(0, value.applyAsDouble(i));
            lo = Math.min(lo, v); hi = Math.max(hi, v); sum += v;
            int px = x + 16 + Math.round((s.capacity() - n + i) * each), pe = x + 16 + Math.round((s.capacity() - n + i + step) * each);
            int py = base - Math.max(1, (int) Math.round(PLOT * Math.min(1, v / max)));
            int c = v >= bad ? BAD : v >= warn ? WARN : GOOD;
            u.g.fill(px, py, pe, base, c & 0xFFFFFF | 0x2C000000);
            int from = last < 0 ? py : Math.min(py, last), to = last < 0 ? py + 2 : Math.max(py, last) + 2;
            u.g.fill(px, py, pe, py + 2, c);
            if (to - from > 2) u.g.fill(px, from, px + 1, Math.min(to, base), c & 0xFFFFFF | 0x90000000);
            last = py;
        }
        u.right(Ui.Type.SMALL, mark, x + W - 16, guide - 9, Ui.OFF);
        if (n == 0) return;
        int count = (n + step - 1) / step, ty = y + H - 20;
        u.right(Ui.Type.BOLD, show.apply(sum / count), x + W - 16, y + 22, Ui.TEXT);
        u.text(Ui.Type.SMALL, "Lowest " + show.apply(lo), x + 16, ty, Ui.DIM);
        u.right(Ui.Type.SMALL, "Highest " + show.apply(hi), x + W - 16, ty, Ui.DIM);
    }

    private static String name(String s) {
        if (s.equals("unspecified")) return "Other";
        String d = ProfileResults.demanglePath(s).replace('_', ' ');
        return d.isEmpty() ? s : Character.toUpperCase(d.charAt(0)) + d.substring(1);
    }

    private static int pie(Minecraft mc, Ui u, int bottom) {
        PieAccess p = (PieAccess) mc.gui.hud.getDebugOverlay().getProfilerPieChart();
        ProfileResults r = p.vitrum$results();
        if (r == null) return bottom;
        List<ResultField> l = r.getTimes(p.vitrum$path());
        if (l.isEmpty()) return bottom;
        ResultField now = l.removeFirst();
        int rows = Math.min(l.size(), 12), h = Math.max(196, 66 + rows * 22), w = 520, x = u.w - 16 - w, y = bottom - h;
        u.panel(x, y, w, h);
        String path = ProfileResults.demanglePath(now.name).replace('_', ' ');
        u.text(Ui.Type.BOLD, u.fit(Ui.Type.BOLD, path.equals("root") ? "What takes time" : path, w - 180), x + 16, y + 22, Ui.TEXT);
        u.right(Ui.Type.SMALL, "0: back   1 to 9: open", x + w - 16, y + 22, Ui.OFF);
        int cx = x + 92, cy = y + 40 + (h - 40) / 2, ticks = 72;
        for (int i = 0; i < ticks; i++) {
            double at = (i + 0.5) * 100 / ticks, sum = 0;
            int c = Ui.LINE;
            for (int j = 0; j < l.size(); j++) { sum += l.get(j).percentage; if (at <= sum) { c = SLICE[j % SLICE.length]; break; } }
            u.tick(cx, cy, 58, i * 360f / ticks, c);
        }
        String share = one(now.globalPercentage) + "%";
        u.text(Ui.Type.BOLD, share, cx - u.width(Ui.Type.BOLD, share) / 2, cy - 7, Ui.TEXT);
        u.text(Ui.Type.SMALL, "of all", cx - u.width(Ui.Type.SMALL, "of all") / 2, cy + 11, Ui.DIM);
        int ry = y + 54, open = 0;
        for (int j = 0; j < rows; j++) {
            ResultField f = l.get(j);
            boolean other = f.name.equals("unspecified");
            u.round(x + 176, ry - 9, 5 + 13, 18, 9, SLICE[j % SLICE.length] & 0xFFFFFF | 0x40000000);
            String key = other ? "" : Integer.toString(++open);
            if (open <= 9) u.text(Ui.Type.SMALL, key, x + 185 - u.width(Ui.Type.SMALL, key) / 2, ry, SLICE[j % SLICE.length]);
            u.text(Ui.Type.SMALL, u.fit(Ui.Type.SMALL, name(f.name), 230), x + 204, ry, Ui.TEXT);
            u.right(Ui.Type.SMALL, one(f.percentage) + "%", x + w - 16, ry, Ui.DIM);
            ry += 22;
        }
        return y - 8;
    }

    private Charts() {}
}
