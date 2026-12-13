package io.github.lucasaw2.radiantbeacons.mixin;

import io.github.lucasaw2.radiantbeacons.beacon.AreaEffects;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Villager discounts: added after the vanilla ones (reputation, Hero of the Village) when trading starts. */
@Mixin(Villager.class)
public abstract class VillagerMixin {
    @Inject(method = "updateSpecialPrices", at = @At("TAIL"))
    private void radiantbeacons$beaconDiscount(Player player, CallbackInfo ci) {
        AreaEffects.villagerDiscount((Villager) (Object) this);
    }
}
