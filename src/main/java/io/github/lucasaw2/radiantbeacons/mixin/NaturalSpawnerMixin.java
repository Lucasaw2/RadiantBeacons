package io.github.lucasaw2.radiantbeacons.mixin;

import io.github.lucasaw2.radiantbeacons.beacon.AreaEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.chunk.ChunkGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** No monster spawns: a natural spawn position inside a level-5 beacon's zone is refused for monsters. */
@Mixin(NaturalSpawner.class)
public abstract class NaturalSpawnerMixin {
    @Inject(method = "isValidSpawnPostitionForType", at = @At("HEAD"), cancellable = true)
    private static void radiantbeacons$noMonstersNearBeacon(ServerLevel level, MobCategory category, StructureManager structureManager,
                                                           ChunkGenerator generator, MobSpawnSettings.SpawnerData spawnerData,
                                                           BlockPos.MutableBlockPos pos, double nearestPlayerDistanceSqr,
                                                           CallbackInfoReturnable<Boolean> cir) {
        if (AreaEffects.blocksSpawn(level, pos, spawnerData.type())) {
            cir.setReturnValue(false);
        }
    }
}
