package io.github.lucasaw2.radiantbeacons.gametest;

import io.github.lucasaw2.radiantbeacons.beacon.AreaEffects;
import io.github.lucasaw2.radiantbeacons.beacon.BeaconAreas;
import io.github.lucasaw2.radiantbeacons.beacon.PyramidScan;
import io.github.lucasaw2.radiantbeacons.config.ModConfigs;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.phys.Vec3;

import java.lang.reflect.Method;

import static io.github.lucasaw2.radiantbeacons.gametest.TestKit.*;

/**
 * The area effects of a level-5 beacon. The beacon's zone is created by calling the same method the beacon calls
 * every 4 seconds, so the tests do not have to wait for it. All zones made by the tests use iron pyramids
 * (strength 1): a zone of another test that reaches this arena gives the same results.
 */
public final class AreaEffectTests {
    /** Outside the 11x11 pyramid, inside the arena. */
    private static final BlockPos CORNER = new BlockPos(13, 1, 13);

    static void init() {
        GameTests.add("level_5_beacon_creates_a_zone", AreaEffectTests::zone);
        GameTests.add("zone_blocks_monster_spawns", AreaEffectTests::spawns);
        GameTests.add("zone_makes_plants_grow_faster", AreaEffectTests::growth);
        GameTests.add("zone_gives_villager_discounts", AreaEffectTests::discounts);
        GameTests.add("emerald_strengthens_area_effects", AreaEffectTests::emerald);
        GameTests.add("disabled_area_effects_do_nothing", AreaEffectTests::disabled);
    }

    /** Builds a 5-layer iron pyramid and records its zone, like the beacon does when it pulses. */
    private static BlockPos ironZone(GameTestHelper helper) {
        pyramid(helper, 5, Blocks.IRON_BLOCK);
        BlockPos beacon = helper.absolutePos(BEACON);
        pulse(helper, beacon, 5);
        return beacon;
    }

    private static void pulse(GameTestHelper helper, BlockPos beacon, int levels) {
        BeaconAreas.update(helper.getLevel(), beacon, levels, PyramidScan.scan(helper.getLevel(), beacon, levels));
    }

    /** Level 5 creates a zone of 90 blocks (60 + 50% for iron); level 4 removes it. */
    private static void zone(GameTestHelper helper) {
        BlockPos beacon = ironZone(helper);
        BeaconAreas.Area area = BeaconAreas.of(helper.getLevel(), beacon);
        check(helper, area != null, "no zone for a level-5 beacon");
        check(helper, area.box().contains(Vec3.atCenterOf(beacon.offset(85, 0, -85))), "the zone does not reach 85 blocks");
        check(helper, !area.box().contains(Vec3.atCenterOf(beacon.offset(95, 0, 0))), "the zone goes past 90 blocks");
        near(helper, 1.0, area.strength(), "strength of an iron zone");
        pulse(helper, beacon, 4);
        check(helper, BeaconAreas.of(helper.getLevel(), beacon) == null, "the zone stays when the beacon drops to level 4");
        helper.succeed();
    }

    private static void spawns(GameTestHelper helper) {
        ironZone(helper);
        BlockPos pos = helper.absolutePos(CORNER);
        check(helper, AreaEffects.blocksSpawn(helper.getLevel(), pos, EntityTypes.ZOMBIE), "a zombie can spawn in the zone");
        check(helper, AreaEffects.blocksSpawn(helper.getLevel(), pos, EntityTypes.CREEPER), "a creeper can spawn in the zone");
        check(helper, !AreaEffects.blocksSpawn(helper.getLevel(), pos, EntityTypes.COW), "a cow cannot spawn in the zone");
        helper.succeed();
    }

    /** Sugar cane gets one age step per random tick: in the zone, it gets 2 (twice as fast). */
    private static void growth(GameTestHelper helper) {
        ironZone(helper);
        helper.setBlock(CORNER, Blocks.SUGAR_CANE);
        randomTick(helper, CORNER);
        int age = helper.getBlockState(CORNER).getValue(SugarCaneBlock.AGE);
        check(helper, age == 2, "sugar cane age after one random tick in the zone: " + age + ", expected 2");
        helper.succeed();
    }

