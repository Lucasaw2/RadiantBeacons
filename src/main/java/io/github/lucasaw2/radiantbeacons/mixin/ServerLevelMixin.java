package io.github.lucasaw2.radiantbeacons.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.lucasaw2.radiantbeacons.beacon.AreaEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Faster crops: after its normal random tick, a plant in a level-5 beacon's zone gets extra ones. */
@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {
    @WrapOperation(method = "tickChunk", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;randomTick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;)V"))
    private void radiantbeacons$growFaster(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, Operation<Void> original) {
        original.call(state, level, pos, random);
        AreaEffects.growExtra(level, pos, random);
    }
}
