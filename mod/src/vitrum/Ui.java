package vitrum;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;

/** Draws in real screen pixels, so corners, lines and letters stay sharp at every GUI scale. */
final class Ui {
    // The same colours as Spatium, the Zen theme.
    static final int PANEL = 0x9414161E, HOVER = 0x14FFFFFF, ACTIVE = 0x1FFFFFFF, LINE = 0x58FFFFFF;
    static final int TEXT = 0xFFF2F2F0, DIM = 0xFFDADDE4, OFF = 0xFFBFC2CB;

    enum Type {
        SMALL("small", 13), BODY("text", 16), BOLD("bold", 16), BIG("big", 30);
        final FontDescription font;
        final int size;
        final Map<String, Component> made = new HashMap<>();
        final Map<String, Integer> widths = new HashMap<>();
        Type(String id, int size) {
            this.font = new FontDescription.Resource(Identifier.fromNamespaceAndPath("vitrum", id));
            this.size = size;
        }
    }

    final GuiGraphicsExtractor g;
    final Font font;
    final float k;
    final int w, h;

    Ui(Minecraft mc, GuiGraphicsExtractor g) { this(mc, g, unit(mc)); }

    Ui(Minecraft mc, GuiGraphicsExtractor g, float unit) {
        this.g = g;
        this.font = mc.font;
        this.k = unit;
        this.w = (int) (mc.getWindow().getWidth() / k);
        this.h = (int) (mc.getWindow().getHeight() / k);
        g.pose().pushMatrix();
        float s = k / mc.getWindow().getGuiScale();
        g.pose().scale(s, s);
    }

    /** Screen pixels for one design pixel: 1 at 1080p, 2 at 4K. */
    static float unit(Minecraft mc) {
        return Math.max(0.5f, Math.round(mc.getWindow().getHeight() / 1080f * 4) / 4f);
    }

    void end() { g.pose().popMatrix(); }

    private static Identifier tex(String n) { return Identifier.fromNamespaceAndPath("vitrum", "textures/" + n + ".png"); }
    private static final Identifier D9 = tex("disc9"), D18 = tex("disc18"), R9 = tex("ring9"), R18 = tex("ring18");
    private static final Identifier CHEVRON = tex("chevron"), NEEDLE = tex("needle"), TICK = tex("tick");

    void round(int x, int y, int w, int h, int r, int c) {
        corners(r == 9 ? D9 : D18, x, y, w, h, r, c);
        g.fill(x + r, y, x + w - r, y + h, c);
        g.fill(x, y + r, x + r, y + h - r, c);
        g.fill(x + w - r, y + r, x + w, y + h - r, c);
    }

    void border(int x, int y, int w, int h, int r, int c) {
        corners(r == 9 ? R9 : R18, x, y, w, h, r, c);
        g.fill(x + r, y, x + w - r, y + 1, c);
        g.fill(x + r, y + h - 1, x + w - r, y + h, c);
        g.fill(x, y + r, x + 1, y + h - r, c);
        g.fill(x + w - 1, y + r, x + w, y + h - r, c);
    }

    private void corners(Identifier t, int x, int y, int w, int h, int r, int c) {
        int s = 2 * r;
        part(t, x, y, 0, 0, r, s, c);
        part(t, x + w - r, y, r, 0, r, s, c);
        part(t, x, y + h - r, 0, r, r, s, c);
        part(t, x + w - r, y + h - r, r, r, r, s, c);
    }

    private void part(Identifier t, int x, int y, int u, int v, int r, int s, int c) {
        g.blit(GuiPipeline.TEXTURED, t, x, y, u, v, r, r, r, r, s, s, c);
    }

    private static final Identifier D6 = tex("disc6"), R6 = tex("ring6"), D4 = tex("disc4"), BLUE = tex("xpblue");

