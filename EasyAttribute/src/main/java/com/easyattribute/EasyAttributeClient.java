package com.easyattribute;

import com.easyattribute.config.EasyAttributeConfig;
import com.easyattribute.gui.EasyAttributeScreen;
import com.easyattribute.logic.HotbarSwapper;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EasyAttributeClient implements ClientModInitializer {
    public static final String MOD_ID = "easyattribute";
    public static final Logger LOGGER = LoggerFactory.getLogger("EasyAttribute");

    private static KeyBinding openMenuKey;
    private static boolean openMenuRequested;

    @Override
    public void onInitializeClient() {
        EasyAttributeConfig.load();

        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.easyattribute.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_U,
                "key.categories.easyattribute"));

        ClientTickEvents.END_CLIENT_TICK.register(EasyAttributeClient::onTick);

        // /easyattribute (client-side command, never sent to the server) also opens the menu.
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("easyattribute").executes(ctx -> {
                    openMenuRequested = true;
                    return 1;
                })));
    }

    private static void onTick(MinecraftClient client) {
        while (openMenuKey.wasPressed()) {
            openMenuRequested = true;
        }
        if (openMenuRequested && client.currentScreen == null) {
            openMenuRequested = false;
            HotbarSwapper.resetState();
            client.setScreen(new EasyAttributeScreen(null));
        }
        HotbarSwapper.tick(client);
    }
}
