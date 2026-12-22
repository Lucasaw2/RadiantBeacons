package io.github.lucasaw2.radiantbeacons.mixin;

import io.github.lucasaw2.radiantbeacons.beacon.NetheriteEffects;
import io.github.lucasaw2.radiantbeacons.beacon.PyramidScan;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.inventory.BeaconMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

/**
 * When a player confirms a netherite effect in the beacon menu, the server checks the pyramid's netherite.
 * (Minecraft 1.21.1 does not check the chosen effects itself: the choice is simply refused, and the payment kept.)
 */
@Mixin(BeaconMenu.class)
public abstract class BeaconMenuMixin {
    @Shadow
    @Final
    private ContainerLevelAccess access;

    @Shadow
    @Final
    private ContainerData beaconData;

    @Inject(method = "updateEffects", at = @At("HEAD"), cancellable = true)
    private void radiantbeacons$checkNetherite(Optional<Holder<MobEffect>> primary, Optional<Holder<MobEffect>> secondary,
                                               CallbackInfo ci) {
        Holder<MobEffect> first = primary.orElse(null);
        Holder<MobEffect> second = secondary.orElse(null);
        if (!NetheriteEffects.isNetheriteEffect(first) && !NetheriteEffects.isNetheriteEffect(second)) {
            return;
        }
        int levels = beaconData.get(0);
        boolean allowed = access.evaluate((level, pos) ->
                NetheriteEffects.validate(first, second, levels, PyramidScan.scan(level, pos, levels)), false);
        if (!allowed) {
            ci.cancel();
        }
    }
}