    /** The XP bar: a 12 pixel high glass track, filled from dark to light blue, round at both ends. */
    void blueBar(int x, int y, int w, int filled) {
        ends(D6, x, y, w, 6, 6, 0x960E121E);
        g.fill(x + 6, y, x + w - 6, y + 12, 0x960E121E);
        ends(R6, x, y, w, 6, 6, 0x55E1EBFF);
        g.fill(x + 6, y, x + w - 6, y + 1, 0x55E1EBFF);
        g.fill(x + 6, y + 11, x + w - 6, y + 12, 0x55E1EBFF);
        if (filled <= 0) return;
        int f = Math.max(8, filled);
        g.blit(GuiPipeline.TEXTURED, D4, x + 2, y + 2, 0, 0, 4, 8, 4, 8, 8, 8, 0xFF184EBE);
        g.blit(GuiPipeline.TEXTURED, D4, x + 2 + f - 4, y + 2, 4, 0, 4, 8, 4, 8, 8, 8, 0xFF96DCFF);
        if (f > 8) g.blit(GuiPipeline.TEXTURED, BLUE, x + 6, y + 2, 0, 0, f - 8, 8, 256, 8, 256, 8, 0xFFFFFFFF);
    }

    private void ends(Identifier t, int x, int y, int w, int r, int half, int c) {
        g.blit(GuiPipeline.TEXTURED, t, x, y, 0, 0, r, 2 * half, r, 2 * half, 2 * r, 2 * half, c);
        g.blit(GuiPipeline.TEXTURED, t, x + w - r, y, r, 0, r, 2 * half, r, 2 * half, 2 * r, 2 * half, c);
    }

    void panel(int x, int y, int w, int h) {
        round(x, y, w, h, 18, PANEL);
        border(x, y, w, h, 18, LINE);
    }

    private void turned(Identifier t, float cx, float cy, float size, int texture, float degrees, int c) {
        g.pose().pushMatrix();
        g.pose().translate(cx, cy);
        g.pose().rotate((float) Math.toRadians(degrees));
        g.pose().scale(size / texture, size / texture);
        g.blit(GuiPipeline.TEXTURED, t, -texture / 2, -texture / 2, 0, 0, texture, texture, texture, texture, texture, texture, c);
        g.pose().popMatrix();
    }

    void chevron(int cx, int cy, boolean down, int c) { turned(CHEVRON, cx, cy, 12, 12, down ? 90 : 0, c); }
    void needle(int cx, int cy, float degrees, int c) { turned(NEEDLE, cx, cy, 16, 16, degrees, c); }

    void tick(float cx, float cy, float radius, float degrees, int c) {
        g.pose().pushMatrix();
        g.pose().translate(cx, cy);
        g.pose().rotate((float) Math.toRadians(degrees));
        g.pose().translate(0, -radius);
        g.pose().scale(0.95f, 1.5f);
        g.blit(GuiPipeline.TEXTURED, TICK, -8, -8, 0, 0, 16, 16, 16, 16, 16, 16, c);
        g.pose().popMatrix();
    }

    private static Component make(Type t, String s) {
        if (t.made.size() > 600) { t.made.clear(); t.widths.clear(); }
        return t.made.computeIfAbsent(s, x -> Component.literal(x).withStyle(st -> st.withFont(t.font)));
    }

    int width(Type t, String s) {
        Component c = make(t, s);
        return t.widths.computeIfAbsent(s, x -> font.width(c));
    }

    /** y is the middle of the line. */
    void text(Type t, String s, int x, int y, int c) {
        g.text(font, make(t, s), x, y - t.size / 2 + (t == Type.BIG ? 17 : t == Type.SMALL ? 4 : 6), c, false);
    }

    void right(Type t, String s, int x, int y, int c) { text(t, s, x - width(t, s), y, c); }

    String fit(Type t, String s, int max) {
        if (width(t, s) <= max) return s;
        while (s.length() > 1 && font.width(make(t, s + "...")) > max) s = s.substring(0, s.length() - 1);
        return s + "...";
    }
}
