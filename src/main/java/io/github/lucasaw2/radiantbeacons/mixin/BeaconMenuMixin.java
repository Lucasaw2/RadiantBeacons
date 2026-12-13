package io.github.lucasaw2.radiantbeacons.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.lucasaw2.radiantbeacons.beacon.NetheriteEffects;
import io.github.lucasaw2.radiantbeacons.beacon.PyramidScan;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.inventory.BeaconMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** When a player confirms a netherite effect in the beacon menu, the server checks the pyramid's netherite. */
@Mixin(BeaconMenu.class)
public abstract class BeaconMenuMixin {
    @Shadow
    @Final
    private ContainerLevelAccess access;

    @WrapOperation(method = "updateEffects", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/BeaconBlockEntity;validateEffects(Lnet/minecraft/core/Holder;Lnet/minecraft/core/Holder;I)Z"))
    private boolean radiantbeacons$validateNetherite(@Nullable Holder<MobEffect> primary, @Nullable Holder<MobEffect> secondary,
                                                     int levels, Operation<Boolean> original) {
        if (!NetheriteEffects.isNetheriteEffect(primary) && !NetheriteEffects.isNetheriteEffect(secondary)) {
            return original.call(primary, secondary, levels);
        }
        return this.access.evaluate((level, pos) ->
                NetheriteEffects.validate(primary, secondary, levels, PyramidScan.scan(level, pos, levels)), false);
    }
}
