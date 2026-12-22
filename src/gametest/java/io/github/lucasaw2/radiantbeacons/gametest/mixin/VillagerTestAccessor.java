package io.github.lucasaw2.radiantbeacons.gametest.mixin;

import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** What a villager does when a player starts trading (private in vanilla). */
@Mixin(Villager.class)
public interface VillagerTestAccessor {
    @Invoker("updateSpecialPrices")
    void radiantbeaconsTest$updateSpecialPrices(Player player);
}
