package com.waypoints.util;

import com.waypoints.WaypointsMod;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class Log {
   private static final Logger LOGGER = LogManager.getLogger(WaypointsMod.MOD_NAME);

   private Log() {
   }

   public static void error(String message, Throwable error) {
      LOGGER.error(message, error);
   }
}
