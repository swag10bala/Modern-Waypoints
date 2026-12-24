package com.waypoints.waypoint;

/**
 * One saved waypoint. The field names are the JSON keys in the save files,
 * so renaming a field breaks existing saves.
 */
public class Waypoint {
   public static final String DEFAULT_NAME = "Waypoint";
   public static final String DEFAULT_GROUP = "Default";
   public static final String SHARED_GROUP = "Shared";

   public String name;
   /** Player who created it; their head is shown on the plate. */
   public String owner;
   public double x;
   public double y;
   public double z;
   /** 0 = Overworld, -1 = Nether, 1 = End. See {@link Dimension}. */
   public int dimension;
   public String group;
   /** RGB without alpha, e.g. 0xFF5AA5. */
   public int color;
   public boolean showText = true;
   public boolean showDistance = true;
   /** Only show the plate while the player is roughly looking at it. */
   public boolean directionalOnly = false;
   /** Received from another player through chat. */
   public boolean shared;
   /** Boxed so files written before this field existed load as visible (null). */
   public Boolean visible = true;

   /** Used by Gson. */
   public Waypoint() {
   }

   public Waypoint(String name, String owner, double x, double y, double z, int dimension, String group, int color, boolean shared) {
      this.name = name;
      this.owner = owner;
      this.x = x;
      this.y = y;
      this.z = z;
      this.dimension = dimension;
      this.group = group;
      this.color = color;
      this.shared = shared;
   }

   public boolean isVisible() {
      return this.visible == null || this.visible;
   }

   public void setVisible(boolean visible) {
      this.visible = visible;
   }

   public long blockX() {
      return Math.round(this.x);
   }

   public long blockY() {
      return Math.round(this.y);
   }

   public long blockZ() {
      return Math.round(this.z);
   }

   public String coordinatesText() {
      return this.blockX() + ", " + this.blockY() + ", " + this.blockZ();
   }

   /** Copies everything the editor can change from {@code other} into this waypoint. */
   public void copyEditableFieldsFrom(Waypoint other) {
      this.name = other.name;
      this.x = other.x;
      this.y = other.y;
      this.z = other.z;
      this.dimension = other.dimension;
      this.group = other.group;
      this.color = other.color;
      this.showText = other.showText;
      this.showDistance = other.showDistance;
      this.directionalOnly = other.directionalOnly;
   }
}
