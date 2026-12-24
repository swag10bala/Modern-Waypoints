package com.waypoints.input;

import com.waypoints.WaypointsMod;
import com.waypoints.gui.screen.WaypointEditorScreen;
import com.waypoints.gui.screen.WaypointListScreen;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;

/** The mod's keys. Defaults are below; players can change them in Options > Controls. */
public class KeyBindings {
   private static final String CATEGORY = "key.categories.waypoints";

   private final KeyBinding createWaypoint = new KeyBinding("key.waypoints.create", Keyboard.KEY_N, CATEGORY);
   private final KeyBinding openList = new KeyBinding("key.waypoints.list", Keyboard.KEY_M, CATEGORY);

   /** Adds the keys to Options > Controls and reloads options.txt so saved keys are applied. */
   public void register() {
      GameSettings settings = Minecraft.getMinecraft().gameSettings;
      KeyBinding[] current = settings.keyBindings;
      KeyBinding[] extended = Arrays.copyOf(current, current.length + 2);
      extended[current.length] = this.createWaypoint;
      extended[current.length + 1] = this.openList;
      settings.keyBindings = extended;
      settings.loadOptions();
   }

   public void onClientTick() {
      Minecraft mc = Minecraft.getMinecraft();
      if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) {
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
