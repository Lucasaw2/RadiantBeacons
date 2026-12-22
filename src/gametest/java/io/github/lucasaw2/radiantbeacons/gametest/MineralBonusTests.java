package io.github.lucasaw2.radiantbeacons.gametest;

import io.github.lucasaw2.radiantbeacons.beacon.BeaconBonuses;
import io.github.lucasaw2.radiantbeacons.beacon.Mineral;
import io.github.lucasaw2.radiantbeacons.beacon.MineralShares;
import io.github.lucasaw2.radiantbeacons.beacon.PyramidScan;
import io.github.lucasaw2.radiantbeacons.beacon.RadiantEffects;
import io.github.lucasaw2.radiantbeacons.config.ModConfigs;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Blocks;

import static io.github.lucasaw2.radiantbeacons.gametest.TestKit.*;

/**
 * The mineral bonuses (iron = range, gold = duration, diamond = stronger primary effect) and their config switch.
 * Tests with a real beacon each use their own effect, so they cannot disturb each other.
 */
public final class MineralBonusTests {
    static void init() {
        GameTests.add("mixed_pyramid_counts_each_mineral", MineralBonusTests::mixedShares);
        GameTests.add("iron_gives_more_range", MineralBonusTests::ironRange);
        GameTests.add("gold_makes_effects_last_longer", MineralBonusTests::goldDuration);
        GameTests.add("diamond_strengthens_primary_effect", MineralBonusTests::diamondAmplifier);
        GameTests.add("disabled_bonuses_give_vanilla_beacon", MineralBonusTests::disabled);
    }

    private static MineralShares scan(GameTestHelper helper, int levels) {
        return PyramidScan.scan(helper.getLevel(), helper.absolutePos(BEACON), levels);
    }

    /** 2 layers: 3x3 of 3 gold + 6 iron, then a 5x5 of diamond = 34 blocks. */
    private static void mixedShares(GameTestHelper helper) {
        pyramid(helper, 2, Blocks.DIAMOND_BLOCK);
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                helper.setBlock(BEACON.offset(x, -1, z), z == -1 ? Blocks.GOLD_BLOCK : Blocks.IRON_BLOCK);
            }
        }
        MineralShares shares = scan(helper, 2);
        near(helper, 6 / 34.0, shares.get(Mineral.IRON), "iron share");
        near(helper, 3 / 34.0, shares.get(Mineral.GOLD), "gold share");
        near(helper, 25 / 34.0, shares.get(Mineral.DIAMOND), "diamond share");
        near(helper, 0, shares.get(Mineral.EMERALD), "emerald share");
        // Only the layers of the beacon's level count: at level 1, the 3x3 is the whole pyramid
        near(helper, 6 / 9.0, scan(helper, 1).get(Mineral.IRON), "iron share at level 1");
        helper.succeed();
    }

    /** Full iron: 20 blocks at level 1 become 30. Two thirds iron: +33%. */
    private static void ironRange(GameTestHelper helper) {
        pyramid(helper, 1, Blocks.IRON_BLOCK);
        near(helper, 30, RadiantEffects.range(1, BeaconBonuses.of(scan(helper, 1))), "range of a full iron pyramid");
        helper.setBlock(BEACON.offset(-1, -1, -1), Blocks.GOLD_BLOCK);
        helper.setBlock(BEACON.offset(0, -1, -1), Blocks.GOLD_BLOCK);
        helper.setBlock(BEACON.offset(1, -1, -1), Blocks.GOLD_BLOCK);
        near(helper, 20 * (1 + 0.5 * 6 / 9.0), RadiantEffects.range(1, BeaconBonuses.of(scan(helper, 1))), "range of 2/3 iron");
        helper.succeed();
    }

    /** A real beacon on gold gives Regeneration for 11 s (vanilla, level 1) + 60 s. */
    private static void goldDuration(GameTestHelper helper) {
        pyramid(helper, 1, Blocks.GOLD_BLOCK);
        setPrimary(helper, MobEffects.REGENERATION);
        ServerPlayer player = playerAt(helper, BEACON.offset(2, 1, 2));
        helper.succeedWhen(() -> {
            MobEffectInstance effect = player.getEffect(MobEffects.REGENERATION);
            check(helper, effect != null, "the player has no Regeneration yet");
            check(helper, effect.getDuration() > 11 * 20 + 50 * 20, "Regeneration lasts only " + effect.getDuration() + " ticks");
            remove(helper, player);
        });
    }

    /** A real beacon on diamond gives Speed II instead of Speed I. */
    private static void diamondAmplifier(GameTestHelper helper) {
        pyramid(helper, 1, Blocks.DIAMOND_BLOCK);
        setPrimary(helper, MobEffects.MOVEMENT_SPEED);
        ServerPlayer player = playerAt(helper, BEACON.offset(-2, 1, -2));
        helper.succeedWhen(() -> {
            MobEffectInstance effect = player.getEffect(MobEffects.MOVEMENT_SPEED);
            check(helper, effect != null, "the player has no Speed yet");
            check(helper, effect.getAmplifier() == 1, "Speed level is " + (effect.getAmplifier() + 1) + ", expected 2");
            remove(helper, player);
        });
    }

    /** With [features] mineralBonuses = false, a full gold/diamond pyramid gives no bonus. */
    private static void disabled(GameTestHelper helper) {
        pyramid(helper, 1, Blocks.DIAMOND_BLOCK);
        ModConfigs.MINERAL_BONUSES.set(false);
        try {
            check(helper, BeaconBonuses.of(scan(helper, 1)).equals(BeaconBonuses.NONE), "bonuses still given when disabled");
        } finally {
            ModConfigs.MINERAL_BONUSES.set(true);
        }
        check(helper, BeaconBonuses.of(scan(helper, 1)).extraAmplifier() == 1, "bonus not back after enabling again");
        helper.succeed();
    }

    private MineralBonusTests() {
    }
}
