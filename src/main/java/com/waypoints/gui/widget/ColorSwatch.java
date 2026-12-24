package com.waypoints.gui.widget;

import com.waypoints.WaypointsMod;
import com.waypoints.gui.Theme;
import com.waypoints.render.RoundedRect;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

/** One clickable color square; outlined when it is the selected color. */
public class ColorSwatch extends Widget {
   private final int color;
   private final IntSupplier selected;
   private final IntConsumer onSelect;

   public ColorSwatch(int x, int y, int size, int color, IntSupplier selected, IntConsumer onSelect) {
      super(x, y, size, size);
      this.color = color;
      this.selected = selected;
      this.onSelect = onSelect;
   }

   @Override
   public void draw(int mouseX, int mouseY) {
      float radius = WaypointsMod.CONFIG.buttonCornerRadius;
      boolean isSelected = (this.selected.getAsInt() & 0xFFFFFF) == this.color;
      if (isSelected || this.contains(mouseX, mouseY)) {
         RoundedRect.outline(this.x - 2, this.y - 2, this.x + this.width + 2, this.y + this.height + 2, radius + 2, 1,
            isSelected ? Theme.SELECTION : Theme.TEXT_MUTED | 0xFF000000);
      }

      RoundedRect.fill(this.x, this.y, this.x + this.width, this.y + this.height, radius, 0xFF000000 | this.color);
   }

   @Override
   public boolean mousePressed(int mouseX, int mouseY, int button) {
      if (button != 0 || !this.contains(mouseX, mouseY)) {
         return false;
      }

      this.onSelect.accept(this.color);
      return true;
   }
}
