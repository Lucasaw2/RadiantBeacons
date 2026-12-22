package io.github.lucasaw2.radiantbeacons.beacon;

import io.github.lucasaw2.radiantbeacons.config.ModConfigs;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Netherite unlocks 4 more primary effects in the beacon menu, once it is at least 20% of the pyramid (config).
 * They can be combined with Regeneration or with their own level II at level 4, like the vanilla primary effects.
 */
public final class NetheriteEffects {
    public static final List<Holder<MobEffect>> EFFECTS = List.of(
            MobEffects.NIGHT_VISION, MobEffects.FIRE_RESISTANCE, MobEffects.SLOW_FALLING, MobEffects.SATURATION);

    private NetheriteEffects() {
    }

    public static boolean isNetheriteEffect(@Nullable Holder<MobEffect> effect) {
        return effect != null && EFFECTS.contains(effect);
    }

    /** The feature is on (the mineral bonuses too, since it is one of them). */
    public static boolean enabled() {
        return ModConfigs.mineralBonuses() && ModConfigs.netheriteEffects();
    }

    /** True when this pyramid has enough netherite for the netherite effects. */
    public static boolean unlocked(MineralShares shares) {
        return enabled() && shares.get(Mineral.NETHERITE) >= ModConfigs.netheriteThreshold() - 1e-9;
    }

    /** The beacon menu's check, when the player picks a netherite effect. */
    public static boolean validate(@Nullable Holder<MobEffect> primary, @Nullable Holder<MobEffect> secondary,
                                   int levels, MineralShares shares) {
        if (!isNetheriteEffect(primary) || levels < 1 || !unlocked(shares)) {
            return false;
        }
        return secondary == null
                || levels >= BeaconLevels.VANILLA_MAX && (secondary.equals(MobEffects.REGENERATION) || secondary.equals(primary));
    }

    /** The primary effect the beacon may really give now: a netherite effect stops if the netherite was removed. */
    public static @Nullable Holder<MobEffect> allowedPrimary(@Nullable Holder<MobEffect> primary, MineralShares shares) {
        return isNetheriteEffect(primary) && !unlocked(shares) ? null : primary;
    }
}
