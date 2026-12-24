package com.waypoints.gui.screen;

import com.waypoints.WaypointsMod;
import com.waypoints.gui.BaseScreen;
import com.waypoints.gui.Theme;
import com.waypoints.gui.widget.Button;
import com.waypoints.gui.widget.Button.Style;
import com.waypoints.util.Chat;
import com.waypoints.waypoint.Dimension;
import com.waypoints.waypoint.Waypoint;
import net.minecraft.client.resources.I18n;

/** Opened by clicking a shared waypoint in chat: asks whether to add it. */
public class ShareConfirmScreen extends BaseScreen {
   private static final int PANEL_W = 360;
   private static final int PANEL_H = 130;
   private static final int PANEL_X = (CANVAS_WIDTH - PANEL_W) / 2;
   private static final int PANEL_Y = (CANVAS_HEIGHT - PANEL_H) / 2;

   private final Waypoint waypoint;

   public ShareConfirmScreen(Waypoint waypoint) {
      this.waypoint = waypoint;
   }

   @Override
   protected void buildUi() {
      int buttonY = PANEL_Y + PANEL_H - 40;
      this.add(new Button(PANEL_X + PANEL_W / 2 - 84, buttonY, 80, 24, I18n.format("gui.waypoints.share.yes"), Style.PRIMARY, this::accept));
      this.add(new Button(PANEL_X + PANEL_W / 2 + 4, buttonY, 80, 24, I18n.format("gui.waypoints.share.no"), Style.NORMAL,
         () -> this.mc.displayGuiScreen(null)));
   }

   @Override
   protected void onSubmit() {
      this.accept();
   }

   private void accept() {
      WaypointsMod.WAYPOINTS.ensureContext(this.mc);
      if (!WaypointsMod.WAYPOINTS.containsShared(this.waypoint)) {
         WaypointsMod.WAYPOINTS.add(this.waypoint);
      }

      Chat.info("chat.waypoints.sharedAdded");
      this.mc.displayGuiScreen(null);
   }

   @Override
   protected void drawBackgroundLayer(int mouseX, int mouseY) {
      this.drawPanel(PANEL_X, PANEL_Y, PANEL_X + PANEL_W, PANEL_Y + PANEL_H, Theme.PANEL);
   }

   @Override
   protected void drawForegroundLayer(int mouseX, int mouseY) {
      int left = PANEL_X + 24;
      int maxWidth = PANEL_W - 48;
      this.drawTextClipped(I18n.format("gui.waypoints.share.title", this.waypoint.owner), left, PANEL_Y + 24, maxWidth, Theme.TEXT_TITLE);
      this.drawTextClipped(this.waypoint.name, left, PANEL_Y + 44, maxWidth, 0xFF000000 | this.waypoint.color);
      this.drawTextClipped(this.waypoint.coordinatesText() + "  " + Dimension.displayName(this.waypoint.dimension),
         left, PANEL_Y + 58, maxWidth, Theme.TEXT);
   }
}
