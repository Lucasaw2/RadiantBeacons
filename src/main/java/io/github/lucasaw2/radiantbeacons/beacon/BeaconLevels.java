package io.github.lucasaw2.radiantbeacons.beacon;

import io.github.lucasaw2.radiantbeacons.config.ModConfigs;

/**
 * Pyramid levels. Vanilla stops at 4 layers (9x9 base). With the 5th layer, an 11x11 layer under a full pyramid
 * gives level 5: base range 60 blocks (vanilla formula: 10 + 10 per level) and the area effects.
 */
public final class BeaconLevels {
    public static final int VANILLA_MAX = 4;
    public static final int FIFTH = 5;

    private BeaconLevels() {
    }

    /** How many layers the beacon looks for under itself. */
    public static int maxLevels() {
        return ModConfigs.fifthLayer() ? FIFTH : VANILLA_MAX;
    }

    /** True when the area effects (no monster spawns, faster crops, villager discounts) work. */
    public static boolean hasAreaEffects(int levels) {
        return levels >= FIFTH && ModConfigs.fifthLayer();
    }
}
