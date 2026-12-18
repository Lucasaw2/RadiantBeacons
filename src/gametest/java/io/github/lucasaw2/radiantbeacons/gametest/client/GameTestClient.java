package io.github.lucasaw2.radiantbeacons.gametest.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

/** Client start-up of the test mod: runs the client auto test or the showcase when their run asks for it. */
public final class GameTestClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(minecraft -> {
            ClientAutoTest.onTick();
            ShowcaseRecorder.onTick();
        });
    }
}
