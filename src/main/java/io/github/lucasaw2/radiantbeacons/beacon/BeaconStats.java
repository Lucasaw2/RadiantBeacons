package io.github.lucasaw2.radiantbeacons.beacon;

import io.github.lucasaw2.radiantbeacons.config.ModConfigs;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * Everything the beacon gives right now, for the stats tooltip of the beacon screen. Computed from the blocks of the
 * world with the same numbers the server uses, so the client can show it without asking the server.
 *
 * @param levels          pyramid level (0 to 5)
 * @param range           range in blocks, with the iron bonus
 * @param rangeBonus      iron bonus (0.5 = +50%)
 * @param durationSeconds how long the effects last after you leave the range, with the gold bonus
 * @param extraSeconds    gold bonus, in seconds
 * @param extraAmplifier  extra levels of the primary effect (diamond)
 * @param areaEffects     whether the area effects work (5th layer)
 * @param areaStrength    strength of the area effects (emerald, 1 = normal)
 * @param cropBonus       extra crop growth in the zone (1.0 = twice as fast)
 * @param discount        villager discount in the zone (0.2 = 20%)
 * @param shares          share of each mineral in the pyramid
 */
public record BeaconStats(int levels, double range, double rangeBonus, int durationSeconds, int extraSeconds,
                          int extraAmplifier, boolean areaEffects, double areaStrength, double cropBonus,
                          double discount, MineralShares shares) {

    public static BeaconStats of(Level level, BlockPos beacon, int levels) {
        MineralShares shares = levels > 0 ? PyramidScan.scan(level, beacon, levels) : MineralShares.NONE;
        BeaconBonuses bonuses = levels > 0 ? BeaconBonuses.of(shares) : BeaconBonuses.NONE;
        double strength = BeaconAreas.strength(shares);
        int extraSeconds = bonuses.extraDurationTicks() / 20;
        return new BeaconStats(
                levels,
                levels > 0 ? RadiantEffects.range(levels, bonuses) : 0,
                bonuses.rangeMultiplier() - 1.0,
                levels > 0 ? 9 + levels * 2 + extraSeconds : 0,
                extraSeconds,
                bonuses.extraAmplifier(),
                BeaconLevels.hasAreaEffects(levels),
                strength,
                ModConfigs.cropGrowthBonus() * strength,
                AreaEffects.discountRate(strength),
                shares);
    }

    /** Whether the netherite effects can be chosen. */
    public boolean netheriteUnlocked() {
        return NetheriteEffects.unlocked(shares);
    }
}
