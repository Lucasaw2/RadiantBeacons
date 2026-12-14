package io.github.lucasaw2.radiantbeacons.gametest.client;

import io.github.lucasaw2.radiantbeacons.RadiantBeacons;
import io.github.lucasaw2.radiantbeacons.client.BeaconScreenAccess;
import io.github.lucasaw2.radiantbeacons.client.BeaconStatsButton;
import io.github.lucasaw2.radiantbeacons.beacon.BeaconStats;
import io.github.lucasaw2.radiantbeacons.beacon.Mineral;
import io.github.lucasaw2.radiantbeacons.beacon.BeaconInfo;
import io.github.lucasaw2.radiantbeacons.client.NetheriteEffectButton;
import io.github.lucasaw2.radiantbeacons.client.RangePreview;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.BeaconScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Automatic test of the real client (only with -Dradiantbeacons.autotest=true, see the "clientAutoTest" run).
 * It creates a flat creative world, builds a beacon pyramid with netherite, opens the beacon screen for real and
 * checks the Netherite panel (unlocked with 22% netherite, locked with 11%), with screenshots.
 * The game is always muted. Results: runs/autotest/autotest/report.txt and runs/autotest/screenshots/*.png
 */
@EventBusSubscriber(modid = RadiantBeacons.MOD_ID, value = Dist.CLIENT)
public final class ClientAutoTest {
    private static final boolean ENABLED = Boolean.getBoolean("radiantbeacons.autotest");

    private record Step(String name, int waitAfter, Runnable action) {
    }

    private static final Deque<Step> STEPS = new ArrayDeque<>();
    private static final List<String> REPORT = new ArrayList<>();
    private static boolean worldRequested;
    private static boolean muted;
    private static int ticksInWorld;
    private static int wait;
    private static int failures;

    /** The beacon of the test, on a 3x3 pyramid; the player stands 3 blocks north of it, looking at it. */
    private static final String BEACON = "0 -59 5";

    private ClientAutoTest() {
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        if (!ENABLED) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (!muted) {
            muted = true;
            mc.options.getSoundSourceOptionInstance(SoundSource.MASTER).set(0.0);
            mc.options.save();
        }
        if (!worldRequested && mc.gui.screen() instanceof TitleScreen) {
            worldRequested = true;
            createWorld(mc);
            return;
        }
        if (mc.player == null || mc.level == null) {
            return;
        }
        if (ticksInWorld++ == 0) {
            mc.options.pauseOnLostFocus = false;
            mc.options.tutorialStep = net.minecraft.client.tutorial.TutorialSteps.NONE;
            plan();
        }
        if (mc.gui.screen() instanceof PauseScreen) {
            mc.gui.setScreen(null);
        }
        if (ticksInWorld < 100 || wait-- > 0) {
            return;
        }
        Step step = STEPS.poll();
        if (step == null) {
            return;
        }
        try {
            step.action().run();
        } catch (Throwable t) {
            fail(step.name() + " crashed: " + t);
            RadiantBeacons.LOGGER.error("[AutoTest] step {} failed", step.name(), t);
        }
        wait = step.waitAfter();
    }

