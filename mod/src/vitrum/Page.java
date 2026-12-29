package vitrum;

import com.mojang.blaze3d.platform.InputConstants;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.timeline.Timelines;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** The simple F3 page. It only shows things the normal F3 page can show. */
public final class Page {
    private static final String[] NAMES = {"World", "Looking at", "Performance", "Show everything"};
    private static final int ALL = 3, X = 16, Y = 16, W = 372, PAD = 20, HEAD = 34, ROW = 24;

    private static final boolean[] open = new boolean[NAMES.length];
    private static final int[] headerY = new int[NAMES.length];
    private static final boolean[] held = new boolean[4];
    private static int selected;
    private static boolean loaded, drawn;
    private static long builtAt;
    private static List<String[]>[] rows;
    private static ChunkPos lastChunk;

    private Page() {}

    /** Draws the page. Returns false when the game's own page should be drawn instead. */
    public static boolean draw(Minecraft mc, GuiGraphicsExtractor g, Access a) {
        drawn = false;
        Entity e = mc.getCameraEntity();
        if (!mc.debugEntries.isOverlayVisible() || mc.level == null || e == null || mc.showOnlyReducedInfo()) return false;
        if (mc.gui.hud.isHidden()) return false;
        load(mc);
        keys(mc);
        BlockPos p = e.blockPosition();
        ChunkPos chunk = ChunkPos.containing(p);
        if (!chunk.equals(lastChunk)) { lastChunk = chunk; mc.gui.hud.getDebugOverlay().clearChunkCache(); }

        g.nextStratum();
        Ui u = new Ui(mc, g);
        try {
            int bottom = Charts.any(mc) ? Charts.draw(mc, u, a) : u.h - 16;
            if (open[ALL]) {
                Cards.all(mc, u, a, bottom);
                String s = "Left arrow: simple page";
                int w = u.width(Ui.Type.SMALL, s) + 36, x = (u.w - w) / 2;
                u.round(x, 16, w, 36, 18, Ui.PANEL);
                u.border(x, 16, w, 36, 18, Ui.LINE);
                u.text(Ui.Type.SMALL, s, x + 18, 34, Ui.TEXT);
            } else simple(mc, u, e, p, a);
        } finally { u.end(); }
        return true;
    }

    private static void simple(Minecraft mc, Ui u, Entity e, BlockPos p, Access a) {
        long now = System.nanoTime();
        if (rows == null || now - builtAt > 100_000_000L) { rows = build(mc, e); builtAt = now; }
        int h = 156 + 40;
        for (int i = 0; i < NAMES.length; i++) h += HEAD + (open[i] ? rows[i].size() * ROW + 6 : 0);
        u.panel(X, Y, W, h);

        int l = X + PAD, r = X + W - PAD, col = (W - 2 * PAD) / 3;
        int[] v = {p.getX(), p.getY(), p.getZ()};
        int[] cx = {l, l + col, l + 2 * col};
        // Far out the numbers are long: then X gets more of the room.
        if (Integer.toString(v[0]).length() > 6 || Integer.toString(v[2]).length() > 6) { cx[1] += 22; cx[2] += 4; }
        for (int i = 0; i < 3; i++) {
            u.text(Ui.Type.SMALL, "XYZ".substring(i, i + 1), cx[i], Y + 24, Ui.DIM);
            u.text(Ui.Type.BIG, Integer.toString(v[i]), cx[i], Y + 52, Ui.TEXT);
        }

        String dir, axis;
        switch (e.getDirection()) {
            case NORTH -> { dir = "North"; axis = "Z goes down"; }
            case SOUTH -> { dir = "South"; axis = "Z goes up"; }
            case WEST -> { dir = "West"; axis = "X goes down"; }
            default -> { dir = "East"; axis = "X goes up"; }
        }
        int y = Y + 94;
        u.needle(l + 8, y, deg(e) + 180, Ui.TEXT);
        u.text(Ui.Type.BOLD, dir, l + 26, y, Ui.TEXT);
        u.text(Ui.Type.BODY, axis, l + 26 + u.width(Ui.Type.BOLD, dir) + 10, y, Ui.DIM);
        u.right(Ui.Type.BODY, deg(e) + "\u00b0", r, y, Ui.DIM);
        y += 28;
        u.text(Ui.Type.BODY, u.fit(Ui.Type.BODY, biome(mc, p), 220), l, y, Ui.TEXT);
        u.right(Ui.Type.BODY, mc.getFps() + " FPS", r, y, Ui.DIM);
        y += 24;
        u.g.fill(l, y, r, y + 1, Ui.LINE);
        y += 8;

        int hover = mc.gui.screen() instanceof ChatScreen ? at(mc) : -1;
        for (int i = 0; i < NAMES.length; i++) {
            headerY[i] = y;
            boolean on = hover < 0 ? i == selected : i == hover;
            if (on) u.round(X + 10, y, W - 20, HEAD - 2, 9, Ui.ACTIVE);
            u.text(on ? Ui.Type.BOLD : Ui.Type.BODY, NAMES[i], l, y + HEAD / 2 - 1, Ui.TEXT);
            u.chevron(r - 6, y + HEAD / 2 - 1, open[i], on ? Ui.TEXT : Ui.OFF);
            y += HEAD;
            if (!open[i]) continue;
            for (String[] t : rows[i]) {
                u.text(Ui.Type.SMALL, t[0], l, y + ROW / 2, Ui.DIM);
                u.right(Ui.Type.SMALL, u.fit(Ui.Type.SMALL, t[1], W - 2 * PAD - 14 - u.width(Ui.Type.SMALL, t[0])), r, y + ROW / 2, Ui.TEXT);
                y += ROW;
            }
            y += 6;
        }
        u.text(Ui.Type.SMALL, "Arrow keys choose, open and close", l, Y + h - 20, Ui.OFF);
        if (mc.gui.hud.getDebugOverlay().showLightmapTexture()) Cards.pictures(mc, u, a, X, Y + h + 8, W);
        drawn = true;
    }

