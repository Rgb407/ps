package dev.rgb407.liquidglass.client;

import dev.rgb407.liquidglass.gui.ClickGuiScreen;
import dev.rgb407.liquidglass.module.ModuleManager;
import dev.rgb407.liquidglass.module.impl.NoHurtCamModule;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class LiquidGlassClient implements ClientModInitializer {
    public static final String MOD_ID = "liquidglass";

    private static KeyBinding openClickGuiKey;

    @Override
    public void onInitializeClient() {
        ModuleManager.register(new NoHurtCamModule());

        openClickGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.liquidglass.open_gui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "key.category.liquidglass"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openClickGuiKey.wasPressed()) {
                if (client.currentScreen instanceof ClickGuiScreen) {
                    client.setScreen(null);
                } else if (client.currentScreen == null) {
                    client.setScreen(new ClickGuiScreen());
                }
            }
        });
    }
}
