package com.waypoints.gui.screen;

import com.waypoints.WaypointsMod;
import com.waypoints.gui.BaseScreen;
import com.waypoints.gui.Theme;
import com.waypoints.gui.widget.Button;
import com.waypoints.gui.widget.Button.Style;
import com.waypoints.gui.widget.Checkbox;
import com.waypoints.gui.widget.ColorSwatch;
import com.waypoints.gui.widget.TextInput;
import com.waypoints.waypoint.Dimension;
import com.waypoints.waypoint.Waypoint;
import com.waypoints.waypoint.WaypointColors;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;

/** Create a new waypoint (default key N) or edit an existing one. Enter saves, Tab jumps between fields. */
public class WaypointEditorScreen extends BaseScreen {
   // ---- Layout (canvas pixels) ----
   private static final int PANEL_X = 240;
   private static final int PANEL_Y = 120;
   private static final int PANEL_W = 480;
   private static final int PANEL_H = 280;
   private static final int LEFT = PANEL_X + 24;
   private static final int RIGHT_COLUMN = PANEL_X + 310;
   private static final int RIGHT_COLUMN_W = 146;
   private static final int FIELD_H = 22;
   private static final int ROW_NAME = PANEL_Y + 46;
   private static final int ROW_COORDS = PANEL_Y + 92;
   private static final int ROW_DISPLAY = PANEL_Y + 140;
   private static final int SWATCH_SIZE = 12;
   private static final int SWATCH_GAP = 4;

   private final GuiScreen parent;
   /** Null when creating a new waypoint. */
   private final Waypoint editing;

   private TextInput nameInput;
   private TextInput groupInput;
   private TextInput xInput;
   private TextInput yInput;
   private TextInput zInput;
   private int dimension;
   private int color = WaypointColors.DEFAULT;
   private boolean showText = true;
   private boolean showDistance = true;
   private boolean directionalOnly = false;
   private String error = "";

   public WaypointEditorScreen(GuiScreen parent, Waypoint editing) {
      this.parent = parent;
      this.editing = editing;
   }

   @Override
   protected void buildUi() {
      if (this.nameInput == null) {
         this.createInputs(); // only once, so resizing the window keeps what was typed
      }

      this.add(this.nameInput);
      this.add(this.groupInput);
      this.add(this.xInput);
      this.add(this.yInput);
      this.add(this.zInput);

      this.add(new Button(LEFT + 3 * 68, ROW_COORDS + 12, 64, FIELD_H, I18n.format("gui.waypoints.editor.here"), Style.NORMAL, this::fillPlayerPosition));
      this.add(new Button(RIGHT_COLUMN, ROW_COORDS + 12, RIGHT_COLUMN_W, FIELD_H,
         () -> Dimension.displayName(this.dimension), Style.NORMAL, b -> this.dimension = Dimension.next(this.dimension)));

      this.add(new Checkbox(LEFT, ROW_DISPLAY + 14, I18n.format("gui.waypoints.editor.showText"), () -> this.showText, v -> this.showText = v));
      this.add(new Checkbox(LEFT + 136, ROW_DISPLAY + 14, I18n.format("gui.waypoints.editor.showDistance"), () -> this.showDistance, v -> this.showDistance = v));
      this.add(new Checkbox(LEFT, ROW_DISPLAY + 34, I18n.format("gui.waypoints.editor.directionOnly"), () -> this.directionalOnly, v -> this.directionalOnly = v));

      for (int i = 0; i < WaypointColors.PALETTE.length; i++) {
         this.add(new ColorSwatch(RIGHT_COLUMN + i * (SWATCH_SIZE + SWATCH_GAP), ROW_DISPLAY + 16, SWATCH_SIZE,
            WaypointColors.PALETTE[i], () -> this.color, c -> this.color = c));
      }

      int buttonY = PANEL_Y + PANEL_H - 36;
      if (this.editing != null) {
         this.add(new Button(LEFT, buttonY, 120, 24, I18n.format("gui.waypoints.editor.copy"), Style.NORMAL, this::copyShareCode));
      }

      this.add(new Button(PANEL_X + PANEL_W - 24 - 80 - 8 - 80, buttonY, 80, 24, I18n.format("gui.waypoints.editor.cancel"), Style.NORMAL,
         () -> this.mc.displayGuiScreen(this.parent)));
      this.add(new Button(PANEL_X + PANEL_W - 24 - 80, buttonY, 80, 24,
         I18n.format(this.editing == null ? "gui.waypoints.editor.createButton" : "gui.waypoints.editor.save"), Style.PRIMARY, this::save));
      this.add(new Button(PANEL_X + PANEL_W - 30, PANEL_Y + 10, 20, 20, "x", Style.GHOST, () -> this.mc.displayGuiScreen(this.parent)));
   }

