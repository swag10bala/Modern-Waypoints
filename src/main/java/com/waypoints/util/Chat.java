package com.waypoints.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;

/** Sends "[Modern Waypoints] ..." messages to the local player only. */
public final class Chat {
   private Chat() {
   }

   public static void info(String langKey, Object... args) {
      Minecraft mc = Minecraft.getMinecraft();
      if (mc.thePlayer != null) {
         String prefix = EnumChatFormatting.GREEN + I18n.format("chat.waypoints.prefix") + " " + EnumChatFormatting.WHITE;
         mc.thePlayer.addChatMessage(new ChatComponentText(prefix + I18n.format(langKey, args)));
      }
   }
}
