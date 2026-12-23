package dev.minerbot;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class MinerBotClient implements ClientModInitializer {
    private static MinerController controller;

    @Override
    public void onInitializeClient() {
        KeyBinding toggle = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.minerbot.toggle", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_CONTROL, KeyBinding.Category.MISC));
        KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.minerbot.menu", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_O, KeyBinding.Category.MISC));

        controller = new MinerController();
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggle.wasPressed()) controller.toggle(client);
            while (menu.wasPressed()) client.setScreen(new MinerBotScreen(controller));
            controller.tick(client);
        });
    }
}
