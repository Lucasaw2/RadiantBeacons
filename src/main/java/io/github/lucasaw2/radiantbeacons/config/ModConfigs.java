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
 * <p>
 * Porting note: the rest of the mod only reads the config through the static methods at the bottom, so a Fabric
 * version only needs to rewrite this class.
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

    // Mineral bonuses (numbers)
    public static final ModConfigSpec.DoubleValue IRON_RANGE_BONUS;
    public static final ModConfigSpec.IntValue GOLD_EXTRA_SECONDS;
    public static final ModConfigSpec.DoubleValue DIAMOND_THRESHOLD;
    public static final ModConfigSpec.IntValue DIAMOND_EXTRA_LEVELS;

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

        common.comment("Strength of each mineral's bonus. A pyramid made of several minerals gets each bonus",
                "in proportion to the mineral's share (a pyramid with 40% iron gets 40% of the iron bonus).")
                .push("bonusStrength");
        IRON_RANGE_BONUS = common
                .comment("Iron: extra range for a full iron pyramid (0.5 = +50%)")
                .defineInRange("ironRangeBonus", 0.5, 0.0, 5.0);
        GOLD_EXTRA_SECONDS = common
                .comment("Gold: extra seconds the effects last after leaving the range, for a full gold pyramid")
                .defineInRange("goldExtraSeconds", 60, 0, 3600);
        DIAMOND_THRESHOLD = common
                .comment("Diamond: share of the pyramid needed to make the primary effect stronger (0.5 = half)")
                .defineInRange("diamondThreshold", 0.5, 0.0, 1.0);
        DIAMOND_EXTRA_LEVELS = common
                .comment("Diamond: extra levels given to the primary effect (1 = Speed II becomes Speed III)")
                .defineInRange("diamondExtraLevels", 1, 0, 3);
        common.pop();
        COMMON_SPEC = common.build();
    }

    private ModConfigs() {
    }

    public static boolean mineralBonuses() {
        return MINERAL_BONUSES.getAsBoolean();
    }

    public static double ironRangeBonus() {
        return IRON_RANGE_BONUS.getAsDouble();
    }

    public static int goldExtraSeconds() {
        return GOLD_EXTRA_SECONDS.getAsInt();
    }

    public static double diamondThreshold() {
        return DIAMOND_THRESHOLD.getAsDouble();
    }

    public static int diamondExtraLevels() {
        return DIAMOND_EXTRA_LEVELS.getAsInt();
    }

    public static boolean fifthLayer() {
        return FIFTH_LAYER.getAsBoolean();
    }
}
