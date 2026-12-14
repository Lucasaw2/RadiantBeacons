package io.github.lucasaw2.radiantbeacons.gametest;

import io.github.lucasaw2.radiantbeacons.beacon.AreaEffects;
import io.github.lucasaw2.radiantbeacons.beacon.BeaconStats;
import io.github.lucasaw2.radiantbeacons.beacon.Mineral;
import io.github.lucasaw2.radiantbeacons.config.ModConfigs;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;

import static io.github.lucasaw2.radiantbeacons.gametest.TestKit.*;

/** The numbers of the stats tooltip in the beacon screen (the drawing itself is checked by the client auto-test). */
public final class BeaconStatsTests {
    static void init() {
        GameTests.add("stats_show_gold_duration", BeaconStatsTests::gold);
        GameTests.add("stats_show_diamond_level", BeaconStatsTests::diamond);
        GameTests.add("stats_show_emerald_strength", BeaconStatsTests::emerald);
    }

    private static BeaconStats stats(GameTestHelper helper) {
        return BeaconStats.of(helper.getLevel(), helper.absolutePos(BEACON), levels(helper));
    }

    /** 4 layers of gold: level 4, range 50, effects last 9 + 4 x 2 = 17 s, + 60 s of gold. */
    private static void gold(GameTestHelper helper) {
        pyramid(helper, 4, Blocks.GOLD_BLOCK);
        helper.succeedWhen(() -> {
            BeaconStats stats = stats(helper);
            check(helper, stats.levels() == 4, "level: " + stats.levels());
            near(helper, 50, stats.range(), "range");
            check(helper, stats.extraSeconds() == ModConfigs.goldExtraSeconds(), "gold seconds: " + stats.extraSeconds());
            check(helper, stats.durationSeconds() == 17 + ModConfigs.goldExtraSeconds(), "duration: " + stats.durationSeconds());
            check(helper, stats.extraAmplifier() == 0, "diamond level without diamond");
            check(helper, !stats.areaEffects(), "area effects at level 4");
            near(helper, 1.0, stats.shares().get(Mineral.GOLD), "gold share");
        });
    }

    /** 4 layers of diamond: one more level for the primary effect. */
    private static void diamond(GameTestHelper helper) {
        pyramid(helper, 4, Blocks.DIAMOND_BLOCK);
        helper.succeedWhen(() -> {
            BeaconStats stats = stats(helper);
            check(helper, stats.levels() == 4, "level: " + stats.levels());
            check(helper, stats.extraAmplifier() == ModConfigs.diamondExtraLevels(), "diamond levels: " + stats.extraAmplifier());
            check(helper, stats.durationSeconds() == 17, "duration: " + stats.durationSeconds());
        });
    }

    /** 4 layers of emerald: stronger area effects (shown even before the 5th layer, so the player can plan). Only 4
     * layers, so no real zone disturbs the other tests. */
    private static void emerald(GameTestHelper helper) {
        pyramid(helper, 4, Blocks.EMERALD_BLOCK);
        helper.succeedWhen(() -> {
            BeaconStats stats = stats(helper);
            double strength = 1.0 + ModConfigs.emeraldAreaBonus();
            check(helper, stats.levels() == 4, "level: " + stats.levels());
            near(helper, strength, stats.areaStrength(), "area strength");
            near(helper, ModConfigs.cropGrowthBonus() * strength, stats.cropBonus(), "crop bonus");
            near(helper, AreaEffects.discountRate(strength), stats.discount(), "discount");
            check(helper, !stats.areaEffects(), "area effects at level 4");
        });
    }

    private BeaconStatsTests() {
    }
}
