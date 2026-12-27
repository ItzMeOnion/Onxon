package dev.onxon.client;

import dev.onxon.client.config.OnxonConfig;
import dev.onxon.client.feature.Clicks;
import dev.onxon.client.gui.OnxonScreen;
import dev.onxon.client.hud.HudRenderer;
import dev.onxon.client.input.Keybinds;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;

public class OnxonClient implements ClientModInitializer {
    public static final String MOD_ID = "onxon-client";
    public static final String MOD_NAME = "ONXON CLIENT";

    private static OnxonConfig config;

    @Override
    public void onInitializeClient() {
        config = OnxonConfig.load();
        Keybinds.init();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            Clicks.tick(client);
            while (Keybinds.OPEN_MENU.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new OnxonScreen(null));
                }
            }
        });

        // VERIFY for 1.21.11: HudRenderCallback may be superseded by HudElementRegistry.
        HudRenderCallback.EVENT.register((context, tickCounter) -> HudRenderer.render(context));
    }

    /** Loaded once at startup. Only read or modify on the client thread. */
    public static OnxonConfig config() {
        return config;
    }

    public static MinecraftClient mc() {
        return MinecraftClient.getInstance();
    }
}
