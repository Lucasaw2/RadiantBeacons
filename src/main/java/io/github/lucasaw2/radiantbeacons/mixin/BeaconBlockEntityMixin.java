package io.github.lucasaw2.radiantbeacons.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.lucasaw2.radiantbeacons.beacon.RadiantEffects;
import io.github.lucasaw2.radiantbeacons.config.ModConfigs;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Replaces the vanilla "give the effects" step of the beacon by ours, which adds the mineral bonuses. */
@Mixin(BeaconBlockEntity.class)
public abstract class BeaconBlockEntityMixin {
    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/BeaconBlockEntity;applyEffects(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;ILnet/minecraft/core/Holder;Lnet/minecraft/core/Holder;)V"))
    private static void radiantbeacons$applyEffects(Level level, BlockPos pos, int levels, Holder<MobEffect> primary,
                                                    Holder<MobEffect> secondary, Operation<Void> original) {
        if (ModConfigs.mineralBonuses()) {
            RadiantEffects.apply(level, pos, levels, primary, secondary);
        } else {
            original.call(level, pos, levels, primary, secondary);
        }
    }
}
