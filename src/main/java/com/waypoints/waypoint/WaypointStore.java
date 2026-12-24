package com.waypoints.waypoint;

import com.google.gson.reflect.TypeToken;
import com.waypoints.WaypointsMod;
import com.waypoints.util.JsonFiles;
import java.io.File;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;

/**
 * Holds the waypoints of the server or singleplayer world you are in.
 * Each server/world has its own file: config/waypoints/server_&lt;ip&gt;.json, world_&lt;folder&gt;.json or global.json.
 * Call {@link #save()} (or {@link #changed()}) after editing a waypoint directly.
 */
public class WaypointStore {
   private static final Type WAYPOINT_LIST = new TypeToken<List<Waypoint>>() {}.getType();

   private final List<Waypoint> waypoints = new ArrayList<>();
   private File file;
   private String activeContext = "";

   public void load(Minecraft minecraft) {
      this.activeContext = resolveContext(minecraft);
      this.file = new File(WaypointsMod.dataDir(), sanitize(this.activeContext) + ".json");
      this.waypoints.clear();

      List<Waypoint> loaded = JsonFiles.read(this.file, WAYPOINT_LIST);
      if (loaded != null) {
         for (Waypoint waypoint : loaded) {
            if (waypoint != null) {
               this.waypoints.add(waypoint);
            }
         }
      } else if (!this.file.exists()) {
         this.save();
      }
   }

   /** Reloads if the player switched server or world since the last call. Cheap to call often. */
   public void ensureContext(Minecraft minecraft) {
      if (!resolveContext(minecraft).equals(this.activeContext)) {
         this.load(minecraft);
      }
   }

   public void save() {
      if (this.file != null) {
         JsonFiles.write(this.file, this.waypoints, WAYPOINT_LIST);
      }
   }

   /** Alias of {@link #save()} that reads better after editing a waypoint in place. */
   public void changed() {
      this.save();
   }

   public List<Waypoint> all() {
      return Collections.unmodifiableList(this.waypoints);
   }

   public int size() {
      return this.waypoints.size();
   }

   public void add(Waypoint waypoint) {
      this.waypoints.add(waypoint);
      this.save();
   }

   public void remove(Waypoint waypoint) {
      this.waypoints.remove(waypoint);
      this.save();
   }

   public void setAllVisible(boolean visible) {
      for (Waypoint waypoint : this.waypoints) {
         waypoint.setVisible(visible);
      }

      this.save();
   }

   public boolean hasVisibleWaypoints() {
      for (Waypoint waypoint : this.waypoints) {
         if (waypoint.isVisible()) {
            return true;
         }
      }

      return false;
   }

   /** True if a shared waypoint from the same owner already exists at the same block. */
   public boolean containsShared(Waypoint candidate) {
      for (Waypoint existing : this.waypoints) {
         if (existing.shared
            && existing.owner != null
            && existing.owner.equalsIgnoreCase(candidate.owner)
            && existing.blockX() == candidate.blockX()
            && existing.blockY() == candidate.blockY()
            && existing.blockZ() == candidate.blockZ()
            && existing.dimension == candidate.dimension) {
            return true;
         }
      }

      return false;
   }

   /** Identifies the current server/world in share codes, so codes from another server are ignored. */
   public int getActiveContextCode() {
      return Math.abs(this.activeContext.hashCode());
   }

   private static String resolveContext(Minecraft minecraft) {
      if (minecraft == null) {
         return "global";
      }

      try {
         ServerData server = minecraft.getCurrentServerData();
         if (server != null && server.serverIP != null && !server.serverIP.trim().isEmpty()) {
            return "server_" + server.serverIP.trim().toLowerCase();
         }

         if (minecraft.isSingleplayer() && minecraft.getIntegratedServer() != null) {
            return "world_" + minecraft.getIntegratedServer().getFolderName();
         }
      } catch (Exception ignored) {
      }

      return "global";
   }

   private static String sanitize(String value) {
      return value.replaceAll("[^a-zA-Z0-9._-]", "_");
   }
}
