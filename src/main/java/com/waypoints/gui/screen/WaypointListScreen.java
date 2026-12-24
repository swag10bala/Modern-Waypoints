package com.waypoints.gui.screen;

import com.waypoints.WaypointsMod;
import com.waypoints.config.ConfigOption;
import com.waypoints.config.ConfigOptions;
import com.waypoints.gui.BaseScreen;
import com.waypoints.gui.Theme;
import com.waypoints.gui.widget.Button;
import com.waypoints.gui.widget.Button.Style;
import com.waypoints.gui.widget.Checkbox;
import com.waypoints.gui.widget.Slider;
import com.waypoints.render.RoundedRect;
import com.waypoints.share.ShareCodec;
import com.waypoints.util.Chat;
import com.waypoints.waypoint.Dimension;
import com.waypoints.waypoint.Waypoint;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;

/** Main menu (default key M): the waypoint list and the Settings tab. */
public class WaypointListScreen extends BaseScreen {
   // ---- Layout (canvas pixels) ----
   private static final int PANEL_X = 150;
   private static final int PANEL_Y = 65;
   private static final int PANEL_W = 660;
   private static final int PANEL_H = 410;
   private static final int SIDEBAR_W = 160;
   private static final int CONTENT_LEFT = PANEL_X + SIDEBAR_W + 20;
   private static final int CONTENT_RIGHT = PANEL_X + PANEL_W - 20;
   private static final int CONTENT_TOP = PANEL_Y + 46;

   private static final int ROW_HEIGHT = 36;
   private static final int ROW_STRIDE = 42;
   private static final int VISIBLE_ROWS = 8;

   private static final int SETTING_ROW_STRIDE = 24;
   private static final int SETTING_CONTROL_X = CONTENT_LEFT + 220;
   private static final int SETTING_CONTROL_W = 200;

   private Tab tab = Tab.WAYPOINTS;
   private int scrollRows;
   /** Waypoint whose Delete button was clicked once and now asks for confirmation. */
   private Waypoint pendingDelete;
   /** Settings labels to draw: option + y. Filled by buildUi. */
   private final List<SettingRow> settingRows = new ArrayList<>();
   private final List<SectionHeading> sectionHeadings = new ArrayList<>();

   public WaypointListScreen() {
   }

   public WaypointListScreen(Tab tab) {
      this.tab = tab;
   }

   @Override
   protected void buildUi() {
      WaypointsMod.WAYPOINTS.ensureContext(this.mc);
      this.settingRows.clear();
      this.sectionHeadings.clear();

      // Sidebar
      this.add(new Button(PANEL_X + 12, PANEL_Y + 44, SIDEBAR_W - 24, 22,
         () -> I18n.format("gui.waypoints.nav.waypoints", WaypointsMod.WAYPOINTS.size()),
         this.tab == Tab.WAYPOINTS ? Style.NORMAL : Style.GHOST, b -> this.switchTab(Tab.WAYPOINTS)));
      this.add(new Button(PANEL_X + 12, PANEL_Y + 70, SIDEBAR_W - 24, 22,
         I18n.format("gui.waypoints.nav.settings"),
         this.tab == Tab.SETTINGS ? Style.NORMAL : Style.GHOST, () -> this.switchTab(Tab.SETTINGS)));
      this.add(new Button(PANEL_X + 12, PANEL_Y + PANEL_H - 36, SIDEBAR_W - 24, 24,
         I18n.format("gui.waypoints.list.add"), Style.PRIMARY, () -> this.mc.displayGuiScreen(new WaypointEditorScreen(this, null))));
      this.add(new Button(PANEL_X + PANEL_W - 30, PANEL_Y + 10, 20, 20, "x", Style.GHOST, () -> this.mc.displayGuiScreen(null)));

      if (this.tab == Tab.WAYPOINTS) {
         this.buildWaypointsTab();
      } else {
         this.buildSettingsTab();
      }
   }

   // ---------------------------------------------------------------- Waypoints tab

