package com.waypoints.gui.widget;

import com.waypoints.gui.Theme;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.util.ResourceLocation;

/** A rounded button. The label is a supplier so it can change ("Show" / "Hide") without rebuilding. */
public class Button extends Widget {
   private final Supplier<String> label;
   private final Style style;
   private final ClickHandler onClick;

   public Button(int x, int y, int width, int height, Supplier<String> label, Style style, ClickHandler onClick) {
      super(x, y, width, height);
      this.label = label;
      this.style = style;
      this.onClick = onClick;
   }

   public Button(int x, int y, int width, int height, String label, Style style, Runnable onClick) {
      this(x, y, width, height, () -> label, style, mouseButton -> onClick.run());
   }

   @Override
   public void draw(int mouseX, int mouseY) {
      boolean hovered = this.contains(mouseX, mouseY);
      if (this.style != Style.GHOST || hovered) {
         this.drawBox(hovered ? this.style.hover : this.style.background);
      }

      drawCenteredText(this.label.get(), this.x + this.width / 2, this.y + (this.height - 8) / 2 + 1, this.style.text);
   }

   @Override
   public boolean mousePressed(int mouseX, int mouseY, int button) {
      if (!this.contains(mouseX, mouseY) || button > 1) {
         return false;
      }

      Minecraft.getMinecraft().getSoundHandler().playSound(PositionedSoundRecord.create(new ResourceLocation("gui.button.press"), 1.0F));
      this.onClick.onClick(button);
      return true;
   }

   /** Receives 0 for left click, 1 for right click. */
   public interface ClickHandler {
      void onClick(int mouseButton);
   }

   public enum Style {
      NORMAL(Theme.BUTTON, Theme.BUTTON_HOVER, Theme.BUTTON_TEXT),
      PRIMARY(Theme.PRIMARY, Theme.PRIMARY_HOVER, Theme.PRIMARY_TEXT),
      DANGER(Theme.DANGER, Theme.DANGER_HOVER, Theme.DANGER_TEXT),
      /** No background until hovered (close buttons). */
      GHOST(0, Theme.BUTTON_HOVER, Theme.TEXT_MUTED);

      final int background;
      final int hover;
      final int text;

      Style(int background, int hover, int text) {
         this.background = background;
         this.hover = hover;
         this.text = text;
      }
   }
}
