package vitrum;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.client.gui.screens.inventory.*;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.achievement.StatsScreen;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

/** Item screens are drawn one GUI size smaller than the rest: at GUI scale 3 an item is 32 pixels, the size of the armour above the hearts. */
public final class Small {
    /** How much smaller the screen being drawn is; 1 when no item screen is being drawn. */
    public static float now = 1;
    /** True while an item screen is being drawn, at any size. */
    public static boolean menu;
    /** True while signs and names in the world are prepared or drawn: they keep Minecraft's own letters. */
    public static boolean world;
    /** True while a full screen that stops the game is being drawn. Its text has no shadow. */
    public static boolean smooth;
    private static final FontDescription[] UI = new FontDescription[13], BOLD = new FontDescription[13];
    static { for (int i = 1; i < 13; i++) { UI[i] = font("ui" + i); BOLD[i] = font("bold_ui" + i); } }
    /** Minecraft's own letters, for the numbers on items and the XP level. */
    private static final FontDescription PIXEL = font("pixel");

    private static FontDescription font(String name) { return new FontDescription.Resource(Identifier.fromNamespaceAndPath("vitrum", name)); }

    public static Component pixels(String s) { return Component.literal(s).withStyle(st -> st.withFont(PIXEL)); }

    public static boolean stops(Screen s) {
        return s instanceof DeathScreen || s instanceof ConfirmScreen || s instanceof DisconnectedScreen || s instanceof StatsScreen || s instanceof AdvancementsScreen;
    }

    /** The smooth letters, made for the size they are drawn at so they stay sharp. */
    public static FontDescription letters(float scale) { return UI[Math.clamp(Math.round(scale * Minecraft.getInstance().getWindow().getGuiScale()), 1, 12)]; }

    /** Text with the smooth letters. Bold text gets real bold letters, where the game draws the same letter twice. */
    public static Style smooth(Style st, float scale) {
        if (!st.getFont().equals(FontDescription.DEFAULT)) return st;
        FontDescription f = letters(scale);
        if (!st.isBold()) return st.withFont(f);
        for (int i = 1; i < 13; i++) if (UI[i] == f) return st.withFont(BOLD[i]).withBold(false);
        return st;
    }

    /** The chat is one GUI size smaller, like the menus. */
    public static float chatSize() { int gui = Minecraft.getInstance().getWindow().getGuiScale(); return gui >= 3 ? (gui - 1f) / gui : 1; }

    public static FormattedCharSequence smooth(FormattedCharSequence s, float scale) {
        return sink -> s.accept((i, st, c) -> sink.accept(i, smooth(st, scale), c));
    }

    /** How far the shadow of a letter goes, in whole screen pixels: 2 of 3 at GUI scale 3. */
    public static float shadow() {
        int gui = Minecraft.getInstance().getWindow().getGuiScale();
        return gui < 2 ? 1 : (gui + 1) / 2 / (float) gui;
    }

    public static Identifier main(AbstractButton b, Identifier id) {
        return smooth && b.active && SPRITES.containsKey("main") && Minecraft.getInstance().gui.screen() instanceof DeathScreen d && b.getY() == d.height / 4 + 72
            ? SPRITES.get(id.getPath().endsWith("highlighted") ? "main_highlighted" : "main") : id;
    }

    /** True while the chat screen is being drawn. */
    public static boolean chat;
    /** Upper edge of the list of suggestions in the chat, in this picture and the one before. */
    public static int listTop = 9999, lastTop = 9999;
    /** How big an item is in its place: 28 of 32 pixels at GUI scale 3. */
    private static final float ITEM = .875f;
    private static float item = 1;
    private static final Map<String, Identifier> SPRITES = new HashMap<>();
    private static final String[] NAMES = {"widget/button", "widget/button_highlighted", "widget/button_disabled", "widget/text_field", "widget/text_field_highlighted", "widget/scroller", "widget/scroller_background", "tooltip/background", "row", "row_highlighted", "row_disabled", "tray", "main", "main_highlighted"};

    private Small() {}

    public static float of(Screen s) {
        int gui = Minecraft.getInstance().getWindow().getGuiScale();
        return s instanceof AbstractContainerScreen<?> && gui >= 3 ? (gui - 1f) / gui : 1;
    }

    public static float open() { return of(Minecraft.getInstance().gui.screen()); }

    public static int size(int gui, float f) { return f == 1 ? gui : (int) Math.ceil(gui / f - .01f); }

