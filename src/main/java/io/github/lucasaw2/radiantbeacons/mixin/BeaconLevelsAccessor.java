package io.github.lucasaw2.radiantbeacons.mixin;

import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Reads the pyramid level a beacon has measured (vanilla keeps it private). Works on the client too. */
@Mixin(BeaconBlockEntity.class)
public interface BeaconLevelsAccessor {
    @Accessor("levels")
    int radiantbeacons$levels();
}
