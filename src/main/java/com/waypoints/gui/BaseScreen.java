package com.waypoints.gui;

import com.waypoints.WaypointsMod;
import com.waypoints.gui.widget.TextInput;
import com.waypoints.gui.widget.Widget;
import com.waypoints.render.RoundedRect;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

/**
 * Base class of the mod's screens.
 *
 * <p>Screens are laid out on a fixed {@value #CANVAS_WIDTH}x{@value #CANVAS_HEIGHT} canvas that is centered
 * and shrunk to fit small windows, so positions can be written as plain numbers.
 *
 * <p>Subclasses add widgets in {@link #buildUi()} with {@link #add}, and draw panels/text in
 * {@link #drawBackgroundLayer} and {@link #drawForegroundLayer}. Clicks, drags, keys and the mouse wheel are
 * routed to the widgets automatically. Call {@link #rebuild()} after changing what should be on screen.
 */
public abstract class BaseScreen extends GuiScreen {
   protected static final int CANVAS_WIDTH = 960;
   protected static final int CANVAS_HEIGHT = 540;

   private final List<Widget> widgets = new ArrayList<>();
   private float scale = 1.0F;
   private float offsetX;
   private float offsetY;

   /** Add this screen's widgets with {@link #add}. Called on open, on resize and on {@link #rebuild()}. */
   protected abstract void buildUi();

   /** Panels and anything that should be behind the widgets. */
   protected void drawBackgroundLayer(int mouseX, int mouseY) {
   }

   /** Titles, labels and anything that should be on top of the widgets. */
   protected void drawForegroundLayer(int mouseX, int mouseY) {
   }

   /** Enter key. */
   protected void onSubmit() {
   }

   /** Mouse wheel: +1 = up, -1 = down. */
   protected void onScroll(int direction, int mouseX, int mouseY) {
   }

   protected <T extends Widget> T add(T widget) {
      this.widgets.add(widget);
      return widget;
   }

   protected void rebuild() {
      this.widgets.clear();
      this.buildUi();
   }

   @Override
   public void initGui() {
      Keyboard.enableRepeatEvents(true);
      this.updateCanvas();
      this.rebuild();
   }

   @Override
   public void onGuiClosed() {
      Keyboard.enableRepeatEvents(false);
      for (Widget widget : this.widgets) {
         widget.mouseReleased();
      }
   }

   @Override
   public void updateScreen() {
      for (Widget widget : this.widgets) {
         widget.tick();
      }
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      this.updateCanvas();
      int canvasX = this.toCanvasX(mouseX);
      int canvasY = this.toCanvasY(mouseY);
      GlStateManager.pushMatrix();
      GlStateManager.translate(this.offsetX, this.offsetY, 0.0F);
      GlStateManager.scale(this.scale, this.scale, 1.0F);
      this.drawBackgroundLayer(canvasX, canvasY);
      for (Widget widget : this.widgets) {
         if (widget.visible) {
            widget.draw(canvasX, canvasY);
         }
      }

      this.drawForegroundLayer(canvasX, canvasY);
      GlStateManager.popMatrix();
      super.drawScreen(mouseX, mouseY, partialTicks);
   }

   @Override
   protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
      super.mouseClicked(mouseX, mouseY, mouseButton);
      int canvasX = this.toCanvasX(mouseX);
      int canvasY = this.toCanvasY(mouseY);
      // Copy: a click may rebuild the screen while we iterate.
      List<Widget> snapshot = new ArrayList<>(this.widgets);
      for (Widget widget : snapshot) {
         widget.anyClick(canvasX, canvasY);
      }