   private void buildWaypointsTab() {
      this.add(new Button(PANEL_X + PANEL_W - 38 - 96, PANEL_Y + 12, 96, 20,
         () -> I18n.format(WaypointsMod.WAYPOINTS.hasVisibleWaypoints() ? "gui.waypoints.list.hideAll" : "gui.waypoints.list.showAll"),
         Style.NORMAL, b -> WaypointsMod.WAYPOINTS.setAllVisible(!WaypointsMod.WAYPOINTS.hasVisibleWaypoints())));

      List<Waypoint> waypoints = WaypointsMod.WAYPOINTS.all();
      this.scrollRows = Math.max(0, Math.min(this.scrollRows, waypoints.size() - VISIBLE_ROWS));
      for (int row = 0; row < VISIBLE_ROWS && this.scrollRows + row < waypoints.size(); row++) {
         Waypoint waypoint = waypoints.get(this.scrollRows + row);
         int rowY = CONTENT_TOP + row * ROW_STRIDE;
         int buttonY = rowY + (ROW_HEIGHT - 18) / 2;
         RowButtons columns = new RowButtons();

         boolean confirming = waypoint == this.pendingDelete;
         this.add(new Button(columns.delete, buttonY, RowButtons.DELETE_W, 18,
            I18n.format(confirming ? "gui.waypoints.row.confirmDelete" : "gui.waypoints.row.delete"),
            confirming ? Style.DANGER : Style.NORMAL, () -> this.clickDelete(waypoint)));
         this.add(new Button(columns.edit, buttonY, RowButtons.EDIT_W, 18,
            I18n.format("gui.waypoints.row.edit"), Style.NORMAL, () -> this.mc.displayGuiScreen(new WaypointEditorScreen(this, waypoint))));
         this.add(new Button(columns.copy, buttonY, RowButtons.COPY_W, 18,
            I18n.format("gui.waypoints.row.copy"), Style.NORMAL, () -> copyShareCode(waypoint)));
         this.add(new Button(columns.visibility, buttonY, RowButtons.VISIBILITY_W, 18,
            () -> I18n.format(waypoint.isVisible() ? "gui.waypoints.row.hide" : "gui.waypoints.row.show"),
            Style.NORMAL, b -> {
               waypoint.setVisible(!waypoint.isVisible());
               WaypointsMod.WAYPOINTS.changed();
            }));
      }
   }

   private void clickDelete(Waypoint waypoint) {
      if (this.pendingDelete == waypoint) {
         WaypointsMod.WAYPOINTS.remove(waypoint);
         this.pendingDelete = null;
      } else {
         this.pendingDelete = waypoint;
      }

      this.rebuild();
   }

   static void copyShareCode(Waypoint waypoint) {
      GuiScreen.setClipboardString(ShareCodec.createMessage(waypoint));
      Chat.info("chat.waypoints.copied");
   }

   private void drawWaypointsTab(int mouseX, int mouseY) {
      List<Waypoint> waypoints = WaypointsMod.WAYPOINTS.all();
      this.drawText(I18n.format("gui.waypoints.list.title"), CONTENT_LEFT, PANEL_Y + 18, Theme.TEXT_TITLE);
      if (waypoints.isEmpty()) {
         this.drawText(I18n.format("gui.waypoints.list.empty"), CONTENT_LEFT, CONTENT_TOP + 8, Theme.TEXT_MUTED);
         return;
      }

      int radius = Math.min(WaypointsMod.CONFIG.menuCornerRadius, 6);
      for (int row = 0; row < VISIBLE_ROWS && this.scrollRows + row < waypoints.size(); row++) {
         Waypoint waypoint = waypoints.get(this.scrollRows + row);
         int rowY = CONTENT_TOP + row * ROW_STRIDE;
         boolean hovered = mouseX >= CONTENT_LEFT && mouseX < CONTENT_RIGHT && mouseY >= rowY && mouseY < rowY + ROW_HEIGHT;
         RoundedRect.fill(CONTENT_LEFT, rowY, CONTENT_RIGHT, rowY + ROW_HEIGHT, radius, hovered ? Theme.ROW_HOVER : Theme.ROW);
         RoundedRect.fill(CONTENT_LEFT + 10, rowY + 8, CONTENT_LEFT + 18, rowY + 16, 4, 0xFF000000 | waypoint.color);

         int textX = CONTENT_LEFT + 26;
         int maxTextWidth = new RowButtons().visibility - textX - 8;
         int nameColor = waypoint.isVisible() ? Theme.TEXT_TITLE : Theme.TEXT_MUTED;
         this.drawTextClipped(waypoint.name, textX, rowY + 7, maxTextWidth, nameColor);
         String info = waypoint.coordinatesText() + "  " + Dimension.displayName(waypoint.dimension) + "  " + waypoint.group
            + (waypoint.shared ? "  (" + waypoint.owner + ")" : "");
         this.drawTextClipped(info, textX, rowY + 20, maxTextWidth, Theme.TEXT_MUTED);
      }

      // Scroll bar
      if (waypoints.size() > VISIBLE_ROWS) {
         int trackTop = CONTENT_TOP;
         int trackHeight = VISIBLE_ROWS * ROW_STRIDE - (ROW_STRIDE - ROW_HEIGHT);
         int thumbHeight = Math.max(16, trackHeight * VISIBLE_ROWS / waypoints.size());
         int thumbTop = trackTop + (trackHeight - thumbHeight) * this.scrollRows / (waypoints.size() - VISIBLE_ROWS);
         RoundedRect.fill(CONTENT_RIGHT + 6, trackTop, CONTENT_RIGHT + 9, trackTop + trackHeight, 1.5F, Theme.ROW);
         RoundedRect.fill(CONTENT_RIGHT + 6, thumbTop, CONTENT_RIGHT + 9, thumbTop + thumbHeight, 1.5F, 0xFF000000 | Theme.TEXT_MUTED);
      }
   }

   @Override
   protected void onScroll(int direction, int mouseX, int mouseY) {
      if (this.tab == Tab.WAYPOINTS) {
         this.scrollRows -= direction;
         this.rebuild();
      }
   }

