package io.github.lucasaw2.radiantbeacons.beacon;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;

import java.util.EnumMap;
import java.util.Map;

/**
 * Counts the minerals of the pyramid under a beacon. Layer 1 is the 3x3 just under the beacon, layer 2 the 5x5 under
 * it, and so on. Only the layers that make the beacon's level are counted. Works on the server and on the client.
 */
public final class PyramidScan {
    private PyramidScan() {
    }

    public static MineralShares scan(BlockGetter level, BlockPos beacon, int levels) {
        if (levels <= 0) {
            return MineralShares.NONE;
        }
        Map<Mineral, Integer> counts = new EnumMap<>(Mineral.class);
        int total = 0;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int layer = 1; layer <= levels; layer++) {
            for (int x = -layer; x <= layer; x++) {
                for (int z = -layer; z <= layer; z++) {
                    pos.set(beacon.getX() + x, beacon.getY() - layer, beacon.getZ() + z);
                    Mineral mineral = Mineral.of(level.getBlockState(pos));
                    if (mineral != null) {
                        counts.merge(mineral, 1, Integer::sum);
                    }
                    total++;
                }
            }
        }
        Map<Mineral, Double> shares = new EnumMap<>(Mineral.class);
        for (var entry : counts.entrySet()) {
            shares.put(entry.getKey(), entry.getValue() / (double) total);
        }
        return new MineralShares(shares);
    }
}
