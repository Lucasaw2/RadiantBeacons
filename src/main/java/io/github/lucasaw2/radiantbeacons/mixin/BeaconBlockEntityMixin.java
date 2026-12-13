package io.github.lucasaw2.radiantbeacons.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.lucasaw2.radiantbeacons.beacon.BeaconAreas;
import io.github.lucasaw2.radiantbeacons.beacon.BeaconLevels;
import io.github.lucasaw2.radiantbeacons.beacon.MineralShares;
import io.github.lucasaw2.radiantbeacons.beacon.NetheriteEffects;
import io.github.lucasaw2.radiantbeacons.beacon.PyramidScan;
import io.github.lucasaw2.radiantbeacons.beacon.RadiantEffects;
import io.github.lucasaw2.radiantbeacons.config.ModConfigs;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.jspecify.annotations.Nullable;

import java.util.function.Predicate;

/**
 * Changes to the vanilla beacon: a 5th pyramid layer, and every 4 seconds (when it gives its effects) the mineral
 * bonuses and the zone of the area effects.
 */
@Mixin(BeaconBlockEntity.class)
public abstract class BeaconBlockEntityMixin {
    /** The pyramid check stops after 4 layers in vanilla ("step <= 4"): 5 when the 5th layer is enabled. */
    @ModifyConstant(method = "updateBase", constant = @Constant(intValue = 4))
    private static int radiantbeacons$maxLayers(int vanillaMax) {
        return BeaconLevels.maxLevels();
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/BeaconBlockEntity;applyEffects(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;ILnet/minecraft/core/Holder;Lnet/minecraft/core/Holder;)V"))
    private static void radiantbeacons$applyEffects(Level level, BlockPos pos, int levels, Holder<MobEffect> primary,
                                                    Holder<MobEffect> secondary, Operation<Void> original) {
        if (level.isClientSide()) {
            original.call(level, pos, levels, primary, secondary);
            return;
        }
        MineralShares shares = PyramidScan.scan(level, pos, levels);
        BeaconAreas.update(level, pos, levels, shares);
        if (NetheriteEffects.allowedPrimary(primary, shares) == null) {
            primary = null;
            secondary = null;
        }
        if (ModConfigs.mineralBonuses()) {
            RadiantEffects.apply(level, pos, levels, primary, secondary, shares);
        } else {
            original.call(level, pos, levels, primary, secondary);
        }
    }

    /** The beacon keeps a netherite effect chosen in the menu (vanilla only keeps its own 6 effects). */
    @Inject(method = "filterEffect", at = @At("HEAD"), cancellable = true)
    private static void radiantbeacons$keepNetheriteEffect(@Nullable Holder<MobEffect> effect, CallbackInfoReturnable<Holder<MobEffect>> cir) {
        if (NetheriteEffects.isNetheriteEffect(effect) && NetheriteEffects.enabled()) {
            cir.setReturnValue(effect);
        }
    }

    /** Same when the world is loaded again. */
    @ModifyArg(method = "loadEffect", at = @At(value = "INVOKE", target = "Ljava/util/Optional;filter(Ljava/util/function/Predicate;)Ljava/util/Optional;"))
    private static Predicate<Holder<MobEffect>> radiantbeacons$loadNetheriteEffect(Predicate<Holder<MobEffect>> vanilla) {
        return vanilla.or(effect -> NetheriteEffects.isNetheriteEffect(effect) && NetheriteEffects.enabled());
    }
}