      for (int i = snapshot.size() - 1; i >= 0; i--) {
         Widget widget = snapshot.get(i);
         if (widget.visible && widget.mousePressed(canvasX, canvasY, mouseButton)) {
            return;
         }
      }
   }

   @Override
   protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
      super.mouseClickMove(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
      for (Widget widget : new ArrayList<>(this.widgets)) {
         widget.mouseDragged(this.toCanvasX(mouseX), this.toCanvasY(mouseY));
      }
   }

   @Override
   protected void mouseReleased(int mouseX, int mouseY, int state) {
      super.mouseReleased(mouseX, mouseY, state);
      for (Widget widget : new ArrayList<>(this.widgets)) {
         widget.mouseReleased();
      }
   }

   @Override
   public void handleMouseInput() throws IOException {
      super.handleMouseInput();
      int wheel = Mouse.getEventDWheel();
      if (wheel != 0) {
         int mouseX = Mouse.getEventX() * this.width / this.mc.displayWidth;
         int mouseY = this.height - Mouse.getEventY() * this.height / this.mc.displayHeight - 1;
         this.onScroll(wheel > 0 ? 1 : -1, this.toCanvasX(mouseX), this.toCanvasY(mouseY));
      }
   }

   @Override
   protected void keyTyped(char typedChar, int keyCode) throws IOException {
      if (keyCode == Keyboard.KEY_TAB) {
         this.focusNextTextInput(GuiScreen.isShiftKeyDown());
         return;
      }

      if (keyCode == Keyboard.KEY_RETURN || keyCode == Keyboard.KEY_NUMPADENTER) {
         this.onSubmit();
         return;
      }

      for (Widget widget : new ArrayList<>(this.widgets)) {
         if (widget.keyTyped(typedChar, keyCode)) {
            return;
         }
      }

      if (keyCode == Keyboard.KEY_ESCAPE) {
         this.onEscape();
      }
   }

   /** Esc key. Closes the screen by default. */
   protected void onEscape() {
      this.mc.displayGuiScreen(null);
   }

   private void focusNextTextInput(boolean backwards) {
      List<TextInput> inputs = new ArrayList<>();
      int focused = -1;
      for (Widget widget : this.widgets) {
         if (widget instanceof TextInput && widget.visible) {
            if (((TextInput) widget).isFocused()) {
               focused = inputs.size();
            }

            inputs.add((TextInput) widget);
         }
      }

      if (inputs.isEmpty()) {
         return;
      }

      int next = focused < 0 ? 0 : (focused + (backwards ? -1 : 1) + inputs.size()) % inputs.size();
      for (int i = 0; i < inputs.size(); i++) {
         inputs.get(i).setFocused(i == next);
      }
   }

   // ---- Drawing helpers for subclasses (canvas coordinates) ----

   /** Panel with the "Menu opacity" and "Menu corner radius" settings applied. */
   protected void drawPanel(int left, int top, int right, int bottom, int rgb) {
      RoundedRect.fill(left, top, right, bottom, WaypointsMod.CONFIG.menuCornerRadius, this.menuColor(rgb));
   }

   protected int menuColor(int rgb) {
      return Theme.withAlpha(rgb, WaypointsMod.CONFIG.menuBackgroundAlpha);
   }

   protected void drawText(String text, int x, int y, int color) {
      this.fontRendererObj.drawStringWithShadow(text, x, y, color);
   }

   /** Draws text cut with "..." so it never gets wider than {@code maxWidth}. */
   protected void drawTextClipped(String text, int x, int y, int maxWidth, int color) {
      if (this.fontRendererObj.getStringWidth(text) > maxWidth) {
         text = this.fontRendererObj.trimStringToWidth(text, maxWidth - this.fontRendererObj.getStringWidth("...")) + "...";
      }

      this.drawText(text, x, y, color);
   }

   // ---- Canvas math ----

   private void updateCanvas() {
      this.scale = Math.min(1.0F, Math.min(this.width / (float) CANVAS_WIDTH, this.height / (float) CANVAS_HEIGHT));
      if (this.scale <= 0.0F) {
         this.scale = 1.0F;
      }

      this.offsetX = (this.width - CANVAS_WIDTH * this.scale) / 2.0F;
      this.offsetY = (this.height - CANVAS_HEIGHT * this.scale) / 2.0F;
   }

   private int toCanvasX(int mouseX) {
      return (int) Math.floor((mouseX - this.offsetX) / this.scale);
   }

   private int toCanvasY(int mouseY) {
      return (int) Math.floor((mouseY - this.offsetY) / this.scale);
   }
}