    /** One random tick, as the world gives it (the normal tick, then the beacon's extra ones). */
    private static void randomTick(GameTestHelper helper, BlockPos relative) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(relative);
        level.getBlockState(pos).randomTick(level, pos, level.getRandom());
        AreaEffects.growExtra(level, pos, level.getRandom());
    }

    /** A bread trade for 10 emeralds costs 8 in the zone (20% off). */
    private static void discounts(GameTestHelper helper) {
        ironZone(helper);
        int price = tradePrice(helper, 10);
        check(helper, price == 8, "price in the zone: " + price + " emeralds, expected 8");
        helper.succeed();
    }

    /** Spawns a villager at CORNER with one trade, starts trading and returns the price the player sees. */
    private static int tradePrice(GameTestHelper helper, int baseCost) {
        Villager villager = helper.spawn(EntityTypes.VILLAGER, CORNER);
        MerchantOffers offers = villager.getOffers();
        offers.clear();
        offers.add(new MerchantOffer(new ItemCost(Items.EMERALD, baseCost), new ItemStack(Items.BREAD), 12, 1, 0.05F));
        Player player = helper.makeMockServerPlayer(GameType.SURVIVAL);
        try {
            Method update = Villager.class.getDeclaredMethod("updateSpecialPrices", Player.class);
            update.setAccessible(true);
            update.invoke(villager, player);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        int price = villager.getOffers().getFirst().getCostA().getCount();
        villager.discard();
        return price;
    }

    /** Emerald makes the zone stronger: a full emerald pyramid = strength 2 = 40% discount, crops 3x as fast. */
    private static void emerald(GameTestHelper helper) {
        pyramid(helper, 5, Blocks.EMERALD_BLOCK);
        double strength = BeaconAreas.strength(PyramidScan.scan(helper.getLevel(), helper.absolutePos(BEACON), 5));
        near(helper, 2.0, strength, "strength of a full emerald zone");
        near(helper, 0.4, AreaEffects.discountRate(strength), "discount of a full emerald zone");
        // Half the 3x3 layer in emerald: 4 of 121+81+49+25+9 = 285 blocks
        pyramid(helper, 5, Blocks.IRON_BLOCK);
        helper.setBlock(BEACON.offset(-1, -1, -1), Blocks.EMERALD_BLOCK);
        helper.setBlock(BEACON.offset(1, -1, -1), Blocks.EMERALD_BLOCK);
        helper.setBlock(BEACON.offset(-1, -1, 1), Blocks.EMERALD_BLOCK);
        helper.setBlock(BEACON.offset(1, -1, 1), Blocks.EMERALD_BLOCK);
        near(helper, 1 + 4 / 285.0, BeaconAreas.strength(PyramidScan.scan(helper.getLevel(), helper.absolutePos(BEACON), 5)),
                "strength with 4 emerald blocks");
        helper.succeed();
    }

    /** Each [features.areaEffects] switch turns its effect off (and back on). */
    private static void disabled(GameTestHelper helper) {
        ironZone(helper);
        BlockPos pos = helper.absolutePos(CORNER);
        ModConfigs.NO_MONSTER_SPAWNS.set(false);
        ModConfigs.FASTER_CROPS.set(false);
        ModConfigs.VILLAGER_DISCOUNTS.set(false);
        try {
            check(helper, !AreaEffects.blocksSpawn(helper.getLevel(), pos, EntityTypes.ZOMBIE), "monsters still blocked when disabled");
            helper.setBlock(CORNER, Blocks.SUGAR_CANE);
            randomTick(helper, CORNER);
            check(helper, helper.getBlockState(CORNER).getValue(SugarCaneBlock.AGE) == 1, "plants still grow faster when disabled");
            check(helper, tradePrice(helper, 10) == 10, "villagers still give discounts when disabled");
        } finally {
            ModConfigs.NO_MONSTER_SPAWNS.set(true);
            ModConfigs.FASTER_CROPS.set(true);
            ModConfigs.VILLAGER_DISCOUNTS.set(true);
        }
        ModConfigs.FIFTH_LAYER.set(false);
        try {
            check(helper, !AreaEffects.blocksSpawn(helper.getLevel(), pos, EntityTypes.ZOMBIE), "zones still work without the 5th layer");
        } finally {
            ModConfigs.FIFTH_LAYER.set(true);
        }
        check(helper, AreaEffects.blocksSpawn(helper.getLevel(), pos, EntityTypes.ZOMBIE), "zone not back after enabling again");
        helper.succeed();
    }

    private AreaEffectTests() {
    }
}
