package com.example.pvpclient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class PvpClient implements ClientModInitializer {
    public static final String MOD_ID = "pvpclient";
    public static boolean hudEnabled = true;

    private static KeyBinding menuKey;
    private static KeyBinding toggleKey;
    private static boolean menuKeyWasDown;

    @Override
    public void onInitializeClient() {
        Config.load();

        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of(MOD_ID, "general"));
        // Right Shift opens the purple module menu
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.pvpclient.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
        // optional quick on/off for the whole HUD (unbound by default)
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.pvpclient.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.wasPressed()) {
                hudEnabled = !hudEnabled;
                Config.save();
            }
            while (menuKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new ConfigScreen(null));
            }

            // Pressing the menu key again while the menu is open closes it.
            // Keybindings don't fire inside screens, so poll the key directly.
            int code = KeyBindingHelper.getBoundKeyOf(menuKey).getCode();
            boolean down = code != GLFW.GLFW_KEY_UNKNOWN
                    && GLFW.glfwGetKey(client.getWindow().getHandle(), code) == GLFW.GLFW_PRESS;
            if (down && !menuKeyWasDown && client.currentScreen instanceof ConfigScreen s) {
                s.close();
            }
            menuKeyWasDown = down;
        });

        HudElementRegistry.attachElementAfter(
                VanillaHudElements.MISC_OVERLAYS,
                Identifier.of(MOD_ID, "hud"),
                Hud::render
        );
    }
}
