package com.waypoints.waypoint;

/** Colors offered in the waypoint editor. Add or change entries here (RGB hex). */
public final class WaypointColors {
   public static final int[] PALETTE = {
      0xFF5AA5, // pink (default)
      0xFF6B6B, // red
      0xFFA24C, // orange
      0xFFE05A, // yellow
      0x55FF7A, // green
      0x4FE3D0, // teal
      0x5AC8FF, // blue
      0x9B7BFF, // purple
      0xFFFFFF  // white
   };

   public static final int DEFAULT = PALETTE[0];

   private WaypointColors() {
   }
}
