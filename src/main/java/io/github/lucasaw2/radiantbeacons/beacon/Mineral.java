package io.github.lucasaw2.radiantbeacons.beacon;

import io.github.lucasaw2.radiantbeacons.RadiantBeacons;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * The five minerals of a beacon pyramid. Each one is a block tag (data/radiantbeacons/tags/block/beacon_minerals/),
 * so blocks from other mods (steel, silver, ruby...) count too.
 * Order matters: a block in several tags counts as the most precious one.
 */
public enum Mineral {
    NETHERITE, DIAMOND, EMERALD, GOLD, IRON;

    public final TagKey<Block> tag = TagKey.create(Registries.BLOCK, RadiantBeacons.id("beacon_minerals/" + name().toLowerCase()));

    /** The mineral of this block, or null for a base block that is none of them. */
    public static @Nullable Mineral of(BlockState state) {
        for (Mineral mineral : values()) {
            if (state.is(mineral.tag)) {
                return mineral;
            }
        }
        return null;
    }
}
