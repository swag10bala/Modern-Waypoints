package com.waypoints.gui;

/**
 * Every color used by the mod, in one place. Values are 0xAARRGGBB (or 0xRRGGBB where the alpha
 * comes from a setting). Change them here to restyle everything.
 */
public final class Theme {
   // ---- Panels (alpha comes from the "Menu opacity" setting) ----
   public static final int PANEL = 0x101219;
   public static final int SIDEBAR = 0x171A23;
   public static final int ROW = 0x66232633;
   public static final int ROW_HOVER = 0x88303446;

   // ---- Text ----
   public static final int TEXT_TITLE = 0xF0F0F0;
   public static final int TEXT = 0xCFD1DB;
   public static final int TEXT_LABEL = 0xC7C9D1;
   public static final int TEXT_MUTED = 0x9A9CA6;
   public static final int TEXT_ERROR = 0xFF6B6B;

   // ---- Buttons: background, hovered background, text ----
   public static final int BUTTON = 0xFF252732;
   public static final int BUTTON_HOVER = 0xFF323545;
   public static final int BUTTON_TEXT = 0xD5D6DF;
   public static final int PRIMARY = 0xFF0C6C2D;
   public static final int PRIMARY_HOVER = 0xFF118238;
   public static final int PRIMARY_TEXT = 0x4CFF7C;
   public static final int DANGER = 0xFF6B1F25;
   public static final int DANGER_HOVER = 0xFF85262E;
   public static final int DANGER_TEXT = 0xFFB3B8;

   // ---- Inputs ----
   public static final int FIELD = 0xFF252732;
   public static final int FIELD_FOCUSED = 0xFF2E3140;
   public static final int FIELD_BORDER_FOCUSED = 0xFF5AC8FF;
   public static final int CHECKBOX_ON = 0xFF0C6C2D;
   public static final int SLIDER_TRACK = 0xFF252732;
   public static final int SLIDER_FILL = 0xFF0C6C2D;
   public static final int SLIDER_KNOB = 0xFFD5D7DF;
   public static final int SELECTION = 0xFFFFFFFF;

   // ---- Waypoint plate in the world ----
   public static final int PLATE_BACKGROUND = 0x101219;
   public static final int PLATE_TEXT = 0xFFFFFF;
   public static final int SHARED_MARK = 0x55FF7A;

   private Theme() {
   }

   /** Combines an RGB color with an alpha of 0-255. */
   public static int withAlpha(int rgb, int alpha) {
      return (Math.max(0, Math.min(255, alpha)) << 24) | (rgb & 0xFFFFFF);
   }
}
