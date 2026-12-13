package io.github.lucasaw2.radiantbeacons.gametest;

import io.github.lucasaw2.radiantbeacons.beacon.BeaconInfo;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;

import static io.github.lucasaw2.radiantbeacons.gametest.TestKit.*;

/** The numbers the range preview shows (the drawing itself is checked by the client auto-test). */
public final class RangePreviewTests {
    static void init() {
        GameTests.add("preview_shows_iron_range", RangePreviewTests::iron);
        GameTests.add("preview_shows_area_effects", RangePreviewTests::area);
    }

    /** 4 layers of iron: level 4, range 50 + 50% = 75 blocks, no area effects. */
    private static void iron(GameTestHelper helper) {
        pyramid(helper, 4, Blocks.IRON_BLOCK);
        helper.succeedWhen(() -> {
            BeaconInfo info = BeaconInfo.of(helper.getLevel(), helper.absolutePos(BEACON));
            check(helper, info != null && info.levels() == 4, "level shown: " + (info == null ? "none" : info.levels()));
            near(helper, 75, info.range(), "range shown");
            check(helper, !info.areaEffects(), "area effects shown at level 4");
        });
    }

    /** 5 layers of iron: level 5, range 60 + 50% = 90 blocks, area effects. Iron, not emerald: a real emerald zone
     * would make the plants of the area tests nearby grow faster than they expect. */
    private static void area(GameTestHelper helper) {
        pyramid(helper, 5, Blocks.IRON_BLOCK);
        helper.succeedWhen(() -> {
            BeaconInfo info = BeaconInfo.of(helper.getLevel(), helper.absolutePos(BEACON));
            check(helper, info != null && info.levels() == 5, "level shown: " + (info == null ? "none" : info.levels()));
            near(helper, 90, info.range(), "range shown");
            check(helper, info.areaEffects(), "area effects not shown at level 5");
        });
    }

    private RangePreviewTests() {
    }
}
