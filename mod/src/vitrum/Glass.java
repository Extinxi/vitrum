package vitrum;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Rounded glass behind things the game draws as hard boxes. Positions are the game's own GUI pixels. */
public final class Glass {
    private Glass() {}

    /** A panel with a thin light edge. The colour decides how dark the glass is. */
    public static void panel(GuiGraphicsExtractor g, int x0, int y0, int x1, int y1, int color) { draw(g, x0, y0, x1, y1, color, true); }

    /** A light patch behind something you point at. */
    public static void spot(GuiGraphicsExtractor g, int x0, int y0, int x1, int y1) { draw(g, x0, y0, x1, y1, 0x38FFFFFF, false); }

    private static void draw(GuiGraphicsExtractor g, int x0, int y0, int x1, int y1, int color, boolean edge) {
        Minecraft mc = Minecraft.getInstance();
        Ui u = new Ui(mc, g);
        float f = mc.getWindow().getGuiScale() / u.k;       // design pixels in one GUI pixel
        int x = Math.round(x0 * f), y = Math.round(y0 * f), w = Math.round((x1 - x0) * f), h = Math.round((y1 - y0) * f);
        int r = Math.min(w, h) >= 60 ? 18 : 9;
        if (Math.min(w, h) < 18) g.fill(x, y, x + w, y + h, color);
        else {
            u.round(x, y, w, h, r, color);
            if (edge) u.border(x, y, w, h, r, 0x40FFFFFF);
        }
        u.end();
    }
}
