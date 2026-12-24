package com.waypoints.mixin;

import com.waypoints.share.ShareCommand;
import net.minecraft.client.entity.EntityPlayerSP;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Replaces Forge's ClientCommandHandler: /waypointshared is handled here and never sent to the server. */
@Mixin(EntityPlayerSP.class)
public abstract class EntityPlayerSPMixin {

   @Inject(method = "sendChatMessage", at = @At("HEAD"), cancellable = true)
   private void waypoints$clientCommand(String message, CallbackInfo ci) {
      if (ShareCommand.tryHandle(message)) {
         ci.cancel();
      }
   }
}
