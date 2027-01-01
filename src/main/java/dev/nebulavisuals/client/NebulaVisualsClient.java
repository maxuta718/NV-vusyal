package dev.nebulavisuals.client;

import dev.nebulavisuals.client.hud.NebulaHudRenderer;
import dev.nebulavisuals.client.rpc.NebulaDiscordRpc;
import net.fabricmc.api.ClientModInitializer;

public final class NebulaVisualsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        NebulaHudRenderer.register();
        NebulaDiscordRpc.init();
    }
}