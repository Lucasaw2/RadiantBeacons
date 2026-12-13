package io.github.lucasaw2.radiantbeacons.gametest;

import io.github.lucasaw2.radiantbeacons.beacon.BeaconBonuses;
import io.github.lucasaw2.radiantbeacons.beacon.BeaconLevels;
import io.github.lucasaw2.radiantbeacons.beacon.PyramidScan;
import io.github.lucasaw2.radiantbeacons.beacon.RadiantEffects;
import io.github.lucasaw2.radiantbeacons.config.ModConfigs;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;

import java.lang.reflect.Method;

import static io.github.lucasaw2.radiantbeacons.gametest.TestKit.*;

/** The 5th pyramid layer (11x11): level 5, 60 blocks of range, area effects, and its config switch. */
public final class FifthLayerTests {
    static void init() {
        GameTests.add("five_layers_give_level_5", FifthLayerTests::levelFive);
        GameTests.add("level_5_reaches_60_blocks", FifthLayerTests::range);
        GameTests.add("disabled_fifth_layer_stops_at_level_4", FifthLayerTests::disabled);
    }

    /** A real beacon on 5 layers of emerald: level 5, and its effect lasts 19 s (level 4: 17 s). */
    private static void levelFive(GameTestHelper helper) {
        pyramid(helper, 5, Blocks.EMERALD_BLOCK);
        setPrimary(helper, MobEffects.JUMP_BOOST);
        ServerPlayer player = playerAt(helper, BEACON.offset(3, 1, -3));
        helper.succeedWhen(() -> {
            check(helper, levels(helper) == 5, "beacon level is " + levels(helper) + ", expected 5");
            check(helper, BeaconLevels.hasAreaEffects(levels(helper)), "level 5 does not unlock the area effects");
            MobEffectInstance effect = player.getEffect(MobEffects.JUMP_BOOST);
            check(helper, effect != null, "the player has no Jump Boost yet");
            check(helper, effect.getDuration() > 17 * 20, "Jump Boost lasts only " + effect.getDuration() + " ticks");
            remove(helper, player);
        });
    }

    /** Level 5 = 60 blocks; with a full iron pyramid, +50% = 90 blocks. Level 4 has no area effects. */
    private static void range(GameTestHelper helper) {
        near(helper, 60, RadiantEffects.baseRange(5), "base range at level 5");
        pyramid(helper, 5, Blocks.IRON_BLOCK);
        BeaconBonuses bonuses = BeaconBonuses.of(PyramidScan.scan(helper.getLevel(), helper.absolutePos(BEACON), 5));
        near(helper, 90, RadiantEffects.range(5, bonuses), "range of a 5-layer iron pyramid");
        check(helper, !BeaconLevels.hasAreaEffects(4), "level 4 should not have the area effects");
        helper.succeed();
    }

    /** With [features] fifthLayer = false, the same 5-layer pyramid only counts as level 4. */
    private static void disabled(GameTestHelper helper) {
        pyramid(helper, 5, Blocks.GOLD_BLOCK);
        BlockPos beacon = helper.absolutePos(BEACON);
        ModConfigs.FIFTH_LAYER.set(false);
        try {
            check(helper, updateBase(helper.getLevel(), beacon) == 4, "a disabled 5th layer still counts");
            check(helper, !BeaconLevels.hasAreaEffects(5), "area effects work with the 5th layer disabled");
        } finally {
            ModConfigs.FIFTH_LAYER.set(true);
        }
        check(helper, updateBase(helper.getLevel(), beacon) == 5, "the 5th layer does not count again after enabling it");
        helper.succeed();
    }

    /** Calls the beacon's own pyramid check (private in vanilla). */
    private static int updateBase(Level level, BlockPos beacon) {
        try {
            Method method = BeaconBlockEntity.class.getDeclaredMethod("updateBase", Level.class, int.class, int.class, int.class);
            method.setAccessible(true);
            return (int) method.invoke(null, level, beacon.getX(), beacon.getY(), beacon.getZ());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private FifthLayerTests() {
    }
}
