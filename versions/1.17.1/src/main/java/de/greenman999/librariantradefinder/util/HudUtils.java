package de.greenman999.librariantradefinder.util;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;

public class HudUtils {
    // Chat messages
    public static void chatMessage(Component text){
        Minecraft mc = Minecraft.getInstance();
        if (mc == null) return;
        mc.gui.getChat().addMessage(text);
    }


    // Overlay messages
    public static void overlayMessage(Component text, boolean tinted){
        Minecraft mc = Minecraft.getInstance();
        if (mc == null) return;
        mc.gui.setOverlayMessage(text, tinted);
    }

    // Text
    public static Component textTranslatable(ChatFormatting color, String messageKey, Object... args){
        return new TranslatableComponent(messageKey, args).withStyle(style -> style.withColor(color));
    }

    public static Component textTranslatable(String messageKey, Object... args){
        return new TranslatableComponent(messageKey, args);
    }

    public static Component text(String message, ChatFormatting color){
        return new TextComponent(message).withStyle(style -> style.withColor(color));
    }

}
