package com.chaosthedude.naturescompass.client;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import com.chaosthedude.naturescompass.NaturesCompass;
import com.chaosthedude.naturescompass.config.ConfigHandler;
import com.chaosthedude.naturescompass.items.ItemNaturesCompass;
import com.chaosthedude.naturescompass.util.BiomeUtils;
import com.chaosthedude.naturescompass.util.EnumCompassState;
import com.chaosthedude.naturescompass.util.RenderUtils;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.common.gameevent.TickEvent.RenderTickEvent;

public class RenderTickHandler {

    private static final Minecraft mc = Minecraft.getMinecraft();
    public static final int LABEL_COLOR = 0xFFFFFF;
    public static final int VALUE_COLOR = 0xAAAAAA;
    public static int maxLineNum = 0;
    public static List<String> lines = Collections.emptyList();

    @SubscribeEvent
    public void onRenderTick(RenderTickEvent event) {
        if (event.phase == Phase.END && mc.thePlayer != null
                && !mc.gameSettings.hideGUI
                && !mc.gameSettings.showDebugInfo
                && (mc.currentScreen == null
                        || (ConfigHandler.displayWithChatOpen && mc.currentScreen instanceof GuiChat))) {

            final EntityPlayer player = mc.thePlayer;
            final ItemStack stack = player.getHeldItem();
            if (stack != null && stack.getItem() == NaturesCompass.naturesCompass) {
                final ItemNaturesCompass compass = (ItemNaturesCompass) stack.getItem();
                if (compass.getState(stack) == EnumCompassState.INACTIVE) {
                    return;
                }
                lines = getCompassLines(player, stack, compass);
                maxLineNum = lines.size() - 1;
                if (NaturesCompass.dashboardLoaded && !DashboardHud.beginBiomeInfo()) {
                    return;
                }
                try {
                    drawLines();
                } finally {
                    if (NaturesCompass.dashboardLoaded) {
                        DashboardHud.endRender();
                    }
                }
            }
        }
    }

    /** Searching, not found with the search radius, or found with where it is and how far. */
    private static List<String> getCompassLines(EntityPlayer player, ItemStack stack, ItemNaturesCompass compass) {
        EnumCompassState state = compass.getState(stack);
        String status = state == EnumCompassState.FOUND ? "found"
                : state == EnumCompassState.NOT_FOUND ? "notFound" : "searching";
        List<String> lines = new ArrayList<>(
                Arrays.asList(
                        I18n.format("string.naturescompass.status"),
                        I18n.format("string.naturescompass." + status),
                        "",
                        I18n.format("string.naturescompass.biome"),
                        BiomeUtils.getBiomeName(compass.getBiomeID(stack))));
        if (state == EnumCompassState.FOUND) {
            int x = compass.getFoundBiomeX(stack);
            int z = compass.getFoundBiomeZ(stack);
            lines.addAll(
                    Arrays.asList(
                            "",
                            I18n.format("string.naturescompass.coordinates"),
                            x + ", " + z,
                            "",
                            I18n.format("string.naturescompass.distance"),
                            String.valueOf(BiomeUtils.getDistanceToBiome(player, x, z))));
        } else if (state == EnumCompassState.NOT_FOUND) {
            lines.addAll(
                    Arrays.asList(
                            "",
                            I18n.format("string.naturescompass.radius"),
                            String.valueOf(compass.getSearchRadius(stack))));
        }
        return lines;
    }

    private static void drawLines() {
        for (int line = 0; line < lines.size(); line++) {
            String text = lines.get(line);
            if (!text.isEmpty()) {
                RenderUtils.drawLineOffsetStringOnHUD(text, 5, 0, line % 3 == 0 ? LABEL_COLOR : VALUE_COLOR, line);
            }
        }
    }
}
