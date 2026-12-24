package com.waypoints.config;

import com.waypoints.config.ConfigOption.Choice;
import com.waypoints.config.ConfigOption.Section;
import com.waypoints.config.ConfigOption.Slider;
import com.waypoints.config.ConfigOption.Toggle;
import com.waypoints.config.ModConfig.AccentStyle;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Every setting shown in the Settings tab, in display order.
 * Ranges live here: change min/max/step to change what the slider allows.
 */
public final class ConfigOptions {
   public static final List<ConfigOption> ALL = Collections.unmodifiableList(Arrays.asList(
      // ---- Waypoint plate ----
      new Slider(Section.PLATE, "labelScale", 0.5F, 3.0F, 0.1F,
         c -> c.labelScale, (c, v) -> c.labelScale = v),
      new Slider(Section.PLATE, "labelPadding", 2, 24, 1,
         c -> (float) c.labelBoxPadding, (c, v) -> c.labelBoxPadding = Math.round(v)),
      new Slider(Section.PLATE, "labelOpacity", 0, 255, 1,
         c -> (float) c.labelBackgroundAlpha, (c, v) -> c.labelBackgroundAlpha = Math.round(v)),
      new Slider(Section.PLATE, "labelFadeDistance", 0, 40, 1,
         c -> (float) c.labelFadeDistance, (c, v) -> c.labelFadeDistance = Math.round(v)),
      new Slider(Section.PLATE, "labelNearOpacity", 15, 255, 1,
         c -> (float) c.labelNearAlpha, (c, v) -> c.labelNearAlpha = Math.round(v)),
      new Slider(Section.PLATE, "labelCornerRadius", 0, 10, 1,
         c -> (float) c.labelCornerRadius, (c, v) -> c.labelCornerRadius = Math.round(v)),
      new Choice<>(Section.PLATE, "accentStyle", AccentStyle.values(),
         c -> c.labelAccentStyle, (c, v) -> c.labelAccentStyle = v),
      new Toggle(Section.PLATE, "showOwnerHead",
         c -> c.labelShowOwnerHead, (c, v) -> c.labelShowOwnerHead = v),

      // ---- Menus ----
      new Slider(Section.MENU, "menuOpacity", 0, 255, 1,
         c -> (float) c.menuBackgroundAlpha, (c, v) -> c.menuBackgroundAlpha = Math.round(v)),
      new Slider(Section.MENU, "menuCornerRadius", 0, 16, 1,
         c -> (float) c.menuCornerRadius, (c, v) -> c.menuCornerRadius = Math.round(v)),
      new Slider(Section.MENU, "buttonCornerRadius", 0, 10, 1,
         c -> (float) c.buttonCornerRadius, (c, v) -> c.buttonCornerRadius = Math.round(v))
   ));

   private ConfigOptions() {
   }
}
