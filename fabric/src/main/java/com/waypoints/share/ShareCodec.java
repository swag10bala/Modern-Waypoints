package com.waypoints.share;

import com.waypoints.WaypointsMod;
import com.waypoints.waypoint.Waypoint;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Turns a waypoint into a chat message and back.
 *
 * <p>Format: {@code (Owner) Name, [wp;x;y;z;dimension;color;flags;serverCode]}
 * <br>flags: 1 = show name, 4 = show distance, 8 = only when looking at it.
 * <br>serverCode identifies the server/world, so a code is only accepted where it was made.
 *
 * <p>The older format {@code x.y.z.dimension.color.flags.serverCode.w} is still read.
 */
public final class ShareCodec {
   private static final Pattern SHARE_PATTERN = Pattern.compile(
      "\\[wp;(-?\\d+);(-?\\d+);(-?\\d+);(-?\\d+);(\\d+);(\\d+);(\\d+)\\]"
   );
   private static final Pattern LEGACY_SHARE_PATTERN = Pattern.compile(
      "(-?\\d+)\\.(-?\\d+)\\.(-?\\d+)\\.(-?\\d+)\\.(\\d+)\\.(\\d+)\\.(\\d+)\\.w"
   );
   private static final Pattern OWNER_PATTERN = Pattern.compile("\\(([^)]+)\\)");

   private static final int FLAG_SHOW_TEXT = 1;
   private static final int FLAG_SHOW_DISTANCE = 4;
   private static final int FLAG_DIRECTIONAL_ONLY = 8;

   private ShareCodec() {
   }

   public static String createMessage(Waypoint waypoint) {
      return "(" + clean(waypoint.owner, "Unknown") + ") " + clean(waypoint.name, Waypoint.DEFAULT_NAME) + ", [wp;" + encode(waypoint) + "]";
   }

   private static String encode(Waypoint waypoint) {
      int flags = 0;
      if (waypoint.showText) {
         flags |= FLAG_SHOW_TEXT;
      }

      if (waypoint.showDistance) {
         flags |= FLAG_SHOW_DISTANCE;
      }

      if (waypoint.directionalOnly) {
         flags |= FLAG_DIRECTIONAL_ONLY;
      }

      return waypoint.blockX() + ";" + waypoint.blockY() + ";" + waypoint.blockZ() + ";" + waypoint.dimension + ";"
         + (waypoint.color & 0xFFFFFF) + ";" + flags + ";" + WaypointsMod.WAYPOINTS.getActiveContextCode();
   }

   /** Returns the shared waypoint in a chat message, or null if there is none (or it is from another server). */
   public static Waypoint tryParse(String message) {
      Waypoint waypoint = parseWith(SHARE_PATTERN, message);
      return waypoint != null ? waypoint : parseWith(LEGACY_SHARE_PATTERN, message);
   }

   private static Waypoint parseWith(Pattern pattern, String message) {
      Matcher matcher = pattern.matcher(message);
      if (!matcher.find()) {
         return null;
      }

      try {
         int contextCode = Integer.parseInt(matcher.group(7));
         if (contextCode != WaypointsMod.WAYPOINTS.getActiveContextCode()) {
            return null;
         }

         String[] ownerAndName = extractOwnerAndName(message.substring(0, matcher.start()));
         int flags = Integer.parseInt(matcher.group(6));
         Waypoint waypoint = new Waypoint(
            ownerAndName[1],
            ownerAndName[0],
            Double.parseDouble(matcher.group(1)),
            Double.parseDouble(matcher.group(2)),
            Double.parseDouble(matcher.group(3)),
            Integer.parseInt(matcher.group(4)),
            Waypoint.SHARED_GROUP,
            Integer.parseInt(matcher.group(5)) & 0xFFFFFF,
            true
         );
         waypoint.showText = (flags & FLAG_SHOW_TEXT) != 0;
         waypoint.showDistance = (flags & FLAG_SHOW_DISTANCE) != 0;
         waypoint.directionalOnly = (flags & FLAG_DIRECTIONAL_ONLY) != 0;
         return waypoint;
      } catch (NumberFormatException ignored) {
         return null;
      }
   }

   /**
    * The text before the code looks like "&lt;Steve&gt; (Steve) Base, " depending on the server's chat format.
    * The last "(...)" is the owner; whatever follows it is the waypoint name.
    */
   private static String[] extractOwnerAndName(String prefix) {
      prefix = prefix.trim();
      Matcher matcher = OWNER_PATTERN.matcher(prefix);
      String owner = "Unknown";
      int ownerEnd = -1;
      while (matcher.find()) {
         owner = clean(matcher.group(1), "Unknown");
         ownerEnd = matcher.end();
      }

      String name = ownerEnd >= 0 ? prefix.substring(ownerEnd) : prefix;
      name = name.replaceAll("^[\\s,:>\\-]+", "").replaceAll("[\\s,:>\\-]+$", "");
      return new String[] {owner, clean(name, Waypoint.DEFAULT_NAME)};
   }

   /** Removes the characters the format uses as separators. */
   private static String clean(String value, String fallback) {
      if (value == null) {
         return fallback;
      }

      String cleaned = value.replace("(", "").replace(")", "").replace(",", "").trim();
      return cleaned.isEmpty() ? fallback : cleaned;
   }
}
