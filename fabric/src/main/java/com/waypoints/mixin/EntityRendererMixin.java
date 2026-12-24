package com.waypoints.mixin;

import com.waypoints.WaypointsMod;
import net.minecraft.client.renderer.EntityRenderer;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Replaces Forge's RenderWorldLastEvent: Forge fires it in renderWorldPass right before
 * the "if (this.renderHand)" check, after the world, entities and particles are drawn.
 */
@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {

   @Inject(
      method = "renderWorldPass",
      at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/EntityRenderer;renderHand:Z", opcode = Opcodes.GETFIELD)
   )
   private void waypoints$renderWorldLast(int pass, float partialTicks, long finishTimeNano, CallbackInfo ci) {
      WaypointsMod.onRenderWorld(partialTicks);
   }
}
