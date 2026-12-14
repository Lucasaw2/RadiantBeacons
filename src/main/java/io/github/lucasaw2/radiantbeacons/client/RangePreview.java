package io.github.lucasaw2.radiantbeacons.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.lucasaw2.radiantbeacons.beacon.BeaconInfo;
import io.github.lucasaw2.radiantbeacons.config.ModConfigs;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.Shapes;
import org.jspecify.annotations.Nullable;

/**
 * Range preview: look at a beacon and its zone appears as a frame in the world (cyan, green when the area effects
 * work), plus a line at your feet showing where the border is, and its level and range above the hotbar.
 * The frame stays 5 seconds after you look away, so you can turn around and find the border.
 */
public final class RangePreview {
    private static final int SHOW_TICKS = 100;
    private static final int COLOR = 0xFF55FFFF;
    private static final int AREA_COLOR = 0xFF55FF55;

    private static @Nullable BeaconInfo shown;
    private static int ticksLeft;
    private static int messageCooldown;

    private RangePreview() {
    }

    /** The beacon whose range is shown now, or null. */
    public static @Nullable BeaconInfo shown() {
        return ticksLeft > 0 ? shown : null;
    }

    /** Called every client tick. */
    public static void tick(Minecraft mc) {
        if (ticksLeft > 0) {
            ticksLeft--;
        }
        if (messageCooldown > 0) {
            messageCooldown--;
        }
        if (mc.level == null || mc.player == null || !ModConfigs.rangePreview()) {
            ticksLeft = 0;
            return;
        }
        HitResult hit = mc.hitResult;
        if (!(hit instanceof BlockHitResult blockHit) || hit.getType() != HitResult.Type.BLOCK) {
            return;
        }
        BlockPos pos = blockHit.getBlockPos();
        if (!mc.level.getBlockState(pos).is(Blocks.BEACON)) {
            return;
        }
        BeaconInfo info = BeaconInfo.of(mc.level, pos);
        if (info == null || info.levels() <= 0) {
            return;
        }
        boolean changed = shown == null || !shown.equals(info);
        shown = info;
        ticksLeft = SHOW_TICKS;
        if (changed || messageCooldown == 0) {
            messageCooldown = 40;
            mc.gui.setOverlayMessage(message(info), false);
        }
    }

    public static Component message(BeaconInfo info) {
        Component text = Component.translatable("radiantbeacons.preview.range", info.levels(), (int) Math.round(info.range()));
        if (info.areaEffects()) {
            text = text.copy().append(" · ").append(Component.translatable("radiantbeacons.preview.area").withStyle(ChatFormatting.GREEN));
        }
        return text;
    }

    /** Called while the world is drawn. */
    public static void render(Camera camera, PoseStack poseStack, SubmitNodeCollector collector) {
        BeaconInfo info = shown();
        Minecraft mc = Minecraft.getInstance();
        if (info == null || mc.player == null) {
            return;
        }
        int color = info.areaEffects() ? AREA_COLOR : COLOR;
        // The zone goes up to the sky: the frame stops at the same height above the beacon as below it
        AABB area = info.area();
        AABB frame = new AABB(area.minX, area.minY, area.minZ, area.maxX, info.pos().getY() + 1 + info.range(), area.maxZ);
        // A flat ring at the player's feet, so the border is easy to see on the ground
        double feet = Math.floor(mc.player.getY()) + 0.05;
        AABB ring = new AABB(area.minX, feet, area.minZ, area.maxX, feet + 0.05, area.maxZ);

        poseStack.pushPose();
        poseStack.translate(-camera.position().x(), -camera.position().y(), -camera.position().z());
        lines(collector, poseStack, frame, color);
        lines(collector, poseStack, ring, color);
        poseStack.popPose();
    }

    /** The edges of a box, as 3-pixel lines. */
    private static void lines(SubmitNodeCollector collector, PoseStack poseStack, AABB box, int color) {
        collector.submitCustomGeometry(poseStack, RenderTypes.lines(), (pose, consumer) -> {
            PoseStack stack = new PoseStack();
            stack.last().set(pose);
            ShapeRenderer.renderShape(stack, consumer, Shapes.create(box), 0, 0, 0, color, 3f);
        });
    }
}
