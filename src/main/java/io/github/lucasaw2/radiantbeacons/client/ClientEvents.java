package io.github.lucasaw2.radiantbeacons.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Minecraft;

/** Fabric hooks of the client (the NeoForge version has the same two hooks with NeoForge events). */
public final class ClientEvents {
    private ClientEvents() {
    }

    static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(RangePreview::tick);
        WorldRenderEvents.AFTER_ENTITIES.register(context -> RangePreview.render(
                context.camera(), context.matrixStack(), Minecraft.getInstance().renderBuffers().bufferSource()));
    }
}
