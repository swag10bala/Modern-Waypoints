package com.waypoints.config;

import com.waypoints.util.JsonFiles;
import java.io.File;

/**
 * All user settings, saved to config/waypoints/settings.json.
 *
 * <p>To add a setting:
 * <ol>
 *   <li>add a public field here with its default value;</li>
 *   <li>add one line for it in {@link ConfigOptions} (that gives it a slider/toggle in the Settings tab,
 *       clamps it when loading and resets it with "Restore defaults");</li>
 *   <li>add its name to the lang files (assets/waypoints/lang).</li>
 * </ol>
 *
 * <p>Field names are the JSON keys, so renaming one resets that setting for existing users.
 */
public class ModConfig {
   // ---- Waypoint plate (the label floating in the world) ----
   public float labelScale = 1.0F;
   public int labelBoxPadding = 8;
   public int labelBackgroundAlpha = 170;
   /** Blocks away at which the plate starts turning see-through. 0 = never. */
   public int labelFadeDistance = 12;
   /** Opacity (0-255) of the whole plate when the player is right next to it. */
   public int labelNearAlpha = 64;
   /** 0 = square corners. */
   public int labelCornerRadius = 4;
   public AccentStyle labelAccentStyle = AccentStyle.LINE;
   public boolean labelShowOwnerHead = true;

   // ---- Menus ----
   public int menuBackgroundAlpha = 153;
   public int menuCornerRadius = 8;
   public int buttonCornerRadius = 4;

   private transient File file;

   public void load(File file) {
      this.file = file;
      ModConfig loaded = JsonFiles.read(file, ModConfig.class);
      if (loaded != null) {
         for (ConfigOption option : ConfigOptions.ALL) {
            option.copy(loaded, this);
         }
      }

      // Clamps old/hand-edited values and writes any new settings into the file.
      for (ConfigOption option : ConfigOptions.ALL) {
         option.sanitize(this);
      }

      this.save();
   }

   public void save() {
      if (this.file != null) {
         JsonFiles.write(this.file, this, ModConfig.class);
      }
   }

   public void resetToDefaults() {
      ModConfig defaults = new ModConfig();
      for (ConfigOption option : ConfigOptions.ALL) {
         option.copy(defaults, this);
      }

      this.save();
   }

   /** How the waypoint's color is shown on its plate. */
   public enum AccentStyle {
      LINE,
      OUTLINE,
      NONE
   }
}
