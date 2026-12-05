package com.chaosthedude.naturescompass.client;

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
    public static int maxLineNum = 0;
    public static int maxLineWidth = 0;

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
                RenderUtils.resetWidestLine();
                if (compass.getState(stack) == EnumCompassState.SEARCHING) {
                    RenderUtils
                            .drawLineOffsetStringOnHUD(I18n.format("string.naturescompass.status"), 5, 0, 0xFFFFFF, 0);
                    RenderUtils.drawLineOffsetStringOnHUD(
                            I18n.format("string.naturescompass.searching"),
                            5,
                            0,
                            0xAAAAAA,
                            1);

                    RenderUtils
                            .drawLineOffsetStringOnHUD(I18n.format("string.naturescompass.biome"), 5, 0, 0xFFFFFF, 3);
                    RenderUtils.drawLineOffsetStringOnHUD(
                            BiomeUtils.getBiomeName(compass.getBiomeID(stack)),
                            5,
                            0,
                            0xAAAAAA,
                            4);
                    maxLineNum = 4;
                } else if (compass.getState(stack) == EnumCompassState.FOUND) {
                    RenderUtils
                            .drawLineOffsetStringOnHUD(I18n.format("string.naturescompass.status"), 5, 0, 0xFFFFFF, 0);
                    RenderUtils
                            .drawLineOffsetStringOnHUD(I18n.format("string.naturescompass.found"), 5, 0, 0xAAAAAA, 1);

                    RenderUtils
                            .drawLineOffsetStringOnHUD(I18n.format("string.naturescompass.biome"), 5, 0, 0xFFFFFF, 3);
                    RenderUtils.drawLineOffsetStringOnHUD(
                            BiomeUtils.getBiomeName(compass.getBiomeID(stack)),
                            5,
                            0,
                            0xAAAAAA,
                            4);

                    RenderUtils.drawLineOffsetStringOnHUD(
                            I18n.format("string.naturescompass.coordinates"),
                            5,
                            0,
                            0xFFFFFF,
                            6);
                    RenderUtils.drawLineOffsetStringOnHUD(
                            compass.getFoundBiomeX(stack) + ", " + compass.getFoundBiomeZ(stack),
                            5,
                            0,
                            0xAAAAAA,
                            7);

                    RenderUtils.drawLineOffsetStringOnHUD(
                            I18n.format("string.naturescompass.distance"),
                            5,
                            0,
                            0xFFFFFF,
                            9);
                    RenderUtils.drawLineOffsetStringOnHUD(
                            String.valueOf(
                                    BiomeUtils.getDistanceToBiome(
                                            player,
                                            compass.getFoundBiomeX(stack),
                                            compass.getFoundBiomeZ(stack))),
                            5,
                            0,
                            0xAAAAAA,
                            10);
                    maxLineNum = 10;
                } else if (compass.getState(stack) == EnumCompassState.NOT_FOUND) {
                    RenderUtils
                            .drawLineOffsetStringOnHUD(I18n.format("string.naturescompass.status"), 5, 0, 0xFFFFFF, 0);
                    RenderUtils.drawLineOffsetStringOnHUD(
                            I18n.format("string.naturescompass.notFound"),
                            5,
                            0,
                            0xAAAAAA,
                            1);

                    RenderUtils
                            .drawLineOffsetStringOnHUD(I18n.format("string.naturescompass.biome"), 5, 0, 0xFFFFFF, 3);
                    RenderUtils.drawLineOffsetStringOnHUD(
                            BiomeUtils.getBiomeName(compass.getBiomeID(stack)),
                            5,
                            0,
                            0xAAAAAA,
                            4);

                    RenderUtils
                            .drawLineOffsetStringOnHUD(I18n.format("string.naturescompass.radius"), 5, 0, 0xFFFFFF, 6);
                    RenderUtils.drawLineOffsetStringOnHUD(
                            String.valueOf(compass.getSearchRadius(stack)),
                            5,
                            0,
                            0xAAAAAA,
                            7);
                    maxLineNum = 7;
                }
                maxLineWidth = RenderUtils.getWidestLine();
            }
        }
    }
}
