package io.github.lucasaw2.radiantbeacons.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;

import java.lang.reflect.Field;

/** Small helpers shared by all GameTests. Coordinates are relative to the 15x12x15 arena. */
public final class TestKit {
    /** Where the beacon sits: room for a 5-layer pyramid (11x11 base) under it. */
    public static final BlockPos BEACON = new BlockPos(7, 6, 7);

    private static final Field LEVELS = field(BeaconBlockEntity.class, "levels");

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

    /** The pyramid level the beacon has measured (0 to 4 in vanilla). */
    public static int levels(GameTestHelper helper) {
        BeaconBlockEntity beacon = helper.getBlockEntity(BEACON, BeaconBlockEntity.class);
        try {
            return LEVELS.getInt(beacon);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }
}
