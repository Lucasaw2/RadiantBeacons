package io.github.lucasaw2.radiantbeacons.gametest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.world.level.block.Blocks;

import static io.github.lucasaw2.radiantbeacons.gametest.TestKit.*;

/** Checks that the test setup itself works: a normal beacon on a normal pyramid. */
public final class BeaconBaseTests {
    static void init() {
        GameTests.add("vanilla_iron_pyramid_gives_level_4", BeaconBaseTests::ironPyramidLevel4);
    }

    private static void ironPyramidLevel4(GameTestHelper helper) {
        pyramid(helper, 4, Blocks.IRON_BLOCK);
        helper.succeedWhen(() -> {
            int levels = levels(helper);
            if (levels != 4) {
                throw new GameTestAssertException("Expected beacon level 4, got " + levels);
            }
        });
    }

    private BeaconBaseTests() {
    }
}
