package io.github.lucasaw2.radiantbeacons.gametest;

import io.github.lucasaw2.radiantbeacons.RadiantBeacons;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Registry of every test of the mod. Run them with: gradlew runGameTestServer
 * (or in a dev client world: /test runall)
 */
@EventBusSubscriber(modid = RadiantBeacons.MOD_ID)
public final class GameTests {
    static final Map<Identifier, Consumer<GameTestHelper>> FUNCTIONS = new LinkedHashMap<>();
    /** Empty 15x12x15 box (see tools/MakeArena.java). */
    static final Identifier ARENA = RadiantBeacons.id("beacon_arena");
    /** A beacon only updates every 80 ticks and needs time to find the sky: tests get 10 seconds. */
    static final int MAX_TICKS = 200;

    static void add(String name, Consumer<GameTestHelper> test) {
        FUNCTIONS.put(RadiantBeacons.id(name), test);
    }

    private static boolean loaded;

    /** Declares every test once, before the functions and the test instances are registered. */
    static synchronized void ensureLoaded() {
        if (!loaded) {
            loaded = true;
            BeaconBaseTests.init();
            MineralBonusTests.init();
            FifthLayerTests.init();
            AreaEffectTests.init();
            NetheriteTests.init();
            RangePreviewTests.init();
            BeaconStatsTests.init();
        }
    }

    @SubscribeEvent
    public static void registerFunctions(RegisterEvent event) {
        ensureLoaded();
        event.register(Registries.TEST_FUNCTION, helper -> FUNCTIONS.forEach(helper::register));
    }

    @SubscribeEvent
    public static void registerTests(RegisterGameTestsEvent event) {
        ensureLoaded();
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(RadiantBeacons.id("default"));
        FUNCTIONS.keySet().forEach(id -> event.registerTest(id, new FunctionGameTestInstance(
                ResourceKey.create(Registries.TEST_FUNCTION, id),
                new TestData<>(env, ARENA, MAX_TICKS, 0, true))));
    }

    private GameTests() {
    }
}
