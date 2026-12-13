package io.github.lucasaw2.radiantbeacons.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.phys.Vec3;

import java.lang.reflect.Field;

/** Small helpers shared by all GameTests. Coordinates are relative to the 15x12x15 arena. */
public final class TestKit {
    /** Where the beacon sits: room for a 5-layer pyramid (11x11 base) under it. */
    public static final BlockPos BEACON = new BlockPos(7, 6, 7);

    private static final Field LEVELS = field(BeaconBlockEntity.class, "levels");
    private static final Field PRIMARY = field(BeaconBlockEntity.class, "primaryPower");

    private TestKit() {
    }

    static Field field(Class<?> owner, String name) {
        try {
            Field field = owner.getDeclaredField(name);
            field.setAccessible(true);
            return field;
        } catch (NoSuchFieldException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Builds a pyramid of `layers` layers of `block` under BEACON and places the beacon. */
    public static void pyramid(GameTestHelper helper, int layers, Block block) {
        for (int layer = 1; layer <= layers; layer++) {
            for (int x = -layer; x <= layer; x++) {
                for (int z = -layer; z <= layer; z++) {
                    helper.setBlock(BEACON.offset(x, -layer, z), block);
                }
            }
        }
        helper.setBlock(BEACON, Blocks.BEACON);
    }

    /** Chooses the beacon's primary effect, like a player would in the beacon menu. */
    public static void setPrimary(GameTestHelper helper, Holder<MobEffect> effect) {
        try {
            PRIMARY.set(helper.getBlockEntity(BEACON, BeaconBlockEntity.class), effect);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    /** The pyramid level the beacon has measured (0 to 4 in vanilla). */
    public static int levels(GameTestHelper helper) {
        BeaconBlockEntity beacon = helper.getBlockEntity(BEACON, BeaconBlockEntity.class);
        try {
            return LEVELS.getInt(beacon);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    /** A test player really added to the world (so the beacon finds it), standing at a position of the arena. */
    @SuppressWarnings("removal")
    public static ServerPlayer playerAt(GameTestHelper helper, BlockPos relative) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        Vec3 pos = Vec3.atBottomCenterOf(helper.absolutePos(relative));
        player.teleportTo(pos.x, pos.y, pos.z);
        return player;
    }

    /** Takes a test player out of the world again. */
    public static void remove(GameTestHelper helper, ServerPlayer player) {
        helper.getLevel().getServer().getPlayerList().remove(player);
    }

    public static void check(GameTestHelper helper, boolean ok, String message) {
        if (!ok) {
            throw helper.assertionException(Component.literal(message));
        }
    }

    public static void near(GameTestHelper helper, double expected, double actual, String what) {
        check(helper, Math.abs(expected - actual) < 1e-6, what + ": expected " + expected + ", got " + actual);
    }
}
