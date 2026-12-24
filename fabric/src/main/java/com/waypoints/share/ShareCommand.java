package com.waypoints.share;

import com.waypoints.gui.screen.ShareConfirmScreen;
import com.waypoints.waypoint.Waypoint;
import net.minecraft.client.Minecraft;

/**
 * Client-only command run by clicking a shared waypoint in chat. Not meant to be typed.
 * Forge had ClientCommandHandler; here EntityPlayerSPMixin calls {@link #tryHandle} before
 * a chat line is sent, so the command never reaches the server.
 */
public final class ShareCommand {
   /** Kept as "waypointshared" so old clickable messages still work. */
   public static final String NAME = "waypointshared";

   private ShareCommand() {
   }

   /** True when the message was this command (and was handled here). */
   public static boolean tryHandle(String message) {
      if (message == null) {
         return false;
      }

      String trimmed = message.trim();
      String prefix = "/" + NAME;
      if (!trimmed.equalsIgnoreCase(prefix) && !trimmed.toLowerCase().startsWith(prefix + " ")) {
         return false;
      }

      String[] parts = trimmed.split(" +");
      Waypoint waypoint = parts.length > 1 ? ShareChatListener.getPending(parts[1]) : null;
      if (waypoint != null) {
         Minecraft.getMinecraft().displayGuiScreen(new ShareConfirmScreen(waypoint));
      }
      return true;
   }
}