    private static void createWorld(Minecraft mc) {
        String id = "autotest_" + System.currentTimeMillis();
        LevelSettings settings = new LevelSettings(id, GameType.CREATIVE,
                new LevelSettings.DifficultySettings(Difficulty.PEACEFUL, false, false), true, WorldDataConfiguration.DEFAULT);
        mc.createWorldOpenFlows().createFreshLevel(id, settings, new WorldOptions(12345L, false, false),
                registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT).value().createWorldDimensions(),
                mc.gui.screen());
    }

    // ------------------------------------------------------------------ the test

    private static void plan() {
        info("Radiant Beacons client auto-test");
        step("setup", 20, () -> {
            command("time set noon");
            command("weather clear");
        });
        step("build pyramid (2 netherite of 9)", 20, () -> {
            command("fill -1 -60 4 1 -60 6 minecraft:iron_block");
            command("setblock -1 -60 4 minecraft:netherite_block");
            command("setblock 0 -60 4 minecraft:netherite_block");
            command("setblock " + BEACON + " minecraft:beacon");
            command("tp @s 0.5 -60 2.5 0 2");
        });
        // The beacon measures its pyramid every 4 seconds
        step("wait for the beacon", 100, () -> { });
        openBeacon("unlocked");
        step("check unlocked", 5, () -> {
            List<NetheriteEffectButton> buttons = netheriteButtons();
            check(buttons.size() == 4, "the beacon screen shows 4 netherite buttons (" + buttons.size() + ")");
            check(!buttons.isEmpty() && buttons.stream().allMatch(b -> b.active), "netherite buttons are clickable with 22% netherite");
            if (Minecraft.getInstance().gui.screen() instanceof BeaconScreenAccess access) {
                access.radiantbeacons$selectPrimary(MobEffects.NIGHT_VISION);
            }
        });
        shot("beacon_netherite_unlocked");
        step("check stats", 10, () -> {
            BeaconStatsButton button = statsButton();
            check(button != null, "the beacon screen shows the stats \"i\"");
            BeaconStats stats = button == null ? null : button.shown();
            check(stats != null && stats.levels() == 1, "the stats show level 1 (" + stats + ")");
            check(stats != null && Math.abs(stats.shares().get(Mineral.NETHERITE) - 2 / 9.0) < 1e-6,
                    "the stats show 22% netherite");
            check(stats != null && Math.round(stats.range()) == 28, "the stats show range 28 (20 + 39% iron)");
            MouseMover.moveToBeaconStats();
        });
        shot("beacon_stats");
        step("mouse away", 2, () -> MouseMover.moveTo(0, 0));
        step("close", 5, () -> Minecraft.getInstance().player.closeContainer());
        step("remove one netherite (1 of 9)", 100, () -> command("setblock 0 -60 4 minecraft:iron_block"));
        openBeacon("locked");
        step("check locked", 5, () -> {
            List<NetheriteEffectButton> buttons = netheriteButtons();
            check(buttons.size() == 4 && buttons.stream().noneMatch(b -> b.active), "netherite buttons are locked with 11% netherite");
        });
        shot("beacon_netherite_locked");
        step("close", 5, () -> Minecraft.getInstance().player.closeContainer());
        // The effect itself, given by the beacon (set like a confirmed menu choice)
        step("put netherite back and pick Night Vision", 200, () -> {
            command("setblock 0 -60 4 minecraft:netherite_block");
            command("data merge block " + BEACON + " {primary_effect:\"minecraft:night_vision\"}");
        });
        step("check night vision", 5, () -> check(Minecraft.getInstance().player.hasEffect(MobEffects.NIGHT_VISION),
                "the beacon gives Night Vision to the player"));
        // Range preview on a 5-layer emerald pyramid (range 60, area effects)
        step("build level-5 pyramid", 20, () -> {
            for (int layer = 1; layer <= 5; layer++) {
                command("fill " + (40 - layer) + " " + (-55 - layer) + " " + (40 - layer) + " " + (40 + layer) + " " + (-55 - layer) + " " + (40 + layer) + " minecraft:emerald_block");
            }
            command("setblock 40 -55 40 minecraft:beacon");
            command("tp @s 40.5 -55 41.5 180 48");
        });
        step("wait for the beacon (level 5)", 100, () -> { });
        step("look at the level-5 beacon", 10, () -> command("tp @s 40.5 -55 41.5 180 48"));
        step("check preview", 2, () -> {
            BeaconInfo info = RangePreview.shown();
            check(info != null && info.levels() == 5 && Math.round(info.range()) == 60 && info.areaEffects(),
                    "the range preview shows level 5, 60 blocks, area effects (" + info + ")");
        });
        shot("range_preview_text");
        step("view from above", 40, () -> command("tp @s 40.5 120 40.5 0 90"));
        shot("range_preview_above");
        step("walk to the border", 40, () -> command("tp @s 94.5 -60 40.5 -90 25"));
        shot("range_preview_border");
        step("report", 5, ClientAutoTest::writeReport);
        step("quit", 0, () -> Minecraft.getInstance().stop());
    }

    /** Looks at the beacon and right-clicks it, like a player. */
    private static void openBeacon(String label) {
        step("look at beacon (" + label + ")", 5, () -> command("tp @s 0.5 -60 2.5 0 2"));
        step("open beacon (" + label + ")", 20, () -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.hitResult instanceof BlockHitResult hit) {
                mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit);
            }
        });
        step("check screen (" + label + ")", 5, () ->
                check(Minecraft.getInstance().gui.screen() instanceof BeaconScreen, "the beacon screen opens (" + label + ")"));
    }

    private static BeaconStatsButton statsButton() {
        if (Minecraft.getInstance().gui.screen() instanceof BeaconScreen screen) {
            for (var child : screen.children()) {
                if (child instanceof BeaconStatsButton button) {
                    return button;
                }
            }
        }
        return null;
    }

    private static List<NetheriteEffectButton> netheriteButtons() {
        List<NetheriteEffectButton> buttons = new ArrayList<>();
        if (Minecraft.getInstance().gui.screen() instanceof BeaconScreen screen) {
            screen.children().forEach(child -> {
                if (child instanceof NetheriteEffectButton button) {
                    buttons.add(button);
                }
            });
        }
        return buttons;
    }

    // ------------------------------------------------------------------ plumbing

    private static void step(String name, int waitAfter, Runnable action) {
        STEPS.add(new Step(name, waitAfter, action));
    }

    private static void command(String command) {
        Minecraft.getInstance().player.connection.sendCommand(command);
    }

    private static void shot(String name) {
        step("clean before " + name, 4, () -> {
            Minecraft.getInstance().gui.hud.getChat().clearMessages(false);
            Minecraft.getInstance().gui.toastManager().clear();
        });
        step("screenshot " + name, 5, () -> {
            Minecraft mc = Minecraft.getInstance();
            Screenshot.grab(mc.gameDirectory, name + ".png", mc.gameRenderer.mainRenderTarget(), 1, message -> info("screenshot " + name + ".png"));
        });
    }

    private static void check(boolean ok, String message) {
        if (ok) {
            REPORT.add("PASS  " + message);
            RadiantBeacons.LOGGER.info("[AutoTest] PASS {}", message);
        } else {
            fail(message);
        }
    }

    private static void fail(String message) {
        failures++;
        REPORT.add("FAIL  " + message);
        RadiantBeacons.LOGGER.error("[AutoTest] FAIL {}", message);
    }

    private static void info(String message) {
        REPORT.add("INFO  " + message);
        RadiantBeacons.LOGGER.info("[AutoTest] {}", message);
    }

    private static void writeReport() {
        REPORT.add(failures == 0 ? "RESULT: all checks passed" : "RESULT: " + failures + " check(s) failed");
        try {
            Path out = Minecraft.getInstance().gameDirectory.toPath().resolve("autotest");
            Files.createDirectories(out);
            Files.write(out.resolve("report.txt"), REPORT);
        } catch (IOException e) {
            RadiantBeacons.LOGGER.error("[AutoTest] cannot write report", e);
        }
    }
}
