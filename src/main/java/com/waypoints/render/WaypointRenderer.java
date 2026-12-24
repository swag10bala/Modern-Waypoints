package com.waypoints.render;

import com.waypoints.WaypointsMod;
import com.waypoints.config.ModConfig;
import com.waypoints.gui.Theme;
import com.waypoints.waypoint.Waypoint;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

/** Draws a floating "plate" (owner head + name + distance) for every visible waypoint. */
public class WaypointRenderer {
   /** Plates farther than this are drawn at this distance, so they never get clipped by the far plane. */
   private static final double MAX_PLATE_DISTANCE = 72.0;
   /** The plate floats this many blocks above the waypoint's block. */
   private static final double PLATE_HEIGHT_OFFSET = 1.4;
   /** How far in front of the camera something must be (dot product of look and direction). */
   private static final double IN_FRONT_THRESHOLD = 0.05;
   /** "Only when looking at it": roughly a 70 degree cone around the crosshair. */
   private static final double LOOKING_AT_THRESHOLD = 0.35;

   /** At this distance (blocks) or closer, the plate has its lowest opacity. */
   private static final double FULL_FADE_DISTANCE = 2.0;

   // Plate layout, in plate pixels (before scaling).
   private static final int HEAD_SIZE = 12;
   private static final int HEAD_TEXT_GAP = 4;
   private static final int FONT_HEIGHT = 8;

   private final Minecraft mc = Minecraft.getMinecraft();
   private final SkinCache skins = new SkinCache();

   @SubscribeEvent
   public void onRenderWorld(RenderWorldLastEvent event) {
      if (this.mc.thePlayer == null || this.mc.theWorld == null) {
         return;
      }

      WaypointsMod.WAYPOINTS.ensureContext(this.mc);
      Entity view = this.mc.getRenderViewEntity();
      if (view == null) {
         return;
      }

      float partialTicks = event.partialTicks;
      double viewX = view.lastTickPosX + (view.posX - view.lastTickPosX) * partialTicks;
      double viewY = view.lastTickPosY + (view.posY - view.lastTickPosY) * partialTicks;
      double viewZ = view.lastTickPosZ + (view.posZ - view.lastTickPosZ) * partialTicks;
      Vec3 look = this.getCameraLook();

      for (Waypoint waypoint : WaypointsMod.WAYPOINTS.all()) {
         if (!waypoint.isVisible() || waypoint.dimension != this.mc.thePlayer.dimension) {
            continue;
         }

         double facing = look.dotProduct(directionToPlate(waypoint, viewX, viewY, viewZ));
         double threshold = waypoint.directionalOnly ? LOOKING_AT_THRESHOLD : IN_FRONT_THRESHOLD;
         if (facing > threshold) {
            this.renderPlate(waypoint, viewX, viewY, viewZ);
         }
      }
   }

   /**
    * Direction from the player's eyes to the plate itself. Aiming at the block instead would make the
    * plate vanish while standing on the waypoint, because the block is then behind/below the view.
    */
   private Vec3 directionToPlate(Waypoint waypoint, double viewX, double viewY, double viewZ) {
      double eyeY = viewY + this.mc.thePlayer.getEyeHeight();
      return new Vec3(waypoint.x + 0.5 - viewX, waypoint.y + PLATE_HEIGHT_OFFSET - eyeY, waypoint.z + 0.5 - viewZ).normalize();
   }

   private void renderPlate(Waypoint waypoint, double viewX, double viewY, double viewZ) {
      ModConfig config = WaypointsMod.CONFIG;
      double dx = waypoint.x + 0.5 - viewX;
      double dy = waypoint.y + PLATE_HEIGHT_OFFSET - viewY;
      double dz = waypoint.z + 0.5 - viewZ;
      double distance = Math.max(0.001, Math.sqrt(dx * dx + dy * dy + dz * dz));
      double drawDistance = Math.min(distance, MAX_PLATE_DISTANCE);

      GlStateManager.pushMatrix();
      GlStateManager.translate(dx / distance * drawDistance, dy / distance * drawDistance, dz / distance * drawDistance);
      GlStateManager.rotate(-this.mc.getRenderManager().playerViewY, 0.0F, 1.0F, 0.0F);
      GlStateManager.rotate(this.mc.getRenderManager().playerViewX, 1.0F, 0.0F, 0.0F);
      float scale = config.labelScale * scaleForDistance(distance);
      GlStateManager.scale(-scale, -scale, scale);
      GlStateManager.disableLighting();
      GlStateManager.disableDepth();
      // Minecraft discards pixels below 10% alpha by default, which would erase faded plates.
      GlStateManager.alphaFunc(GL11.GL_GREATER, 0.003F);

      double playerDistance = this.mc.thePlayer.getDistance(waypoint.x + 0.5, waypoint.y, waypoint.z + 0.5);
      this.drawPlate(waypoint, playerDistance, opacityForDistance(playerDistance, config), config);

      GlStateManager.alphaFunc(GL11.GL_GREATER, 0.1F);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      GlStateManager.enableDepth();
      GlStateManager.disableBlend();
      GlStateManager.popMatrix();
   }

