package dev.lumenmc.tradecycling;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/**
 * Small chat / action-bar helpers, mirroring the pattern LibrarianTradeFinder
 * uses so messages stay consistent and translatable.
 */
public class HudUtils {

    public static void chatMessage(Component component) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            mc.player.sendSystemMessage(component);
        }
    }

    public static void overlayMessage(Component component, boolean animated) {
        Minecraft mc = Minecraft.getInstance();
        mc.gui.hud.setOverlayMessage(component, animated);
    }

    public static Component textTranslatable(ChatFormatting color, String key, Object... args) {
        return Component.translatable(key, args).withStyle(color);
    }

    public static Component textTranslatable(String key, ChatFormatting color) {
        return Component.translatable(key).withStyle(color);
    }

}
