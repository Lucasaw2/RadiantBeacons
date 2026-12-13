package io.github.lucasaw2.radiantbeacons.beacon;

import io.github.lucasaw2.radiantbeacons.RadiantBeacons;
import io.github.lucasaw2.radiantbeacons.config.ModConfigs;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The three area effects of a level-5 beacon. Each one is called by a small mixin and has its own config switch.
 */
public final class AreaEffects {
    /** Plants that grow faster in a beacon's zone (data/radiantbeacons/tags/block/area_growth.json). */
    public static final TagKey<Block> AREA_GROWTH = TagKey.create(Registries.BLOCK, RadiantBeacons.id("area_growth"));

    private AreaEffects() {
    }

    /** No monster spawns: true when this natural spawn must not happen. Spawners and spawn eggs still work. */
    public static boolean blocksSpawn(Level level, BlockPos pos, EntityType<?> type) {
        return ModConfigs.noMonsterSpawns()
                && type.getCategory() == MobCategory.MONSTER
                && BeaconAreas.find(level, pos) != null;
    }

    /**
     * Faster crops: called after a plant got its normal random tick. It gets extra ones (1 extra by default = twice
     * as fast, more with emerald). A fraction becomes a chance: 1.5 = one extra tick, plus a second one half the time.
     */
    public static void growExtra(ServerLevel level, BlockPos pos, RandomSource random) {
        if (!ModConfigs.fasterCrops() || !level.getBlockState(pos).is(AREA_GROWTH)) {
            return;
        }
        BeaconAreas.Area area = BeaconAreas.find(level, pos);
        if (area == null) {
            return;
        }
        double extra = ModConfigs.cropGrowthBonus() * area.strength();
        int ticks = (int) extra;
        if (random.nextDouble() < extra - ticks) {
            ticks++;
        }
        for (int i = 0; i < ticks; i++) {
            BlockState state = level.getBlockState(pos);
            if (!state.is(AREA_GROWTH) || !state.isRandomlyTicking()) {
                return;
            }
            state.randomTick(level, pos, random);
        }
    }

    /** Villager discounts: called when a player starts trading, after the vanilla discounts (reputation, hero). */
    public static void villagerDiscount(Villager villager) {
        if (!ModConfigs.villagerDiscounts()) {
            return;
        }
        BeaconAreas.Area area = BeaconAreas.find(villager.level(), villager.blockPosition());
        if (area == null) {
            return;
        }
        double rate = discountRate(area.strength());
        for (MerchantOffer offer : villager.getOffers()) {
            int reduction = (int) Math.floor(rate * offer.getBaseCostA().getCount());
            offer.addToSpecialPriceDiff(-Math.max(reduction, 1));
        }
    }

    /** Share of the price taken off: 20% by default, 40% with a full emerald pyramid, never more than 90%. */
    public static double discountRate(double strength) {
        return Math.min(0.9, ModConfigs.villagerDiscount() * strength);
    }
}
