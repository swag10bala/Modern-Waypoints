package com.waypoints;

import com.waypoints.config.ModConfig;
import com.waypoints.input.KeyBindings;
import com.waypoints.render.WaypointRenderer;
import com.waypoints.share.ShareChatListener;
import com.waypoints.share.ShareCommand;
import com.waypoints.waypoint.WaypointStore;
import java.io.File;
import net.minecraft.client.Minecraft;

/**
 * Entry point. Everything the mod does is wired up here:
 *
 * <ul>
 *   <li>{@link WaypointStore}: the waypoints of the current server / world (one JSON file each)</li>
 *   <li>{@link ModConfig}: the visual settings (settings.json)</li>
 *   <li>{@link WaypointRenderer}: draws the floating plates in the world</li>
 *   <li>{@link KeyBindings}: N = new waypoint, M = waypoint list (changeable in Controls)</li>
 *   <li>{@link ShareChatListener}: turns share codes in chat into clickable messages</li>
 *   <li>{@link ShareCommand}: the client-only /waypointshared command behind those messages</li>
 * </ul>
 *
 * Fabric (Ornithe) version: there is no Forge event bus, so the mixins in
 * {@code com.waypoints.mixin} call the static hooks below from the vanilla code.
 */
public final class WaypointsMod {
   public static final String MOD_ID = "waypoints";
   public static final String MOD_NAME = "Modern Waypoints";
   public static final String VERSION = "1.2.0";

   public static final WaypointStore WAYPOINTS = new WaypointStore();
   public static final ModConfig CONFIG = new ModConfig();

   private static KeyBindings keys;
   private static WaypointRenderer renderer;
   private static ShareChatListener chat;

   private WaypointsMod() {
   }

   /** All files live in .minecraft/config/waypoints/. */
   public static File dataDir() {
      return new File(Minecraft.getMinecraft().mcDataDir, "config/" + MOD_ID);
   }

   /** Called once, at the end of Minecraft.startGame (game settings and textures are ready). */
   public static void init() {
      if (keys != null) {
         return;
      }

      Minecraft mc = Minecraft.getMinecraft();
      CONFIG.load(new File(dataDir(), "settings.json"));
      WAYPOINTS.load(mc);

      keys = new KeyBindings();
      keys.register();
      renderer = new WaypointRenderer();
      chat = new ShareChatListener();
   }

   /** End of every client tick (Forge: ClientTickEvent, phase END). */
   public static void onClientTick() {
      if (keys != null) {
         keys.onClientTick();
      }
   }

   /** World rendering, before the hand (Forge: RenderWorldLastEvent). */
   public static void onRenderWorld(float partialTicks) {
      if (renderer != null) {
         renderer.onRenderWorld(partialTicks);
      }
   }

   /** Incoming chat line (Forge: ClientChatReceivedEvent). Returns the message to show. */
   public static net.minecraft.util.IChatComponent onChat(net.minecraft.util.IChatComponent message) {
      return chat != null ? chat.onChat(message) : message;
   }
}