    /** A click on a heading while chat is open. */
    public static boolean click(Minecraft mc) {
        if (!drawn || !(mc.gui.screen() instanceof ChatScreen)) return false;
        int i = at(mc);
        if (i < 0) return false;
        selected = i;
        set(mc, i, !open[i]);
        return true;
    }

    private static int at(Minecraft mc) {
        double f = mc.getWindow().getGuiScale() / Ui.unit(mc);
        double mx = mc.mouseHandler.getScaledXPos(mc.getWindow()) * f, my = mc.mouseHandler.getScaledYPos(mc.getWindow()) * f;
        if (mx < X || mx > X + W) return -1;
        for (int i = 0; i < NAMES.length; i++) if (my >= headerY[i] && my < headerY[i] + HEAD) return i;
        return -1;
    }

    private static void keys(Minecraft mc) {
        boolean free = mc.gui.screen() == null;
        int[] k = {InputConstants.KEY_UP, InputConstants.KEY_DOWN, InputConstants.KEY_RIGHT, InputConstants.KEY_LEFT};
        for (int i = 0; i < 4; i++) {
            boolean down = InputConstants.isKeyDown(k[i]);
            boolean pressed = down && !held[i] && free;
            held[i] = down;
            if (!pressed) continue;
            if (open[ALL]) { if (i == 3) set(mc, ALL, false); }
            else if (i == 0) selected = (selected + NAMES.length - 1) % NAMES.length;
            else if (i == 1) selected = (selected + 1) % NAMES.length;
            else set(mc, selected, i == 2);
        }
    }

    private static List<String[]>[] build(Minecraft mc, Entity e) {
        @SuppressWarnings("unchecked") List<String[]>[] r = new List[NAMES.length];
        for (int i = 0; i < r.length; i++) r[i] = new ArrayList<>();
        BlockPos p = e.blockPosition();
        if (open[0]) {
            add(r[0], "Dimension", title(mc.level.dimension().identifier().getPath()));
            mc.level.registryAccess().get(Timelines.OVERWORLD_DAY)
                .ifPresent(t -> add(r[0], "Day", "" + t.value().getPeriodCount(mc.level.clockManager())));
            add(r[0], "Light", mc.level.getBrightness(LightLayer.BLOCK, p) + " block, " + mc.level.getBrightness(LightLayer.SKY, p) + " sky");
            add(r[0], "Chunk", (p.getX() >> 4) + ", " + (p.getZ() >> 4));
            add(r[0], "Spot in chunk", (p.getX() & 15) + ", " + (p.getZ() & 15));
        }
        if (open[1]) {
            if (mc.hitResult instanceof BlockHitResult b && b.getType() == HitResult.Type.BLOCK) {
                BlockPos q = b.getBlockPos();
                BlockState s = mc.level.getBlockState(q);
                add(r[1], "Block", s.getBlock().getName().getString());
                add(r[1], "At", q.getX() + ", " + q.getY() + ", " + q.getZ());
            } else add(r[1], "Nothing in reach", "");
        }
        if (open[2]) {
            Runtime t = Runtime.getRuntime();
            add(r[2], "Memory", ((t.totalMemory() - t.freeMemory()) >> 20) + " of " + (t.maxMemory() >> 20) + " MB");
            add(r[2], "Render distance", mc.options.getEffectiveRenderDistance() + " chunks");
            add(r[2], "Window", mc.getWindow().getWidth() + " x " + mc.getWindow().getHeight());
        }
        return r;
    }

    private static String biome(Minecraft mc, BlockPos p) {
        return mc.level.getBiome(p).unwrapKey().map(k -> title(k.identifier().getPath())).orElse("Unknown");
    }

    private static String title(String id) {
        if (id.startsWith("the_")) id = id.substring(4);
        StringBuilder b = new StringBuilder();
        for (String w : id.split("_")) if (!w.isEmpty())
            b.append(b.isEmpty() ? "" : " ").append(w.substring(0, 1).toUpperCase(Locale.ROOT)).append(w.substring(1));
        return b.toString();
    }

    private static void add(List<String[]> l, String a, String b) { l.add(new String[] {a, b}); }

    private static int deg(Entity e) {
        int d = Math.round(Mth.wrapDegrees(e.getYRot()));
        return d == -180 ? 180 : d;
    }

    private static Path file(Minecraft mc) { return mc.gameDirectory.toPath().resolve("config/vitrum.txt"); }

    private static void set(Minecraft mc, int i, boolean v) {
        if (open[i] == v) return;
        open[i] = v;
        rows = null;
        Cards.forget();
        StringBuilder b = new StringBuilder();
        for (boolean o : open) b.append(o ? '1' : '0');
        try { Files.writeString(file(mc), b); } catch (Exception ignored) { }
    }

    private static void load(Minecraft mc) {
        if (loaded) return;
        loaded = true;
        try {
            String s = Files.readString(file(mc)).trim();
            for (int i = 0; i < open.length && i < s.length(); i++) open[i] = s.charAt(i) == '1';
        } catch (Exception ignored) { }
    }
}
