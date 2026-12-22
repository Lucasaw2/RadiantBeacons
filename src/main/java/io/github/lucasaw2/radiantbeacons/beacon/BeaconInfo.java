package io.github.lucasaw2.radiantbeacons.beacon;

import io.github.lucasaw2.radiantbeacons.mixin.BeaconLevelsAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

/**
 * What a beacon does right now: its level, its range (with the iron bonus) and whether its area effects work.
 * Computed from the blocks of the world, so the client can show it without asking the server.
 */
public record BeaconInfo(BlockPos pos, int levels, double range, boolean areaEffects, AABB area) {
    public static @Nullable BeaconInfo of(Level level, BlockPos pos) {
        if (!(level.getBlockEntity(pos) instanceof BeaconBlockEntity beacon)) {
            return null;
        }
        int levels = ((BeaconLevelsAccessor) beacon).radiantbeacons$levels();
        if (levels <= 0) {
            return new BeaconInfo(pos.immutable(), 0, 0, false, new AABB(pos));
        }
        double range = RadiantEffects.range(levels, BeaconBonuses.of(PyramidScan.scan(level, pos, levels)));
        return new BeaconInfo(pos.immutable(), levels, range, BeaconLevels.hasAreaEffects(levels),
                RadiantEffects.area(level, pos, range));
    }
}
