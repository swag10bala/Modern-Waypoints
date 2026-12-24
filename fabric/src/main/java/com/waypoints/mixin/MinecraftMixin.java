package com.waypoints.mixin;

import com.waypoints.WaypointsMod;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Replaces Forge's mod init (FMLInitializationEvent) and ClientTickEvent (phase END). */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {

   @Inject(method = "startGame", at = @At("RETURN"))
   private void waypoints$init(CallbackInfo ci) {
      WaypointsMod.init();
   }

   @Inject(method = "runTick", at = @At("RETURN"))
   private void waypoints$tick(CallbackInfo ci) {
      WaypointsMod.onClientTick();
   }
}
