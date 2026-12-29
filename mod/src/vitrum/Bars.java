package vitrum;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** The blue XP bar and the level number. The armour you wear as four pieces. Health, hunger and air are the game's own rows with pictures from the resource pack. */
public final class Bars {
    /** Two screen pixels for each item pixel at GUI scale 3. */
    public static final float SIZE = 2 / 3f;

    private Bars() {}

    public static void xp(GuiGraphicsExtractor g, Player p) {
        Minecraft mc = Minecraft.getInstance();
        g.nextStratum();
        Ui u = new Ui(mc, g, mc.getWindow().getGuiScale() / 3f);
        int w = p.getXpNeededForNextLevel() > 0 ? Math.round(p.experienceProgress * 542) : 0;
        u.blueBar((g.guiWidth() / 2 - 91) * 3, g.guiHeight() * 3 - 85, 546, w);
        u.end();
    }

    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    /** x and y are the place of the game's own armour row, in GUI pixels. The real items are drawn, so an enchanted piece has its moving shine. */
    public static void armor(GuiGraphicsExtractor g, Player p, int x, int y) {
        g.pose().pushMatrix();
        g.pose().translate(x, y - 3);
        g.pose().scale(SIZE, SIZE);
        for (int i = 0; i < 4; i++) {
            ItemStack s = p.getItemBySlot(SLOTS[i]);
            if (!s.isEmpty()) g.item(s, 18 * i, 0);
        }
        g.pose().popMatrix();
    }

    public static void level(GuiGraphicsExtractor g, Font font, int level) {
        net.minecraft.network.chat.Component s = Small.pixels(Integer.toString(level));
        int x = (g.guiWidth() - font.width(s)) / 2, y = g.guiHeight() - 38;
        g.text(font, s, x + 1, y, 0xFF000000, false);
        g.text(font, s, x - 1, y, 0xFF000000, false);
        g.text(font, s, x, y + 1, 0xFF000000, false);
        g.text(font, s, x, y - 1, 0xFF000000, false);
        g.text(font, s, x, y, 0xFFAADCFF, false);
    }
}
