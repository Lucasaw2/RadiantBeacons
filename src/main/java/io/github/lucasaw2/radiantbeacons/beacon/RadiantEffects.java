package io.github.lucasaw2.radiantbeacons.beacon;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;

/**
 * Gives the beacon's effects to the players in range, like vanilla does every 4 seconds, plus the mineral bonuses.
 * Called instead of the vanilla method by mixin/BeaconBlockEntityMixin.
 */
public final class RadiantEffects {
    /** Night Vision blinks in its last 10 seconds: with 15 s and a refresh every 4 s, it never blinks. */
    static final int NIGHT_VISION_MIN_TICKS = 15 * 20;

    private RadiantEffects() {
    }

    /** Vanilla range: 20 blocks at level 1, +10 per level. */
    public static double baseRange(int levels) {
        return levels * 10 + 10;
    }

    public static double range(int levels, BeaconBonuses bonuses) {
        return baseRange(levels) * bonuses.rangeMultiplier();
    }

    /** The zone that gets the effects: a square around the beacon, from the beacon up to the sky. */
    public static AABB area(Level level, BlockPos beacon, double range) {
        return new AABB(beacon).inflate(range).expandTowards(0.0, level.getHeight(), 0.0);
    }

    public static void apply(Level level, BlockPos beacon, int levels,
                             @Nullable Holder<MobEffect> primary, @Nullable Holder<MobEffect> secondary, MineralShares shares) {
        if (level.isClientSide() || primary == null) {
            return;
        }
        BeaconBonuses bonuses = BeaconBonuses.of(shares);
        List<Player> players = level.getEntitiesOfClass(Player.class, area(level, beacon, range(levels, bonuses)));

        int duration = (9 + levels * 2) * 20 + bonuses.extraDurationTicks();
        if (primary.equals(MobEffects.NIGHT_VISION)) {
            duration = Math.max(duration, NIGHT_VISION_MIN_TICKS);
        }
        boolean doubled = levels >= 4 && Objects.equals(primary, secondary);
        int amplifier = (doubled ? 1 : 0) + bonuses.extraAmplifier();
        for (Player player : players) {
            player.addEffect(new MobEffectInstance(primary, duration, amplifier, true, true));
        }
        if (levels >= 4 && !doubled && secondary != null) {
            for (Player player : players) {
                player.addEffect(new MobEffectInstance(secondary, duration, 0, true, true));
            }
        }
    }
}
