package com.waypoints.share;

import com.waypoints.WaypointsMod;
import com.waypoints.waypoint.Waypoint;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.HoverEvent;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;

/**
 * Replaces chat messages that contain a share code with a short clickable message.
 * Clicking runs {@code /waypointshared <id>} ({@link ShareCommand}), which opens the confirm screen.
 */
public class ShareChatListener {
   private static final Map<String, Waypoint> PENDING = new HashMap<>();
   private static int nextId = 1;

   /** Called for every chat line before it is shown. Returns the line to show instead (or the same one). */
   public IChatComponent onChat(IChatComponent message) {
      if (message == null) {
         return null;
      }

      WaypointsMod.WAYPOINTS.ensureContext(Minecraft.getMinecraft());
      Waypoint waypoint = ShareCodec.tryParse(message.getUnformattedText());
      if (waypoint == null) {
         return message;
      }

      String id = String.valueOf(nextId++);
      PENDING.put(id, waypoint);

      ChatStyle style = new ChatStyle()
         .setChatHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ChatComponentText(I18n.format("chat.waypoints.sharedHover"))))
         .setChatClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/" + ShareCommand.NAME + " " + id));
      ChatComponentText replacement = new ChatComponentText(
         EnumChatFormatting.GOLD + I18n.format("chat.waypoints.sharedReceived", waypoint.owner, waypoint.name));
      replacement.setChatStyle(style);
      return replacement;
   }

   /** The waypoint behind a chat message id, or null. */
   static Waypoint getPending(String id) {
      return PENDING.get(id);
   }
}
