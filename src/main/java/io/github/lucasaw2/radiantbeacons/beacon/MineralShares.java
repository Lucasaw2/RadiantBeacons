package io.github.lucasaw2.radiantbeacons.beacon;

import java.util.EnumMap;
import java.util.Map;

/** Share of each mineral in a beacon pyramid, from 0 (none) to 1 (the whole pyramid). */
public record MineralShares(Map<Mineral, Double> shares) {
    public static final MineralShares NONE = new MineralShares(new EnumMap<>(Mineral.class));

    public double get(Mineral mineral) {
        return shares.getOrDefault(mineral, 0.0);
    }
}
