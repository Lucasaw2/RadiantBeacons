package io.github.lucasaw2.radiantbeacons.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;

/** Fabric hooks of the client (the NeoForge version has the same two hooks with NeoForge events). */
public final class ClientEvents {
    private ClientEvents() {
    }

    static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(RangePreview::tick);
        LevelRenderEvents.COLLECT_SUBMITS.register(context -> RangePreview.render(
                Minecraft.getInstance().gameRenderer.getMainCamera(), context.poseStack(), context.submitNodeCollector()));
    }
}
