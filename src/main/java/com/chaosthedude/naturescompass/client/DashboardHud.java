package com.chaosthedude.naturescompass.client;

import java.util.Arrays;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.resources.I18n;
import net.minecraft.world.biome.BiomeGenBase;

import com.chaosthedude.naturescompass.config.ConfigHandler;
import com.chaosthedude.naturescompass.util.BiomeUtils;
import com.gtnewhorizons.dashboard.api.HudBounds;
import com.gtnewhorizons.dashboard.api.HudElement;
import com.gtnewhorizons.dashboard.api.HudRegistry;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Lets players move, resize and hide the biome search text in Dashboard's HUD editor. The only class using Dashboard,
 * so only call it while Dashboard is loaded.
 */
@SideOnly(Side.CLIENT)
public final class DashboardHud {

    private static final int LINE_HEIGHT = 9;

    private static final HudElement BIOME_INFO = new HudElement("naturescompass:biome_info", DashboardHud::getBounds);

    private DashboardHud() {}

    public static void register() {
        BIOME_INFO.setPreview(
                (screenWidth, screenHeight) -> HudRegistry
                        .render(BIOME_INFO, () -> drawPreview(getBounds(screenWidth, screenHeight))));
        HudRegistry.register(BIOME_INFO);
    }

    /** False means the player hid the text, so skip drawing it and do not call {@link #endRender()}. */
    public static boolean beginBiomeInfo() {
        return HudRegistry.beginRender(BIOME_INFO);
    }

    public static void endRender() {
        HudRegistry.endRender();
    }

    /**
     * Like the real text: lines start 2 pixels in from its corner, 9 pixels apart, pushed down by lineOffset lines. At
     * the bottom, the text ends above the hotbar's height, so it grows upward with more lines.
     */
    private static HudBounds getBounds(int screenWidth, int screenHeight) {
        List<String> lines = getLines();
        int width = getWidth(lines);
        boolean top = ConfigHandler.overlaySide == EnumOverlaySide.TOPLEFT
                || ConfigHandler.overlaySide == EnumOverlaySide.TOPRIGHT;
        int x = isRight() ? screenWidth - 8 - width : 7;
        int y = top ? 0 : screenHeight - (lines.size() - 1) * LINE_HEIGHT - 26;
        return new HudBounds(x, y + ConfigHandler.lineOffset * LINE_HEIGHT, width, lines.size() * LINE_HEIGHT);
    }

    /** The lines drawn last, or a search sample until the text was drawn once. */
    private static List<String> getLines() {
        return RenderTickHandler.lines.isEmpty() ? getSampleLines() : RenderTickHandler.lines;
    }

    private static int getWidth(List<String> lines) {
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        int width = 1;
        for (String line : lines) {
            width = Math.max(width, font.getStringWidth(line));
        }
        return width;
    }

    private static boolean isRight() {
        return ConfigHandler.overlaySide == EnumOverlaySide.TOPRIGHT
                || ConfigHandler.overlaySide == EnumOverlaySide.BOTTOMRIGHT;
    }

    /** The same lines the box is sized for, aligned to the side of the screen like the real ones. */
    private static void drawPreview(HudBounds bounds) {
        List<String> lines = getLines();
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        boolean right = isRight();
        for (int line = 0; line < lines.size(); line++) {
            String text = lines.get(line);
            int x = right ? bounds.getRight() - font.getStringWidth(text) : bounds.x;
            font.drawStringWithShadow(
                    text,
                    x,
                    bounds.y + line * LINE_HEIGHT,
                    line % 3 == 0 ? RenderTickHandler.LABEL_COLOR : RenderTickHandler.VALUE_COLOR);
        }
    }

    private static List<String> getSampleLines() {
        return Arrays.asList(
                translate("status"),
                translate("searching"),
                "",
                translate("biome"),
                BiomeUtils.getBiomeName(BiomeGenBase.plains));
    }

    private static String translate(String key) {
        return I18n.format("string.naturescompass." + key);
    }
}
