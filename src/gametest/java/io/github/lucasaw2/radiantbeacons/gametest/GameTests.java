package io.github.lucasaw2.radiantbeacons.gametest;

import io.github.lucasaw2.radiantbeacons.RadiantBeacons;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.registry.DynamicRegistrySetupCallback;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Registry of every test of the mod. Run them with: gradlew runGameTestServer
 * (or in a dev client world: /test runall)
 */
public final class GameTests implements ModInitializer {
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

    @Override
    public void onInitialize() {
        ensureLoaded();
        // The code of each test
        FUNCTIONS.forEach((id, test) -> Registry.register(BuiltInRegistries.TEST_FUNCTION, id, test));
        // The tests themselves live in a datapack registry: add them each time the datapack registries are loaded
        DynamicRegistrySetupCallback.EVENT.register(registries -> {
            var environments = registries.getOptional(Registries.TEST_ENVIRONMENT);
            var instances = registries.getOptional(Registries.TEST_INSTANCE);
            if (environments.isEmpty() || instances.isEmpty()) {
                return;
            }
            // An empty environment: the tests set the time, weather and game rules they need themselves
            Holder<TestEnvironmentDefinition<?>> env = Registry.<TestEnvironmentDefinition<?>, TestEnvironmentDefinition<?>>registerForHolder(
                    environments.get(), RadiantBeacons.id("default"), new TestEnvironmentDefinition.AllOf(List.of()));
            FUNCTIONS.keySet().forEach(id -> Registry.register(instances.get(), id, (GameTestInstance) new FunctionGameTestInstance(
                    ResourceKey.create(Registries.TEST_FUNCTION, id),
                    new TestData<>(env, ARENA, MAX_TICKS, 0, true))));
        });
    }

}