   /** X positions of the buttons on a waypoint row, right to left. */
   private static final class RowButtons {
      static final int DELETE_W = 52;
      static final int EDIT_W = 40;
      static final int COPY_W = 44;
      static final int VISIBILITY_W = 46;
      static final int GAP = 4;

      final int delete = CONTENT_RIGHT - 8 - DELETE_W;
      final int edit = this.delete - GAP - EDIT_W;
      final int copy = this.edit - GAP - COPY_W;
      final int visibility = this.copy - GAP - VISIBILITY_W;
   }

   // ---------------------------------------------------------------- Settings tab

   private void buildSettingsTab() {
      int y = CONTENT_TOP;
      ConfigOption.Section currentSection = null;
      for (ConfigOption option : ConfigOptions.ALL) {
         if (option.section != currentSection) {
            if (currentSection != null) {
               y += 8;
            }

            currentSection = option.section;
            this.sectionHeadings.add(new SectionHeading(I18n.format(currentSection.langKey), y));
            y += 18;
         }

         this.settingRows.add(new SettingRow(option, y));
         this.addControl(option, y);
         y += SETTING_ROW_STRIDE;
      }

      this.add(new Button(CONTENT_LEFT, PANEL_Y + PANEL_H - 36, 130, 22, I18n.format("gui.waypoints.settings.reset"), Style.NORMAL, () -> {
         WaypointsMod.CONFIG.resetToDefaults();
         this.rebuild();
      }));
   }

   private void addControl(ConfigOption option, int y) {
      if (option instanceof ConfigOption.Slider) {
         this.add(new Slider(SETTING_CONTROL_X, y, SETTING_CONTROL_W, 16, (ConfigOption.Slider) option));
      } else if (option instanceof ConfigOption.Toggle) {
         ConfigOption.Toggle toggle = (ConfigOption.Toggle) option;
         this.add(new Checkbox(SETTING_CONTROL_X, y + 2, "",
            () -> toggle.get(WaypointsMod.CONFIG),
            value -> {
               toggle.set(WaypointsMod.CONFIG, value);
               WaypointsMod.CONFIG.save();
            }));
      } else if (option instanceof ConfigOption.Choice) {
         ConfigOption.Choice<?> choice = (ConfigOption.Choice<?>) option;
         this.add(new Button(SETTING_CONTROL_X, y - 1, 120, 18, () -> choice.displayValue(WaypointsMod.CONFIG), Style.NORMAL, mouseButton -> {
            choice.cycle(WaypointsMod.CONFIG, mouseButton == 1);
            WaypointsMod.CONFIG.save();
         }));
      }
   }

   private void drawSettingsTab() {
      this.drawText(I18n.format("gui.waypoints.settings.title"), CONTENT_LEFT, PANEL_Y + 18, Theme.TEXT_TITLE);
      for (SectionHeading heading : this.sectionHeadings) {
         this.drawText(heading.title, CONTENT_LEFT, heading.y, Theme.TEXT_TITLE);
      }

      for (SettingRow row : this.settingRows) {
         String text = row.option.displayName();
         if (!(row.option instanceof ConfigOption.Choice)) {
            text += ": " + row.option.displayValue(WaypointsMod.CONFIG);
         }

         this.drawText(text, CONTENT_LEFT + 8, row.y + 4, Theme.TEXT);
      }

      this.drawText(I18n.format("gui.waypoints.settings.saved"), CONTENT_LEFT + 142, PANEL_Y + PANEL_H - 29, Theme.TEXT_MUTED);
   }

   private static final class SettingRow {
      final ConfigOption option;
      final int y;

      SettingRow(ConfigOption option, int y) {
         this.option = option;
         this.y = y;
      }
   }

   private static final class SectionHeading {
      final String title;
      final int y;

      SectionHeading(String title, int y) {
         this.title = title;
         this.y = y;
      }
   }

   // ---------------------------------------------------------------- Shared

   private void switchTab(Tab tab) {
      this.tab = tab;
      this.pendingDelete = null;
      this.rebuild();
   }

   @Override
   protected void drawBackgroundLayer(int mouseX, int mouseY) {
      this.drawPanel(PANEL_X, PANEL_Y, PANEL_X + PANEL_W, PANEL_Y + PANEL_H, Theme.PANEL);
      // Sidebar is a card inset in the panel, so it looks right with any corner radius.
      this.drawPanel(PANEL_X + 4, PANEL_Y + 4, PANEL_X + SIDEBAR_W, PANEL_Y + PANEL_H - 4, Theme.SIDEBAR);
      if (this.tab == Tab.WAYPOINTS) {
         this.drawWaypointsTab(mouseX, mouseY);
      }
   }

   @Override
   protected void drawForegroundLayer(int mouseX, int mouseY) {
      this.drawText(WaypointsMod.MOD_NAME, PANEL_X + 18, PANEL_Y + 18, Theme.TEXT_TITLE);
      if (this.tab == Tab.SETTINGS) {
         this.drawSettingsTab();
      }
   }

   public enum Tab {
      WAYPOINTS,
      SETTINGS
   }
}
