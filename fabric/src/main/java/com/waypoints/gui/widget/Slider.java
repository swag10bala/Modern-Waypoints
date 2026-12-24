package com.waypoints.gui.widget;

import com.waypoints.WaypointsMod;
import com.waypoints.config.ConfigOption;
import com.waypoints.gui.Theme;
import com.waypoints.render.RoundedRect;

/** Drag (or click) to change a numeric {@link ConfigOption.Slider}. Saves when released. */
public class Slider extends Widget {
   private static final int TRACK_HEIGHT = 4;
   private static final int KNOB_WIDTH = 8;

   private final ConfigOption.Slider option;
   private boolean dragging;

   public Slider(int x, int y, int width, int height, ConfigOption.Slider option) {
      super(x, y, width, height);
      this.option = option;
   }

   @Override
   public void draw(int mouseX, int mouseY) {
      float fraction = Math.max(0.0F, Math.min(1.0F, this.option.getFraction(WaypointsMod.CONFIG)));
      int trackTop = this.y + (this.height - TRACK_HEIGHT) / 2;
      int fillRight = this.x + Math.round(this.width * fraction);
      RoundedRect.fill(this.x, trackTop, this.x + this.width, trackTop + TRACK_HEIGHT, TRACK_HEIGHT / 2.0F, Theme.SLIDER_TRACK);
      RoundedRect.fill(this.x, trackTop, fillRight, trackTop + TRACK_HEIGHT, TRACK_HEIGHT / 2.0F, Theme.SLIDER_FILL);

      boolean active = this.dragging || this.contains(mouseX, mouseY);
      int knobLeft = fillRight - KNOB_WIDTH / 2;
      RoundedRect.fill(knobLeft, this.y + 1, knobLeft + KNOB_WIDTH, this.y + this.height - 1,
         Math.min(KNOB_WIDTH / 2.0F, WaypointsMod.CONFIG.buttonCornerRadius),
         active ? Theme.SELECTION : Theme.SLIDER_KNOB);
   }

   @Override
   public boolean mousePressed(int mouseX, int mouseY, int button) {
      if (button != 0 || !this.contains(mouseX, mouseY)) {
         return false;
      }

      this.dragging = true;
      this.mouseDragged(mouseX, mouseY);
      return true;
   }

   @Override
   public void mouseDragged(int mouseX, int mouseY) {
      if (this.dragging) {
         this.option.setFraction(WaypointsMod.CONFIG, (mouseX - this.x) / (float) this.width);
      }
   }

   @Override
   public void mouseReleased() {
      if (this.dragging) {
         this.dragging = false;
         WaypointsMod.CONFIG.save();
      }
   }
}
