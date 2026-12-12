package com.example.togglesprint;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/**
 * Toggle Sprint bez menu. Jedyne ustawienie to bind w Opcje > Sterowanie > "Toggle Sprint".
 * Naciśnięcie binda włącza stały sprint (działa też po zatrzymaniu się - po ruszeniu od razu sprintujesz),
 * kolejne naciśnięcie go wyłącza.
 */
public class ToggleSprintMod implements ClientModInitializer {
    private static boolean active = false;
    private KeyBinding toggleKey;

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.togglesprint.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, "Toggle Sprint"));

        ClientTickEvents.START_CLIENT_TICK.register(mc -> {
            if (mc.player == null) {
                active = false;
                while (toggleKey.wasPressed()) { /* wyczyść zaległe naciśnięcia */ }
                return;
            }

            while (toggleKey.wasPressed()) {
                active = !active;
                if (!active) mc.options.sprintKey.setPressed(false);
                mc.player.sendMessage(
                        Text.literal("Sprint: " + (active ? "§aON" : "§cOFF")), true);
            }

            if (active && mc.currentScreen == null) {
                mc.options.sprintKey.setPressed(true);
            }
        });
    }
}
