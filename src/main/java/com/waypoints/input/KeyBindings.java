package com.waypoints.input;

import com.waypoints.WaypointsMod;
import com.waypoints.gui.screen.WaypointEditorScreen;
import com.waypoints.gui.screen.WaypointListScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

/** The mod's keys. Defaults are below; players can change them in Options > Controls. */
public class KeyBindings {
   private static final String CATEGORY = "key.categories.waypoints";

   private final KeyBinding createWaypoint = new KeyBinding("key.waypoints.create", Keyboard.KEY_N, CATEGORY);
   private final KeyBinding openList = new KeyBinding("key.waypoints.list", Keyboard.KEY_M, CATEGORY);

   public void register() {
      ClientRegistry.registerKeyBinding(this.createWaypoint);
      ClientRegistry.registerKeyBinding(this.openList);
   }

   @SubscribeEvent
   public void onClientTick(TickEvent.ClientTickEvent event) {
      Minecraft mc = Minecraft.getMinecraft();
      if (event.phase != TickEvent.Phase.END || mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) {
         return;
      }

      WaypointsMod.WAYPOINTS.ensureContext(mc);
      if (this.createWaypoint.isPressed()) {
         mc.displayGuiScreen(new WaypointEditorScreen(null, null));
      }

      if (this.openList.isPressed()) {
         mc.displayGuiScreen(new WaypointListScreen());
      }
   }
}
