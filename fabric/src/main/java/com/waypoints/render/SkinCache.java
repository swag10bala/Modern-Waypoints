package com.waypoints.render;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.util.ResourceLocation;

/**
 * Finds the skin texture of a player by name, for the heads on waypoint plates.
 * Results are cached for a few seconds instead of scanning the tab list every frame.
 */
final class SkinCache {
   private static final long REFRESH_MS = 5000L;

   private final Map<String, Entry> cache = new HashMap<>();

   ResourceLocation get(String playerName) {
      String key = playerName == null ? "" : playerName.toLowerCase();
      long now = System.currentTimeMillis();
      Entry entry = this.cache.get(key);
      if (entry == null || now - entry.time > REFRESH_MS) {
         entry = this.lookup(playerName, now);
         this.cache.put(key, entry);
      }

      return entry.skin;
   }

   private Entry lookup(String playerName, long now) {
      Minecraft mc = Minecraft.getMinecraft();
      if (playerName != null && mc.getNetHandler() != null) {
         for (NetworkPlayerInfo info : mc.getNetHandler().getPlayerInfoMap()) {
            if (playerName.equalsIgnoreCase(info.getGameProfile().getName())) {
               return new Entry(info.getLocationSkin(), now);
            }
         }
      }

      if (mc.thePlayer != null && mc.thePlayer.getName().equalsIgnoreCase(playerName)) {
         return new Entry(mc.thePlayer.getLocationSkin(), now);
      }

      // Not online: fall back to downloading by name (registers the texture once).
      String name = playerName == null ? "" : playerName;
      ResourceLocation skin = AbstractClientPlayer.getLocationSkin(name);
      AbstractClientPlayer.getDownloadImageSkin(skin, name);
      return new Entry(skin, now);
   }

   private static final class Entry {
      final ResourceLocation skin;
      final long time;

      Entry(ResourceLocation skin, long time) {
         this.skin = skin;
         this.time = time;
      }
   }
}