    /** Pictures drawn for the smaller size, when the Vitrum resource pack is on. */
    public static void find() {
        SPRITES.clear();
        for (String n : NAMES) {
            Identifier file = Identifier.withDefaultNamespace("textures/gui/sprites/small/" + n + ".png");
            if (Minecraft.getInstance().getResourceManager().getResource(file).isPresent()) SPRITES.put(n, Identifier.withDefaultNamespace("small/" + n));
        }
    }

    public static Identifier sprite(Identifier id) {
        if (now == 1 || SPRITES.isEmpty() || !id.getNamespace().equals("minecraft")) return id;
        String p = id.getPath();
        if (p.startsWith("widget/button") && Minecraft.getInstance().gui.screen() instanceof MerchantScreen) p = "row" + p.substring(13);
        return SPRITES.getOrDefault(p, id);
    }

    public static void in(GuiGraphicsExtractor g, int x, int y) {
        g.pose().pushMatrix();
        around(g, x, y, ITEM);
        item = ITEM;
    }

    /** An item with a number moves a little up to the left, so the number doesn't hide it. */
    public static void in(GuiGraphicsExtractor g, int x, int y, ItemStack s) {
        in(g, x, y);
        if (s.getCount() > 1) g.pose().translate(-1, -1.5f);
    }

    /** True while an item in the hotbar is being drawn. */
    public static boolean bar;

    public static void out(GuiGraphicsExtractor g) { g.pose().popMatrix(); item = 1; }

    private static void around(GuiGraphicsExtractor g, int x, int y, float f) { g.pose().translate(x + 8, y + 8); g.pose().scale(f, f); g.pose().translate(-x - 8, -y - 8); }

    /** The game's own numbers with a thin dark edge like the XP level, down to the right inside the item's place. */
    public static void count(GuiGraphicsExtractor g, Font font, String s, int x, int y) {
        Component light = pixels(s), dark = pixels(s.replaceAll("\u00a7.", ""));
        int out = bar ? 3 : 1, left = x + 16 + out - font.width(dark), top = y + 8 + out;      // the hotbar has more room around each item
        g.pose().pushMatrix();
        if (item != 1) around(g, x, y, 1 / item);
        for (int i = 0; i < 4; i++) {
            g.pose().pushMatrix();
            g.pose().translate((i - 1) % 2 * .5f, (i - 2) % 2 * .5f);
            g.text(font, dark, left, top, 0xFF000000, false);
            g.pose().popMatrix();
        }
        g.text(font, light, left, top, 0xFFFFFFFF, false);
        g.pose().popMatrix();
    }

    /** How much taller menus with an inventory are, so there is room for the text between the frames. */
    public static final int MORE = 6;
    /** True when the recipe book belongs to a taller menu. */
    public static boolean tallBook;

    /** Only the game's own menus, and only with the pack that draws them taller. */
    public static boolean tall(Object s) {
        return SPRITES.containsKey("tray") && s.getClass().getName().startsWith("net.minecraft.") && (s instanceof ContainerScreen || s instanceof HopperScreen || s instanceof ShulkerBoxScreen
            || s instanceof DispenserScreen || s instanceof CrafterScreen || s instanceof CraftingScreen || s instanceof AbstractFurnaceScreen<?> || s instanceof BrewingStandScreen
            || s instanceof EnchantmentScreen || s instanceof ItemCombinerScreen<?> || s instanceof GrindstoneScreen || s instanceof CartographyTableScreen || s instanceof LoomScreen
            || s instanceof StonecutterScreen || s instanceof MerchantScreen || s instanceof AbstractMountInventoryScreen<?>);
    }

    public static Identifier get(String name) { return SPRITES.get(name); }

    /** Dark text cannot be read on glass: grey and brown become white, dark colours become lighter. */
    public static int ink(int c) {
        if (c == 0xFF808080) return 0xFFD4D6DC;      // the time left of an effect
        int r = c >> 16 & 255, g = c >> 8 & 255, b = c & 255, light = (r * 3 + g * 6 + b) / 10, most = Math.max(r, Math.max(g, b));
        if (light < 20 || light > 125) return c;
        if (most - Math.min(r, Math.min(g, b)) > 60) return c & 0xFF000000 | Math.min(255, r + 80) << 16 | Math.min(255, g + 80) << 8 | Math.min(255, b + 80);
        return c & 0xFF000000 | (light < 60 ? 0xC4C6CC : 0xF2F2F0);
    }
}
