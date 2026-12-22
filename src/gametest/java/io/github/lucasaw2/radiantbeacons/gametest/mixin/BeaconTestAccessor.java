package io.github.lucasaw2.radiantbeacons.gametest.mixin;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Private parts of the beacon the tests need (reflection by name does not work in the real, obfuscated game). */
@Mixin(BeaconBlockEntity.class)
public interface BeaconTestAccessor {
    @Accessor("primaryPower")
    Holder<MobEffect> radiantbeaconsTest$primary();

    @Accessor("primaryPower")
    void radiantbeaconsTest$setPrimary(Holder<MobEffect> effect);

    @Accessor("dataAccess")
    ContainerData radiantbeaconsTest$data();

    @Invoker("updateBase")
    static int radiantbeaconsTest$updateBase(Level level, int x, int y, int z) {
        throw new AssertionError();
    }
}
