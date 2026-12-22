package io.github.lucasaw2.radiantbeacons.client;

import io.github.lucasaw2.radiantbeacons.RadiantBeacons;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/** NeoForge hooks of the client (a Fabric version only needs to rewrite this class). */
@EventBusSubscriber(modid = RadiantBeacons.MOD_ID, value = Dist.CLIENT)
public final class ClientEvents {
    private ClientEvents() {
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        RangePreview.tick(Minecraft.getInstance());
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
            RangePreview.render(event.getCamera(), event.getPoseStack(), Minecraft.getInstance().renderBuffers().bufferSource());
        }
    }
}
