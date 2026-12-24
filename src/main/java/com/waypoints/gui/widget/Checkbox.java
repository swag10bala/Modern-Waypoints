package com.waypoints.gui.widget;

import com.waypoints.WaypointsMod;
import com.waypoints.gui.Theme;
import com.waypoints.render.RoundedRect;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/** A check box followed by its label; clicking the label toggles it too. */
public class Checkbox extends Widget {
   private static final int BOX = 12;

   private final String label;
   private final BooleanSupplier getter;
   private final Consumer<Boolean> setter;

   public Checkbox(int x, int y, String label, BooleanSupplier getter, Consumer<Boolean> setter) {
      super(x, y, BOX + 6 + font().getStringWidth(label), BOX);
      this.label = label;
      this.getter = getter;
      this.setter = setter;
   }

   @Override
   public void draw(int mouseX, int mouseY) {
      boolean checked = this.getter.getAsBoolean();
      boolean hovered = this.contains(mouseX, mouseY);
      float radius = Math.min(3, WaypointsMod.CONFIG.buttonCornerRadius);
      int background = checked ? Theme.CHECKBOX_ON : (hovered ? Theme.BUTTON_HOVER : Theme.BUTTON);
      RoundedRect.fill(this.x, this.y, this.x + BOX, this.y + BOX, radius, background);
      if (checked) {
         RoundedRect.fill(this.x + 3, this.y + 3, this.x + BOX - 3, this.y + BOX - 3, Math.max(0, radius - 1), Theme.SELECTION);
      }

      font().drawStringWithShadow(this.label, this.x + BOX + 6, this.y + 2, hovered ? Theme.TEXT_TITLE : Theme.TEXT);
   }

   @Override
   public boolean mousePressed(int mouseX, int mouseY, int button) {
      if (button != 0 || !this.contains(mouseX, mouseY)) {
         return false;
      }

      this.setter.accept(!this.getter.getAsBoolean());
      return true;
   }
}