   private void createInputs() {
      this.nameInput = new TextInput(LEFT, ROW_NAME + 12, 270, FIELD_H, 40);
      this.groupInput = new TextInput(RIGHT_COLUMN, ROW_NAME + 12, RIGHT_COLUMN_W, FIELD_H, 32);
      this.xInput = new TextInput(LEFT, ROW_COORDS + 12, 64, FIELD_H, 12);
      this.yInput = new TextInput(LEFT + 68, ROW_COORDS + 12, 64, FIELD_H, 12);
      this.zInput = new TextInput(LEFT + 136, ROW_COORDS + 12, 64, FIELD_H, 12);

      if (this.editing != null) {
         this.nameInput.setText(this.editing.name);
         this.groupInput.setText(this.editing.group);
         this.xInput.setText(String.valueOf(this.editing.blockX()));
         this.yInput.setText(String.valueOf(this.editing.blockY()));
         this.zInput.setText(String.valueOf(this.editing.blockZ()));
         this.dimension = this.editing.dimension;
         this.color = this.editing.color;
         this.showText = this.editing.showText;
         this.showDistance = this.editing.showDistance;
         this.directionalOnly = this.editing.directionalOnly;
      } else {
         this.groupInput.setText(Waypoint.DEFAULT_GROUP);
         this.fillPlayerPosition();
         if (this.mc.thePlayer != null) {
            this.dimension = this.mc.thePlayer.dimension;
         }
      }

      this.nameInput.setFocused(true);
   }

   private void fillPlayerPosition() {
      if (this.mc.thePlayer != null) {
         this.xInput.setText(String.valueOf((long) Math.floor(this.mc.thePlayer.posX)));
         this.yInput.setText(String.valueOf((long) Math.floor(this.mc.thePlayer.posY)));
         this.zInput.setText(String.valueOf((long) Math.floor(this.mc.thePlayer.posZ)));
      }
   }

   @Override
   protected void onSubmit() {
      this.save();
   }

   @Override
   protected void onEscape() {
      this.mc.displayGuiScreen(this.parent);
   }

   private void save() {
      Waypoint result = this.buildWaypoint();
      if (result == null) {
         return;
      }

      if (this.editing == null) {
         WaypointsMod.WAYPOINTS.add(result);
      } else {
         this.editing.copyEditableFieldsFrom(result);
         WaypointsMod.WAYPOINTS.changed();
      }

      this.mc.displayGuiScreen(new WaypointListScreen());
   }

   private void copyShareCode() {
      Waypoint result = this.buildWaypoint();
      if (result != null) {
         WaypointsMod.WAYPOINTS.ensureContext(this.mc);
         WaypointListScreen.copyShareCode(result);
      }
   }

   /** Reads the form. Returns null (and shows an error) if the coordinates are not numbers. */
   private Waypoint buildWaypoint() {
      double x;
      double y;
      double z;
      try {
         x = parseCoordinate(this.xInput.getText());
         y = parseCoordinate(this.yInput.getText());
         z = parseCoordinate(this.zInput.getText());
      } catch (NumberFormatException e) {
         this.error = I18n.format("gui.waypoints.editor.invalidCoords");
         return null;
      }

      String name = this.nameInput.getText().trim();
      String group = this.groupInput.getText().trim();
      String owner = this.editing != null ? this.editing.owner : (this.mc.thePlayer != null ? this.mc.thePlayer.getName() : "");
      Waypoint waypoint = new Waypoint(
         name.isEmpty() ? Waypoint.DEFAULT_NAME : name,
         owner,
         x,
         y,
         z,
         this.dimension,
         group.isEmpty() ? Waypoint.DEFAULT_GROUP : group,
         this.color,
         this.editing != null && this.editing.shared
      );
      waypoint.showText = this.showText;
      waypoint.showDistance = this.showDistance;
      waypoint.directionalOnly = this.directionalOnly;
      this.error = "";
      return waypoint;
   }

   /** Accepts "12", "-3.5" and "12,5". */
   private static double parseCoordinate(String text) {
      return Double.parseDouble(text.trim().replace(',', '.'));
   }

   @Override
   protected void drawBackgroundLayer(int mouseX, int mouseY) {
      this.drawPanel(PANEL_X, PANEL_Y, PANEL_X + PANEL_W, PANEL_Y + PANEL_H, Theme.PANEL);
   }

   @Override
   protected void drawForegroundLayer(int mouseX, int mouseY) {
      this.drawText(I18n.format(this.editing == null ? "gui.waypoints.editor.create" : "gui.waypoints.editor.edit"), LEFT, PANEL_Y + 18, Theme.TEXT_TITLE);
      this.drawText(I18n.format("gui.waypoints.editor.name"), LEFT, ROW_NAME, Theme.TEXT_LABEL);
      this.drawText(I18n.format("gui.waypoints.editor.group"), RIGHT_COLUMN, ROW_NAME, Theme.TEXT_LABEL);
      this.drawText(I18n.format("gui.waypoints.editor.coords"), LEFT, ROW_COORDS, Theme.TEXT_LABEL);
      this.drawText(I18n.format("gui.waypoints.editor.dimension"), RIGHT_COLUMN, ROW_COORDS, Theme.TEXT_LABEL);
      this.drawText(I18n.format("gui.waypoints.editor.display"), LEFT, ROW_DISPLAY, Theme.TEXT_LABEL);
      this.drawText(I18n.format("gui.waypoints.editor.color"), RIGHT_COLUMN, ROW_DISPLAY, Theme.TEXT_LABEL);
      if (!this.error.isEmpty()) {
         this.drawText(this.error, LEFT, PANEL_Y + PANEL_H - 56, Theme.TEXT_ERROR);
      }
   }
}