   /** Plates grow slowly with distance so far-away waypoints stay readable. */
   private static float scaleForDistance(double distance) {
      double d = Math.min(distance, 100.0);
      return (float) Math.max(0.03, d * 0.0018 * Math.min(1.8, 1.0 + d / 180.0));
   }

   /** 1 when far away, easing down to the "Opacity up close" setting as the player gets near. */
   private static float opacityForDistance(double distance, ModConfig config) {
      if (config.labelFadeDistance <= FULL_FADE_DISTANCE || distance >= config.labelFadeDistance) {
         return 1.0F;
      }

      double t = Math.max(0.0, (distance - FULL_FADE_DISTANCE) / (config.labelFadeDistance - FULL_FADE_DISTANCE));
      double smooth = t * t * (3.0 - 2.0 * t);
      double near = config.labelNearAlpha / 255.0;
      return (float) (near + (1.0 - near) * smooth);
   }

   /** Draws the plate centered on (0, 0). {@code opacity} (0-1) applies to every part of it. */
   private void drawPlate(Waypoint waypoint, double distance, float opacity, ModConfig config) {
      FontRenderer font = this.mc.fontRendererObj;
      String sharedPrefix = waypoint.shared ? "(C) " : "";
      String text = buildText(waypoint, distance);
      boolean showHead = config.labelShowOwnerHead && waypoint.owner != null;

      int textWidth = font.getStringWidth(sharedPrefix) + font.getStringWidth(text);
      int headWidth = showHead ? HEAD_SIZE + (textWidth > 0 ? HEAD_TEXT_GAP : 0) : 0;
      int padX = config.labelBoxPadding;
      int padY = Math.max(2, config.labelBoxPadding / 2);
      int contentHeight = showHead ? HEAD_SIZE : FONT_HEIGHT;
      int width = headWidth + textWidth + padX * 2;
      int height = contentHeight + padY * 2;
      int left = -width / 2;
      int top = -height / 2;
      int right = left + width;
      int bottom = top + height;
      float radius = config.labelCornerRadius;
      int alpha = Math.round(255 * opacity);
      int accent = Theme.withAlpha(waypoint.color, alpha);

      RoundedRect.fill(left, top, right, bottom, radius, Theme.withAlpha(Theme.PLATE_BACKGROUND, Math.round(config.labelBackgroundAlpha * opacity)));
      switch (config.labelAccentStyle) {
         case LINE:
            float inset = Math.min(radius, width / 2.0F);
            RoundedRect.fill(left + inset, bottom - 1, right - inset, bottom, 0, accent);
            break;
         case OUTLINE:
            RoundedRect.outline(left, top, right, bottom, radius, 1, accent);
            break;
         default:
            break;
      }

      int x = left + padX;
      if (showHead) {
         this.drawHead(waypoint.owner, x, top + padY, opacity);
         x += headWidth;
      }

      GlStateManager.enableBlend(); // RoundedRect turns it off; needed for see-through text
      int textY = top + (height - FONT_HEIGHT) / 2 + 1;
      if (!sharedPrefix.isEmpty()) {
         font.drawString(sharedPrefix, x, textY, Theme.withAlpha(Theme.SHARED_MARK, alpha));
         x += font.getStringWidth(sharedPrefix);
      }

      font.drawString(text, x, textY, Theme.withAlpha(Theme.PLATE_TEXT, alpha));
   }

   private static String buildText(Waypoint waypoint, double distance) {
      String name = waypoint.showText && waypoint.name != null ? waypoint.name : "";
      if (!waypoint.showDistance) {
         return name;
      }

      String meters = Math.round(distance) + "m";
      return name.isEmpty() ? meters : name + " [" + meters + "]";
   }

   private void drawHead(String playerName, int x, int y, float opacity) {
      this.mc.getTextureManager().bindTexture(this.skins.get(playerName));
      GlStateManager.enableBlend();
      GlStateManager.color(1.0F, 1.0F, 1.0F, opacity);
      Gui.drawScaledCustomSizeModalRect(x, y, 8.0F, 8.0F, 8, 8, HEAD_SIZE, HEAD_SIZE, 64.0F, 64.0F); // face
      Gui.drawScaledCustomSizeModalRect(x, y, 40.0F, 8.0F, 8, 8, HEAD_SIZE, HEAD_SIZE, 64.0F, 64.0F); // hat layer
   }

   private Vec3 getCameraLook() {
      float pitch = this.mc.getRenderManager().playerViewX;
      float yaw = this.mc.getRenderManager().playerViewY;
      float cosYaw = MathHelper.cos(-yaw * 0.017453292F - (float) Math.PI);
      float sinYaw = MathHelper.sin(-yaw * 0.017453292F - (float) Math.PI);
      float cosPitch = -MathHelper.cos(-pitch * 0.017453292F);
      float sinPitch = MathHelper.sin(-pitch * 0.017453292F);
      return new Vec3(sinYaw * cosPitch, sinPitch, cosYaw * cosPitch);
   }
}
