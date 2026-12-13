package io.github.lucasaw2.radiantbeacons.beacon;

import io.github.lucasaw2.radiantbeacons.config.ModConfigs;

/**
 * What the minerals of the pyramid change, in proportion to their share (numbers set in the config):
 * <ul>
 *     <li>iron: more range (a full iron pyramid: +50%),</li>
 *     <li>gold: the effects last longer after you leave the range (a full gold pyramid: +60 seconds),</li>
 *     <li>diamond: the primary effect gets one more level, once diamond is at least half of the pyramid.</li>
 * </ul>
 */
public record BeaconBonuses(double rangeMultiplier, int extraDurationTicks, int extraAmplifier) {
    /** No bonus at all: the beacon works exactly like in vanilla. */
    public static final BeaconBonuses NONE = new BeaconBonuses(1.0, 0, 0);

    public static BeaconBonuses of(MineralShares shares) {
        if (!ModConfigs.mineralBonuses()) {
            return NONE;
        }
        double range = 1.0 + shares.get(Mineral.IRON) * ModConfigs.ironRangeBonus();
        int duration = (int) Math.round(shares.get(Mineral.GOLD) * ModConfigs.goldExtraSeconds() * 20);
        int amplifier = shares.get(Mineral.DIAMOND) >= ModConfigs.diamondThreshold() ? ModConfigs.diamondExtraLevels() : 0;
        return new BeaconBonuses(range, duration, amplifier);
    }
}
