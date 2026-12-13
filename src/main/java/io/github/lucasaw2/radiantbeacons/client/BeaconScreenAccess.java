package io.github.lucasaw2.radiantbeacons.client;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;

/** Lets the netherite buttons choose the primary effect of the vanilla beacon screen (see BeaconScreenMixin). */
public interface BeaconScreenAccess {
    void radiantbeacons$selectPrimary(Holder<MobEffect> effect);
}
