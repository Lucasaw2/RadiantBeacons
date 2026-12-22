package io.github.lucasaw2.radiantbeacons.gametest;

import io.github.lucasaw2.radiantbeacons.RadiantBeacons;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.world.level.block.Rotation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Registry of every test of the mod. Run them with: gradlew runGameTestServer
 * (or in a dev client world: /test runall)
 */
@EventBusSubscriber(modid = RadiantBeacons.MOD_ID)
public final class GameTests {
    private static final List<TestFunction> FUNCTIONS = new ArrayList<>();
    /** Empty 15x12x15 box (see tools/MakeArena.java). */
    private static final String ARENA = RadiantBeacons.id("beacon_arena").toString();
    /** A beacon only updates every 80 ticks and needs time to find the sky: tests get 10 seconds. */
    private static final int MAX_TICKS = 200;

    /** A required test, tried once, under the open sky (a beacon needs it). */
    static void add(String name, Consumer<GameTestHelper> test) {
        FUNCTIONS.add(new TestFunction("defaultBatch", RadiantBeacons.MOD_ID + "." + name, ARENA, Rotation.NONE,
                MAX_TICKS, 0L, true, false, 1, 1, true, test));
    }

    @SubscribeEvent
    public static void registerTests(RegisterGameTestsEvent event) {
        event.register(GameTests.class);
    }

    /** Called by the game: the list of all the tests. */
    @GameTestGenerator
    public static List<TestFunction> tests() {
        if (FUNCTIONS.isEmpty()) {
            BeaconBaseTests.init();
            MineralBonusTests.init();
            FifthLayerTests.init();
            AreaEffectTests.init();
            NetheriteTests.init();
            RangePreviewTests.init();
            BeaconStatsTests.init();
        }
        return FUNCTIONS;
    }

    private GameTests() {
    }
}
