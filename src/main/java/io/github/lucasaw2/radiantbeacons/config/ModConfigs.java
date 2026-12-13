package io.github.lucasaw2.radiantbeacons.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Config files:
 * <ul>
 *     <li>client: config/radiantbeacons-client.toml</li>
 *     <li>gameplay (decided by the server, sent to players): config/radiantbeacons-synced.toml
 *     (a world can override it with &lt;world&gt;/serverconfig/radiantbeacons-synced.toml)</li>
 * </ul>
 * Every feature of the mod has an on/off switch here, so modpacks can keep only what they want.
 */
public final class ModConfigs {
    public static final ModConfigSpec CLIENT_SPEC;
    public static final ModConfigSpec COMMON_SPEC;

    // Client
    public static final ModConfigSpec.BooleanValue RANGE_PREVIEW;

    // Features (gameplay)
    public static final ModConfigSpec.BooleanValue MINERAL_BONUSES;
    public static final ModConfigSpec.BooleanValue FIFTH_LAYER;
    public static final ModConfigSpec.BooleanValue NO_MONSTER_SPAWNS;
    public static final ModConfigSpec.BooleanValue FASTER_CROPS;
    public static final ModConfigSpec.BooleanValue VILLAGER_DISCOUNTS;

    static {
        var client = new ModConfigSpec.Builder();
        RANGE_PREVIEW = client
                .comment("Show the beacon's range when you look at it")
                .define("rangePreview", true);
        CLIENT_SPEC = client.build();

        var common = new ModConfigSpec.Builder();
        common.comment("Turn parts of the mod off, for example in a modpack that already has some of these features.")
                .push("features");
        MINERAL_BONUSES = common
                .comment("Each mineral of the pyramid (iron, gold, emerald, diamond, netherite) gives its own bonus,",
                        "in proportion to its share of the pyramid")
                .define("mineralBonuses", true);
        FIFTH_LAYER = common
                .comment("A 5th pyramid layer (11x11) can be added under the beacon. It unlocks the area effects")
                .define("fifthLayer", true);
        common.comment("Area effects, unlocked by a 5-layer pyramid").push("areaEffects");
        NO_MONSTER_SPAWNS = common
                .comment("Hostile monsters do not spawn in the beacon's range")
                .define("noMonsterSpawns", true);
        FASTER_CROPS = common
                .comment("Crops, saplings and other plants grow faster in the beacon's range")
                .define("fasterCrops", true);
        VILLAGER_DISCOUNTS = common
                .comment("Villagers in the beacon's range sell for less")
                .define("villagerDiscounts", true);
        common.pop(2);
        COMMON_SPEC = common.build();
    }

    private ModConfigs() {
    }
}
