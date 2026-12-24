package com.waypoints;

import com.waypoints.config.ModConfig;
import com.waypoints.input.KeyBindings;
import com.waypoints.render.WaypointRenderer;
import com.waypoints.share.ShareChatListener;
import com.waypoints.share.ShareCommand;
import com.waypoints.waypoint.WaypointStore;
import java.io.File;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

/**
 * Entry point. Everything the mod does is wired up here:
 *
 * <ul>
 *   <li>{@link WaypointStore}: the waypoints of the current server / world (one JSON file each)</li>
 *   <li>{@link ModConfig}: the visual settings (settings.json)</li>
 *   <li>{@link WaypointRenderer}: draws the floating plates in the world</li>
 *   <li>{@link KeyBindings}: N = new waypoint, M = waypoint list (changeable in Controls)</li>
 *   <li>{@link ShareChatListener}: turns share codes in chat into clickable messages</li>
 * </ul>
 */
@Mod(modid = WaypointsMod.MOD_ID, name = WaypointsMod.MOD_NAME, version = WaypointsMod.VERSION, clientSideOnly = true, useMetadata = true)
public class WaypointsMod {
   /** Internal id, also the config folder name. Changing it would lose existing players' waypoints. */
   public static final String MOD_ID = "waypoints";
   public static final String MOD_NAME = "Modern Waypoints";
   public static final String VERSION = "1.2.0";

   public static final WaypointStore WAYPOINTS = new WaypointStore();
   public static final ModConfig CONFIG = new ModConfig();

   /** All files live in .minecraft/config/waypoints/. */
   public static File dataDir() {
      return new File(Minecraft.getMinecraft().mcDataDir, "config/" + MOD_ID);
   }

   @EventHandler
   public void preInit(FMLPreInitializationEvent event) {
      CONFIG.load(new File(dataDir(), "settings.json"));
      WAYPOINTS.load(Minecraft.getMinecraft());
   }

   @EventHandler
   public void init(FMLInitializationEvent event) {
      KeyBindings keys = new KeyBindings();
      keys.register();

      MinecraftForge.EVENT_BUS.register(new WaypointRenderer());
      MinecraftForge.EVENT_BUS.register(new ShareChatListener());
      FMLCommonHandler.instance().bus().register(keys);
      ClientCommandHandler.instance.registerCommand(new ShareCommand());
   }
}
