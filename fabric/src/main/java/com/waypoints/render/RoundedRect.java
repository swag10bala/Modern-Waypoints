package com.waypoints.render;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.opengl.GL11;

/**
 * Draws filled and outlined rectangles with smooth rounded corners.
 * Works anywhere {@code Gui.drawRect} works: in menus and in the world (current GL matrix).
 * A radius of 0 gives a plain rectangle.
 */
public final class RoundedRect {
   private RoundedRect() {
   }

   public static void fill(float left, float top, float right, float bottom, float radius, int argb) {
      if (right <= left || bottom <= top || (argb >>> 24) == 0) {
         return;
      }

      float[] points = perimeter(left, top, right, bottom, radius, segmentsFor(radius));
      begin(argb);
      WorldRenderer buffer = Tessellator.getInstance().getWorldRenderer();
      buffer.begin(GL11.GL_TRIANGLE_FAN, DefaultVertexFormats.POSITION);
      buffer.pos((left + right) / 2.0, (top + bottom) / 2.0, 0.0).endVertex();
      for (int i = 0; i < points.length; i += 2) {
         buffer.pos(points[i], points[i + 1], 0.0).endVertex();
      }

      buffer.pos(points[0], points[1], 0.0).endVertex();
      Tessellator.getInstance().draw();
      end();
   }

   /** A border of {@code thickness} drawn inside the given bounds. */
   public static void outline(float left, float top, float right, float bottom, float radius, float thickness, int argb) {
      if (right <= left || bottom <= top || (argb >>> 24) == 0) {
         return;
      }

      int segments = segmentsFor(radius);
      float[] outer = perimeter(left, top, right, bottom, radius, segments);
      float[] inner = perimeter(left + thickness, top + thickness, right - thickness, bottom - thickness,
         Math.max(0.0F, radius - thickness), segments);
      begin(argb);
      WorldRenderer buffer = Tessellator.getInstance().getWorldRenderer();
      buffer.begin(GL11.GL_TRIANGLE_STRIP, DefaultVertexFormats.POSITION);
      for (int i = 0; i <= outer.length; i += 2) {
         // Inner before outer keeps the strip's triangles in the same winding as fill().
         int index = i % outer.length;
         buffer.pos(inner[index], inner[index + 1], 0.0).endVertex();
         buffer.pos(outer[index], outer[index + 1], 0.0).endVertex();
      }

      Tessellator.getInstance().draw();
      end();
   }

   /**
    * Points around the rectangle as x,y pairs, in the same winding as {@code Gui.drawRect}
    * (bottom-left, bottom-right, top-right, top-left), so face culling treats both alike.
    */
   private static float[] perimeter(float left, float top, float right, float bottom, float radius, int segments) {
      float r = Math.max(0.0F, Math.min(radius, Math.min(right - left, bottom - top) / 2.0F));
      float[][] centers = {
         {left + r, bottom - r},
         {right - r, bottom - r},
         {right - r, top + r},
         {left + r, top + r}
      };
      float[] points = new float[4 * (segments + 1) * 2];
      int n = 0;

      for (int corner = 0; corner < 4; corner++) {
         double startAngle = Math.PI - corner * Math.PI / 2.0;
         for (int s = 0; s <= segments; s++) {
            double angle = startAngle - s * (Math.PI / 2.0) / segments;
            points[n++] = centers[corner][0] + (float) Math.cos(angle) * r;
            points[n++] = centers[corner][1] + (float) Math.sin(angle) * r;
         }
      }

      return points;
   }

   private static int segmentsFor(float radius) {
      return radius <= 0.0F ? 1 : Math.max(3, Math.min(12, Math.round(radius * 1.5F)));
   }

   private static void begin(int argb) {
      GlStateManager.enableBlend();
      GlStateManager.disableTexture2D();
      GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
      GlStateManager.color(
         (argb >> 16 & 0xFF) / 255.0F,
         (argb >> 8 & 0xFF) / 255.0F,
         (argb & 0xFF) / 255.0F,
         (argb >>> 24) / 255.0F
      );
   }

   private static void end() {
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      GlStateManager.enableTexture2D();
      GlStateManager.disableBlend();
   }
}
