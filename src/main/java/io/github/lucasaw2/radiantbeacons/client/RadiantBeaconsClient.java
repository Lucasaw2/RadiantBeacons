package io.github.lucasaw2.radiantbeacons.client;

import net.fabricmc.api.ClientModInitializer;

/** Client-only start-up: the range preview hooks. */
public final class RadiantBeaconsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientEvents.register();
    }
}
