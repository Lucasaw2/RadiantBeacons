package io.github.lucasaw2.radiantbeacons.beacon;

import io.github.lucasaw2.radiantbeacons.config.ModConfigs;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Remembers which level-5 beacons are active, and the zone each one covers. A beacon refreshes its zone every time it
 * gives its effects (every 4 seconds). A zone that is not refreshed for 5 seconds (beacon broken, beam blocked,
 * chunk unloaded) stops working by itself. Server side only.
 */
public final class BeaconAreas {
    /** A zone with area effects. Strength 1 = normal; an emerald pyramid makes it up to 2. */
    public record Area(AABB box, double strength, long lastSeen) {
    }

    /** A beacon updates every 80 ticks: a zone older than this is no longer active. */
    static final long EXPIRY_TICKS = 100;

    private static final Map<Level, Map<BlockPos, Area>> AREAS = new WeakHashMap<>();

    private BeaconAreas() {
    }

    /** Called every time a beacon gives its effects, with its level and the minerals of its pyramid. */
    public static synchronized void update(Level level, BlockPos beacon, int levels, MineralShares shares) {
        if (level.isClientSide()) {
            return;
        }
        if (!BeaconLevels.hasAreaEffects(levels)) {
            Map<BlockPos, Area> areas = AREAS.get(level);
            if (areas != null) {
                areas.remove(beacon);
            }
            return;
        }
        double range = RadiantEffects.range(levels, BeaconBonuses.of(shares));
        AREAS.computeIfAbsent(level, l -> new HashMap<>())
                .put(beacon.immutable(), new Area(RadiantEffects.area(level, beacon, range), strength(shares), level.getGameTime()));
    }

    /** 1 = normal area effects; a full emerald pyramid makes them stronger (2 = twice as strong by default). */
    public static double strength(MineralShares shares) {
        if (!ModConfigs.mineralBonuses()) {
            return 1.0;
        }
        return 1.0 + shares.get(Mineral.EMERALD) * ModConfigs.emeraldAreaBonus();
    }

    /** The active zone of this beacon, or null. */
    public static synchronized @Nullable Area of(Level level, BlockPos beacon) {
        Map<BlockPos, Area> areas = AREAS.get(level);
        Area area = areas == null ? null : areas.get(beacon);
        return area != null && isActive(level, area) ? area : null;
    }

    /** The strongest active zone that covers this position, or null when there is none. */
    public static synchronized @Nullable Area find(Level level, BlockPos pos) {
        Map<BlockPos, Area> areas = AREAS.get(level);
        if (areas == null || areas.isEmpty() || !ModConfigs.fifthLayer()) {
            return null;
        }
        Vec3 point = Vec3.atCenterOf(pos);
        Area best = null;
        for (Iterator<Area> it = areas.values().iterator(); it.hasNext(); ) {
            Area area = it.next();
            if (!isActive(level, area)) {
                it.remove();
            } else if (area.box().contains(point) && (best == null || area.strength() > best.strength())) {
                best = area;
            }
        }
        return best;
    }

    private static boolean isActive(Level level, Area area) {
        return level.getGameTime() - area.lastSeen() <= EXPIRY_TICKS;
    }
}
