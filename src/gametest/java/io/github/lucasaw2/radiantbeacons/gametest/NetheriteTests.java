package io.github.lucasaw2.radiantbeacons.gametest;

import io.github.lucasaw2.radiantbeacons.beacon.MineralShares;
import io.github.lucasaw2.radiantbeacons.beacon.NetheriteEffects;
import io.github.lucasaw2.radiantbeacons.beacon.PyramidScan;
import io.github.lucasaw2.radiantbeacons.config.ModConfigs;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.BeaconMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.lang.reflect.Field;
import java.util.Optional;

import static io.github.lucasaw2.radiantbeacons.gametest.TestKit.*;

/** Netherite: 20% of the pyramid unlocks Night Vision, Fire Resistance, Slow Falling and Saturation. */
public final class NetheriteTests {
    private static final Field DATA = field(BeaconBlockEntity.class, "dataAccess");
    private static final Field PRIMARY = field(BeaconBlockEntity.class, "primaryPower");

    static void init() {
        GameTests.add("netherite_effects_need_20_percent", NetheriteTests::threshold);
        GameTests.add("netherite_effect_combinations", NetheriteTests::combinations);
        GameTests.add("beacon_menu_accepts_netherite_effect", NetheriteTests::menu);
        GameTests.add("netherite_effect_is_saved", NetheriteTests::saved);
        GameTests.add("beacon_gives_netherite_effect", NetheriteTests::realBeacon);
    }

    /** A 3x3 pyramid of iron with `netherite` netherite blocks in it. */
    private static MineralShares pyramidWithNetherite(GameTestHelper helper, int netherite) {
        pyramid(helper, 1, Blocks.IRON_BLOCK);
        for (int i = 0; i < netherite; i++) {
            helper.setBlock(BEACON.offset(i % 3 - 1, -1, i / 3 - 1), Blocks.NETHERITE_BLOCK);
        }
        return PyramidScan.scan(helper.getLevel(), helper.absolutePos(BEACON), 1);
    }

    /** 2 of 9 blocks (22%) unlock the effects, 1 of 9 (11%) does not; nothing when the feature is off. */
    private static void threshold(GameTestHelper helper) {
        check(helper, !NetheriteEffects.validate(MobEffects.NIGHT_VISION, null, 1, pyramidWithNetherite(helper, 1)),
                "Night Vision allowed with 11% netherite");
        MineralShares enough = pyramidWithNetherite(helper, 2);
        for (Holder<MobEffect> effect : NetheriteEffects.EFFECTS) {
            check(helper, NetheriteEffects.validate(effect, null, 1, enough), effect.getRegisteredName() + " refused with 22% netherite");
        }
        ModConfigs.NETHERITE_EFFECTS.set(false);
        try {
            check(helper, !NetheriteEffects.validate(MobEffects.NIGHT_VISION, null, 1, enough), "allowed while disabled");
            check(helper, NetheriteEffects.allowedPrimary(MobEffects.NIGHT_VISION, enough) == null, "still given while disabled");
        } finally {
            ModConfigs.NETHERITE_EFFECTS.set(true);
        }
        check(helper, NetheriteEffects.allowedPrimary(MobEffects.MOVEMENT_SPEED, enough) == MobEffects.MOVEMENT_SPEED, "a vanilla effect was blocked");
        helper.succeed();
    }

    /** Like vanilla primary effects: with Regeneration or their own level II, at level 4 only. */
    private static void combinations(GameTestHelper helper) {
        MineralShares shares = pyramidWithNetherite(helper, 9);
        check(helper, NetheriteEffects.validate(MobEffects.SATURATION, MobEffects.REGENERATION, 4, shares), "Saturation + Regeneration refused");
        check(helper, NetheriteEffects.validate(MobEffects.SATURATION, MobEffects.SATURATION, 4, shares), "Saturation II refused");
        check(helper, !NetheriteEffects.validate(MobEffects.SATURATION, MobEffects.REGENERATION, 3, shares), "secondary allowed at level 3");
        check(helper, !NetheriteEffects.validate(MobEffects.SATURATION, MobEffects.MOVEMENT_SPEED, 4, shares), "Speed allowed as secondary");
        check(helper, !NetheriteEffects.validate(MobEffects.MOVEMENT_SPEED, MobEffects.NIGHT_VISION, 4, shares), "Night Vision allowed as secondary");
        helper.succeed();
    }

    private static ContainerData data(BeaconBlockEntity beacon) {
        try {
            return (ContainerData) DATA.get(beacon);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    private static Holder<?> primary(BlockEntity beacon) {
        try {
            return (Holder<?>) PRIMARY.get(beacon);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    /** What the server does when a player picks an effect and clicks the green tick. */
    private static boolean confirm(GameTestHelper helper, Holder<MobEffect> effect) {
        BeaconBlockEntity beacon = helper.<BeaconBlockEntity>getBlockEntity(BEACON);
        ContainerData data = data(beacon);
        data.set(0, 1); // level 1, without waiting for the beacon's own check
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        BeaconMenu menu = new BeaconMenu(0, player.getInventory(), data,
                ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(BEACON)));
        menu.getSlot(0).set(new ItemStack(Items.IRON_INGOT));
        menu.updateEffects(Optional.of(effect), Optional.empty());
        // Accepted = the payment was taken
        return menu.getSlot(0).getItem().isEmpty();
    }

    private static void menu(GameTestHelper helper) {
        pyramidWithNetherite(helper, 1);
        check(helper, !confirm(helper, MobEffects.FIRE_RESISTANCE), "the menu accepts Fire Resistance with 11% netherite");
        pyramidWithNetherite(helper, 2);
        check(helper, confirm(helper, MobEffects.FIRE_RESISTANCE), "the menu refuses Fire Resistance with 22% netherite");
        Holder<?> kept = primary(helper.<BeaconBlockEntity>getBlockEntity(BEACON));
        check(helper, MobEffects.FIRE_RESISTANCE.equals(kept), "the beacon did not keep Fire Resistance: " + kept);
        check(helper, confirm(helper, MobEffects.MOVEMENT_SPEED), "the menu refuses a vanilla effect");
        helper.succeed();
    }

    /** The netherite effect is still there after the beacon is saved and loaded again. */
    private static void saved(GameTestHelper helper) {
        pyramidWithNetherite(helper, 2);
        setPrimary(helper, MobEffects.SLOW_FALLING);
        BeaconBlockEntity beacon = helper.<BeaconBlockEntity>getBlockEntity(BEACON);
        var registries = helper.getLevel().registryAccess();
        BlockEntity loaded = BlockEntity.loadStatic(beacon.getBlockPos(), beacon.getBlockState(),
                beacon.saveWithFullMetadata(registries), registries);
        check(helper, loaded != null && MobEffects.SLOW_FALLING.equals(primary(loaded)),
                "Slow Falling was lost when loading the beacon again");
        helper.succeed();
    }

    /** A real beacon with 22% netherite gives Night Vision, for at least 15 s so it never blinks. */
    private static void realBeacon(GameTestHelper helper) {
        pyramidWithNetherite(helper, 2);
        setPrimary(helper, MobEffects.NIGHT_VISION);
        ServerPlayer player = playerAt(helper, BEACON.offset(2, 1, -2));
        helper.succeedWhen(() -> {
            MobEffectInstance effect = player.getEffect(MobEffects.NIGHT_VISION);
            check(helper, effect != null, "the player has no Night Vision yet");
            check(helper, effect.getDuration() > 12 * 20, "Night Vision lasts only " + effect.getDuration() + " ticks");
            remove(helper, player);
        });
    }

    private NetheriteTests() {
    }
}
