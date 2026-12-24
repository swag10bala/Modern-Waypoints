package com.waypoints.gui.widget;

import com.waypoints.WaypointsMod;
import com.waypoints.render.RoundedRect;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;

/**
 * Base for everything clickable on a {@link com.waypoints.gui.BaseScreen}.
 * Coordinates are in the screen's fixed 960x540 canvas; the screen converts the mouse for you.
 */
public abstract class Widget {
   public int x;
   public int y;
   public int width;
   public int height;
   public boolean visible = true;

   protected Widget(int x, int y, int width, int height) {
      this.x = x;
      this.y = y;
      this.width = width;
      this.height = height;
   }

   public abstract void draw(int mouseX, int mouseY);

   /** Return true when the click was used, to stop other widgets from receiving it. */
   public boolean mousePressed(int mouseX, int mouseY, int button) {
      return false;
   }

   /** Called for every click on the screen, even outside this widget (e.g. to unfocus text fields). */
   public void anyClick(int mouseX, int mouseY) {
   }

   public void mouseDragged(int mouseX, int mouseY) {
   }

   public void mouseReleased() {
   }

   /** Return true when the key was used. */
   public boolean keyTyped(char typedChar, int keyCode) {
      return false;
   }

   public void tick() {
   }

   public boolean contains(int mouseX, int mouseY) {
      return mouseX >= this.x && mouseY >= this.y && mouseX < this.x + this.width && mouseY < this.y + this.height;
   }

   protected static FontRenderer font() {
      return Minecraft.getMinecraft().fontRendererObj;
   }

   /** Background box using the "Button corner radius" setting. */
   protected void drawBox(int color) {
      RoundedRect.fill(this.x, this.y, this.x + this.width, this.y + this.height, WaypointsMod.CONFIG.buttonCornerRadius, color);
   }

   protected static void drawCenteredText(String text, int centerX, int y, int color) {
      font().drawStringWithShadow(text, centerX - font().getStringWidth(text) / 2.0F, y, color);
   }
}
