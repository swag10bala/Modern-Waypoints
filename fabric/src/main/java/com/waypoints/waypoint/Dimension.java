package com.waypoints.waypoint;

import net.minecraft.client.resources.I18n;

/** Vanilla dimension ids and their display names. */
public final class Dimension {
   public static final int OVERWORLD = 0;
   public static final int NETHER = -1;
   public static final int END = 1;

   /** Order used when clicking the dimension button. */
   private static final int[] CYCLE = {OVERWORLD, NETHER, END};

   private Dimension() {
   }

   public static String displayName(int dimension) {
      switch (dimension) {
         case NETHER:
            return I18n.format("dimension.waypoints.nether");
         case END:
            return I18n.format("dimension.waypoints.end");
         case OVERWORLD:
            return I18n.format("dimension.waypoints.overworld");
         default:
            return I18n.format("dimension.waypoints.other", dimension);
      }
   }

   public static int next(int dimension) {
      for (int i = 0; i < CYCLE.length; i++) {
         if (CYCLE[i] == dimension) {
            return CYCLE[(i + 1) % CYCLE.length];
         }
      }

      return OVERWORLD;
   }
}
