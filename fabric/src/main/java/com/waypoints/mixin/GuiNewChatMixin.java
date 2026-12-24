package com.waypoints.mixin;

import com.waypoints.WaypointsMod;
import net.minecraft.client.gui.GuiNewChat;
import net.minecraft.util.IChatComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Replaces Forge's ClientChatReceivedEvent: lets the mod swap a chat line before it is shown. */
@Mixin(GuiNewChat.class)
public abstract class GuiNewChatMixin {

   @ModifyVariable(method = "printChatMessage", at = @At("HEAD"), argsOnly = true)
   private IChatComponent waypoints$onChat(IChatComponent message) {
      return WaypointsMod.onChat(message);
   }
}
