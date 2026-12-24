package com.waypoints.gui.widget;

import com.waypoints.WaypointsMod;
import com.waypoints.gui.Theme;
import com.waypoints.render.RoundedRect;
import net.minecraft.client.gui.GuiTextField;

/** A rounded text box. Wraps vanilla's GuiTextField for typing, selection and copy/paste. */
public class TextInput extends Widget {
   private static final int PADDING_X = 6;

   private final GuiTextField field;

   public TextInput(int x, int y, int width, int height, int maxLength) {
      super(x, y, width, height);
      this.field = new GuiTextField(0, font(), x + PADDING_X, y + (height - 8) / 2, width - PADDING_X * 2, 8);
      this.field.setEnableBackgroundDrawing(false);
      this.field.setMaxStringLength(maxLength);
   }

   public String getText() {
      return this.field.getText();
   }

   public void setText(String text) {
      this.field.setText(text == null ? "" : text);
   }

   public boolean isFocused() {
      return this.field.isFocused();
   }

   public void setFocused(boolean focused) {
      this.field.setFocused(focused);
   }

   @Override
   public void draw(int mouseX, int mouseY) {
      boolean focused = this.field.isFocused();
      float radius = WaypointsMod.CONFIG.buttonCornerRadius;
      if (focused) {
         RoundedRect.fill(this.x - 1, this.y - 1, this.x + this.width + 1, this.y + this.height + 1, radius + 1, Theme.FIELD_BORDER_FOCUSED);
      }

      RoundedRect.fill(this.x, this.y, this.x + this.width, this.y + this.height, radius, focused ? Theme.FIELD_FOCUSED : Theme.FIELD);
      this.field.drawTextBox();
   }

   @Override
   public boolean mousePressed(int mouseX, int mouseY, int button) {
      if (!this.contains(mouseX, mouseY)) {
         return false;
      }

      // Clicks anywhere in the box count; clamp them into the inner text area for cursor placement.
      int innerX = Math.max(this.field.xPosition, Math.min(mouseX, this.field.xPosition + this.field.getWidth() - 1));
      this.field.mouseClicked(innerX, this.field.yPosition, button);
      return true;
   }

   @Override
   public void anyClick(int mouseX, int mouseY) {
      if (!this.contains(mouseX, mouseY)) {
         this.field.setFocused(false);
      }
   }

   @Override
   public boolean keyTyped(char typedChar, int keyCode) {
      return this.field.isFocused() && this.field.textboxKeyTyped(typedChar, keyCode);
   }

   @Override
   public void tick() {
      this.field.updateCursorCounter();
   }
}
