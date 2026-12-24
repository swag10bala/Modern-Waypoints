package com.waypoints.share;

import com.waypoints.gui.screen.ShareConfirmScreen;
import com.waypoints.waypoint.Waypoint;
import net.minecraft.client.Minecraft;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;

/** Client-only command run by clicking a shared waypoint in chat. Not meant to be typed. */
public class ShareCommand extends CommandBase {
   /** Kept as "waypointshared" so old clickable messages still work. */
   public static final String NAME = "waypointshared";

   @Override
   public String getCommandName() {
      return NAME;
   }

   @Override
   public String getCommandUsage(ICommandSender sender) {
      return "/" + NAME + " <id>";
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 0;
   }

   @Override
   public boolean canCommandSenderUseCommand(ICommandSender sender) {
      return true;
   }

   @Override
   public void processCommand(ICommandSender sender, String[] args) {
      Waypoint waypoint = args.length > 0 ? ShareChatListener.getPending(args[0]) : null;
      if (waypoint != null) {
         Minecraft.getMinecraft().displayGuiScreen(new ShareConfirmScreen(waypoint));
      }
   }
}
