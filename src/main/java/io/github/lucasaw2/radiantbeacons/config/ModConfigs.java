package io.github.lucasaw2.radiantbeacons.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Config files:
 * <ul>
 *     <li>client: config/radiantbeacons-client.toml</li>
 *     <li>gameplay (decided by the server, sent to players): &lt;world&gt;/serverconfig/radiantbeacons-server.toml
 *     (new worlds copy defaultconfigs/radiantbeacons-server.toml if it exists)</li>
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
    public static final ModConfigSpec.BooleanValue BEACON_STATS;

    // Features (gameplay)
    public static final ModConfigSpec.BooleanValue MINERAL_BONUSES;
    public static final ModConfigSpec.BooleanValue FIFTH_LAYER;
    public static final ModConfigSpec.BooleanValue NETHERITE_EFFECTS;
    public static final ModConfigSpec.BooleanValue NO_MONSTER_SPAWNS;
    public static final ModConfigSpec.BooleanValue FASTER_CROPS;
    public static final ModConfigSpec.BooleanValue VILLAGER_DISCOUNTS;

    // Mineral bonuses (numbers)
    public static final ModConfigSpec.DoubleValue IRON_RANGE_BONUS;
    public static final ModConfigSpec.IntValue GOLD_EXTRA_SECONDS;
    public static final ModConfigSpec.DoubleValue DIAMOND_THRESHOLD;
    public static final ModConfigSpec.IntValue DIAMOND_EXTRA_LEVELS;
    public static final ModConfigSpec.DoubleValue EMERALD_AREA_BONUS;
    public static final ModConfigSpec.DoubleValue NETHERITE_THRESHOLD;

    // Area effects (numbers)
    public static final ModConfigSpec.DoubleValue CROP_GROWTH_BONUS;
    public static final ModConfigSpec.DoubleValue VILLAGER_DISCOUNT;

    static {
        var client = new ModConfigSpec.Builder();
        RANGE_PREVIEW = client
                .comment("Show the beacon's range (a frame in the world, level and range above the hotbar) when you look at it")
                .define("rangePreview", true);
        BEACON_STATS = client
                .comment("Show an \"i\" in the beacon screen: the mouse over it shows level, range, duration, area effects and minerals")
                .define("beaconStats", true);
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
        NETHERITE_EFFECTS = common
                .comment("Netherite in the pyramid unlocks 4 more primary effects in the beacon menu:",
                        "Night Vision, Fire Resistance, Slow Falling and Saturation (needs mineralBonuses)")
                .define("netheriteEffects", true);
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
        CROP_GROWTH_BONUS = common
                .comment("Faster crops: extra growth in the zone (1.0 = twice as fast, 0.5 = 50% faster)")
                .defineInRange("cropGrowthBonus", 1.0, 0.0, 10.0);
        VILLAGER_DISCOUNT = common
                .comment("Villager discounts: share of the price taken off in the zone (0.2 = 20%)")
                .defineInRange("villagerDiscount", 0.2, 0.0, 0.9);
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
        EMERALD_AREA_BONUS = common
                .comment("Emerald: extra strength of the area effects for a full emerald pyramid",
                        "(1.0 = twice as strong: crops 3 times as fast instead of 2, 40% discount instead of 20%)")
                .defineInRange("emeraldAreaBonus", 1.0, 0.0, 5.0);
        NETHERITE_THRESHOLD = common
                .comment("Netherite: share of the pyramid needed to unlock the netherite effects (0.2 = 20%)")
                .defineInRange("netheriteThreshold", 0.2, 0.0, 1.0);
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

    public static boolean noMonsterSpawns() {
        return NO_MONSTER_SPAWNS.getAsBoolean();
    }

    public static boolean fasterCrops() {
        return FASTER_CROPS.getAsBoolean();
    }

    public static boolean villagerDiscounts() {
        return VILLAGER_DISCOUNTS.getAsBoolean();
    }

    public static double cropGrowthBonus() {
        return CROP_GROWTH_BONUS.getAsDouble();
    }

    public static double villagerDiscount() {
        return VILLAGER_DISCOUNT.getAsDouble();
    }

    public static double emeraldAreaBonus() {
        return EMERALD_AREA_BONUS.getAsDouble();
    }

    public static boolean netheriteEffects() {
        return NETHERITE_EFFECTS.getAsBoolean();
    }

    public static double netheriteThreshold() {
        return NETHERITE_THRESHOLD.getAsDouble();
    }

    public static boolean rangePreview() {
        return RANGE_PREVIEW.getAsBoolean();
    }

    public static boolean beaconStats() {
        return BEACON_STATS.getAsBoolean();
    }
}
