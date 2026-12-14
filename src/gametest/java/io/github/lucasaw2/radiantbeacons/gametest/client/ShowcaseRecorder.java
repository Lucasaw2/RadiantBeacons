package io.github.lucasaw2.radiantbeacons.gametest.client;

import com.mojang.blaze3d.platform.NativeImage;
import io.github.lucasaw2.radiantbeacons.RadiantBeacons;
import io.github.lucasaw2.radiantbeacons.beacon.BeaconInfo;
import io.github.lucasaw2.radiantbeacons.beacon.Mineral;
import io.github.lucasaw2.radiantbeacons.beacon.PyramidScan;
import io.github.lucasaw2.radiantbeacons.client.BeaconScreenAccess;
import io.github.lucasaw2.radiantbeacons.client.RangePreview;
import net.minecraft.network.chat.Component;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Films the pictures of the CurseForge page in the real game (only with -Dradiantbeacons.showcase=true, see the
 * "recordShowcase" run): a mixed 5-layer pyramid, the beacon screen, the range preview, a villager discount and a
 * GIF of crops growing inside and outside the zone. The game is always muted.
 * Pictures: runs/showcase/screenshots/*.png, GIF frames: runs/showcase/frames/<clip>/f0000.png (tools/make_gifs.sh).
 */
@EventBusSubscriber(modid = RadiantBeacons.MOD_ID, value = Dist.CLIENT)
public final class ShowcaseRecorder {
    private static final boolean ENABLED = Boolean.getBoolean("radiantbeacons.showcase");
    private static final ExecutorService WRITER = Executors.newSingleThreadExecutor(task -> {
        // A daemon thread, so the game can close when the recording ends
        Thread thread = new Thread(task, "Showcase frame writer");
        thread.setDaemon(true);
        return thread;
    });

    private record Step(String name, int waitAfter, Runnable action) {
    }

    private static final Deque<Step> STEPS = new ArrayDeque<>();
    private static boolean worldRequested;
    private static boolean muted;
    private static int ticksInWorld;
    private static int wait;

    // Scene, set once the world is loaded
    private static BlockPos origin;
    private static BlockPos beacon;
    private static int borderX;
    private static BlockPos plains;

    // GIF recording
    private static String clip;
    private static int clipEvery;
    private static int clipTicksLeft;
    private static int frame;

    private ShowcaseRecorder() {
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
            String id = "showcase_" + System.currentTimeMillis();
            LevelSettings settings = new LevelSettings(id, GameType.CREATIVE,
                    new LevelSettings.DifficultySettings(Difficulty.PEACEFUL, false, false), true, WorldDataConfiguration.DEFAULT);
            mc.createWorldOpenFlows().createFreshLevel(id, settings, new WorldOptions(Long.getLong("radiantbeacons.seed", 4242L), true, false),
                    registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.NORMAL).value().createWorldDimensions(),
                    mc.gui.screen());
            return;
        }
        if (mc.player == null || mc.level == null) {
            return;
        }
        if (ticksInWorld++ == 0) {
            mc.options.pauseOnLostFocus = false;
            mc.options.tutorialStep = net.minecraft.client.tutorial.TutorialSteps.NONE;
            mc.options.fov().set(75);
            plan();
        }
        if (mc.gui.screen() instanceof PauseScreen) {
            mc.gui.setScreen(null);
        }
        if (clip != null) {
            recordFrame(mc);
            return;
        }
        if (ticksInWorld < 100 || wait-- > 0) {
            return;
        }
        Step step = STEPS.poll();
        if (step == null) {
            return;
        }
        try {
            RadiantBeacons.LOGGER.info("[Showcase] {}", step.name());
            step.action().run();
        } catch (Throwable t) {
            RadiantBeacons.LOGGER.error("[Showcase] step {} failed", step.name(), t);
        }
        wait = step.waitAfter();
    }

    // ------------------------------------------------------------------ the film

    private static void plan() {
        step("setup", 20, () -> {
            command("time set 2500");
            command("weather clear");
            command("gamerule advance_time false");
            command("gamerule advance_weather false");
            command("effect give @s minecraft:invisibility infinite 0 true");
        });
        // Go to the nearest plains: the scene looks better there than in snow or mountains
        step("find plains", 120, () -> onServer(level -> {
            BlockPos spawn = Minecraft.getInstance().player.blockPosition();
            var found = level.findClosestBiome3d(biome -> biome.is(Biomes.PLAINS), spawn, 6400, 32, 64);
            plains = found == null ? spawn : found.getFirst();
            level.getChunk(plains);
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, plains.getX(), plains.getZ());
            RadiantBeacons.LOGGER.info("[Showcase] plains at {} (ground {})", plains, y);
            Minecraft.getInstance().execute(() -> tp(plains.getX() + 0.5, y + 20, plains.getZ() + 0.5, 0, 0));
        }));
        step("build the scene", 60, () -> onServer(level -> {
            BlockPos spawn = plains;
            int ground = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, spawn.getX(), spawn.getZ());
            origin = new BlockPos(spawn.getX(), ground, spawn.getZ());
            flatten(level, origin, 16);
            beacon = pyramid(level, origin);
        }));
        // The beacon measures its pyramid every 4 seconds
        step("wait for the beacon", 120, () -> { });
        step("report the pyramid", 1, () -> onServer(level -> {
            BeaconInfo info = BeaconInfo.of(level, beacon);
            var shares = PyramidScan.scan(level, beacon, 5);
            RadiantBeacons.LOGGER.info("[Showcase] beacon {} shares {}", info, shares);
            borderX = (int) Math.round(info.area().maxX);
        }));

        // 1. The pyramid and its beam
        step("hero view", 40, () -> {
            // Saplings and sticks dropped while flattening
            command("kill @e[type=item]");
            hideGui(true);
            tp(origin.getX() + 9.5, origin.getY() + 2, origin.getZ() + 14.5, 147, -16);
        });
        shot("pyramid");
        step("hero view 2", 40, () -> tp(origin.getX() - 11.5, origin.getY() + 7, origin.getZ() - 9.5, -48, 8));
        shot("pyramid_top");

        // 2. The beacon screen with the Netherite tab
        step("stand next to the beacon", 10, () -> {
            hideGui(false);
            tp(beacon.getX() + 0.5, beacon.getY(), beacon.getZ() + 1.9, 180, 39);
        });
        step("open the beacon", 20, () -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.hitResult instanceof BlockHitResult hit) {
                mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit);
            }
        });
        step("pick Night Vision", 10, () -> {
            Minecraft.getInstance().gui.hud.setOverlayMessage(Component.empty(), false);
            if (Minecraft.getInstance().gui.screen() instanceof BeaconScreenAccess access) {
                access.radiantbeacons$selectPrimary(MobEffects.NIGHT_VISION);
            }
        });
        step("hide the range text", 1, () -> Minecraft.getInstance().gui.hud.setOverlayMessage(Component.empty(), false));
        shot("beacon_screen");
        step("hover the stats", 10, MouseMover::moveToBeaconStats);
        shot("beacon_stats");
        step("mouse away", 2, () -> MouseMover.moveTo(0, 0));
        step("close", 10, () -> Minecraft.getInstance().player.closeContainer());

        // 3. The range preview, seen from above
        step("look at the beacon", 10, () -> tp(beacon.getX() + 0.5, beacon.getY(), beacon.getZ() + 1.9, 180, 39));
        step("fly up", 30, () -> tp(origin.getX() + 0.5, origin.getY() + 45, origin.getZ() + 100.5, 180, 24));
        step("show the range text", 2, () -> {
            BeaconInfo info = RangePreview.shown();
            if (info != null) {
                Minecraft.getInstance().gui.hud.setOverlayMessage(RangePreview.message(info), false);
            }
        });
        shot("range_preview");

        // 4. A villager in the zone gives a discount
        step("villager", 30, () -> {
            command("summon minecraft:villager " + (origin.getX() + 0.5) + " " + origin.getY() + " " + (origin.getZ() + 9.5)
                    + " {NoAI:1b,Rotation:[180f,0f],VillagerData:{profession:\"minecraft:farmer\",level:2,type:\"minecraft:plains\"},"
                    + "Offers:{Recipes:[{buy:{id:\"minecraft:emerald\",count:10},sell:{id:\"minecraft:golden_carrot\",count:4},maxUses:12},"
                    + "{buy:{id:\"minecraft:emerald\",count:5},sell:{id:\"minecraft:cake\",count:1},maxUses:12},"
                    + "{buy:{id:\"minecraft:wheat\",count:20},sell:{id:\"minecraft:emerald\",count:1},maxUses:16}]}}");
            tp(origin.getX() + 0.5, origin.getY(), origin.getZ() + 11.3, 180, 10);
        });
        step("trade", 20, () -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.hitResult instanceof EntityHitResult hit) {
                mc.gameMode.interact(mc.player, hit.getEntity(), hit, InteractionHand.MAIN_HAND);
            } else {
                RadiantBeacons.LOGGER.error("[Showcase] not looking at the villager: {}", mc.hitResult);
            }
        });
        shot("villager_discount");
        step("close", 10, () -> Minecraft.getInstance().player.closeContainer());

        // 5. Crops inside (left) and outside (right) the zone, sped up
        step("build the fields", 40, () -> onServer(level -> fields(level)));
        step("crops view", 40, () -> {
            hideGui(true);
            command("gamerule random_tick_speed 40");
            tp(borderX + 0.5, origin.getY() + 9, origin.getZ() + 9.5, 180, 50);
        });
        shot("crops_start");
        step("film the crops", 5, () -> startClip("crops", 10, 1400));
        shot("crops_end");
        step("quit", 0, () -> {
            WRITER.shutdown();
            try {
                WRITER.awaitTermination(30, java.util.concurrent.TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            Minecraft.getInstance().stop();
        });
    }

    // ------------------------------------------------------------------ building (server side)

    private static void flatten(ServerLevel level, BlockPos center, int radius) {
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                for (int y = -6; y <= 40; y++) {
                    BlockState state = y < -1 ? Blocks.DIRT.defaultBlockState()
                            : y == -1 ? Blocks.GRASS_BLOCK.defaultBlockState() : Blocks.AIR.defaultBlockState();
                    level.setBlock(center.offset(x, y, z), state, Block.UPDATE_CLIENTS);
                }
            }
        }
    }

    /** A 5-layer pyramid of mixed minerals (always the same mix); returns the beacon position. */
    private static BlockPos pyramid(ServerLevel level, BlockPos base) {
        Random random = new Random(11);
        Block[] minerals = {Blocks.IRON_BLOCK, Blocks.GOLD_BLOCK, Blocks.EMERALD_BLOCK, Blocks.DIAMOND_BLOCK, Blocks.NETHERITE_BLOCK};
        int[] weights = {30, 15, 20, 10, 25};
        for (int layer = 5; layer >= 1; layer--) {
            int y = 5 - layer;
            for (int x = -layer; x <= layer; x++) {
                for (int z = -layer; z <= layer; z++) {
                    int roll = random.nextInt(100);
                    int i = 0;
                    while (roll >= weights[i]) {
                        roll -= weights[i++];
                    }
                    level.setBlock(base.offset(x, y, z), minerals[i].defaultBlockState(), Block.UPDATE_ALL);
                }
            }
        }
        BlockPos beaconPos = base.above(5);
        level.setBlock(beaconPos, Blocks.BEACON.defaultBlockState(), Block.UPDATE_ALL);
        return beaconPos;
    }

    /** Two wheat fields on each side of the zone border, with a path on the border. */
    private static void fields(ServerLevel level) {
        BlockPos center = new BlockPos(borderX, origin.getY(), origin.getZ());
        flatten(level, center, 12);
        int y = origin.getY() - 1;
        for (int x = borderX - 9; x <= borderX + 8; x++) {
            for (int z = origin.getZ() - 4; z <= origin.getZ() + 4; z++) {
                BlockPos pos = new BlockPos(x, y, z);
                if (x == borderX - 1 || x == borderX) {
                    level.setBlock(pos, Blocks.DIRT_PATH.defaultBlockState(), Block.UPDATE_CLIENTS);
                } else if (z == origin.getZ()) {
                    level.setBlock(pos, Blocks.WATER.defaultBlockState(), Block.UPDATE_ALL);
                } else {
                    level.setBlock(pos, Blocks.FARMLAND.defaultBlockState().setValue(FarmlandBlock.MOISTURE, 7), Block.UPDATE_CLIENTS);
                    level.setBlock(pos.above(), Blocks.WHEAT.defaultBlockState(), Block.UPDATE_CLIENTS);
                }
            }
        }
    }

    private static void onServer(java.util.function.Consumer<ServerLevel> action) {
        var server = Minecraft.getInstance().getSingleplayerServer();
        server.executeBlocking(() -> action.accept(server.overworld()));
    }

    // ------------------------------------------------------------------ plumbing

    private static void step(String name, int waitAfter, Runnable action) {
        STEPS.add(new Step(name, waitAfter, action));
    }

    private static void command(String command) {
        Minecraft.getInstance().player.connection.sendCommand(command);
    }

    private static void tp(double x, double y, double z, float yaw, float pitch) {
        var player = Minecraft.getInstance().player;
        player.getAbilities().flying = true;
        player.onUpdateAbilities();
        command("tp @s " + x + " " + y + " " + z + " " + yaw + " " + pitch);
    }

    private static void hideGui(boolean hide) {
        var hud = Minecraft.getInstance().gui.hud;
        if (hud.isHidden() != hide) {
            hud.toggle();
        }
    }

    private static void shot(String name) {
        step("clean before " + name, 4, () -> {
            Minecraft.getInstance().gui.hud.getChat().clearMessages(false);
            Minecraft.getInstance().gui.toastManager().clear();
        });
        step("screenshot " + name, 5, () -> {
            Minecraft mc = Minecraft.getInstance();
            Screenshot.grab(mc.gameDirectory, name + ".png", mc.gameRenderer.mainRenderTarget(), 1, message -> { });
        });
    }

    private static void startClip(String name, int every, int ticks) {
        clip = name;
        clipEvery = every;
        clipTicksLeft = ticks;
        frame = 0;
    }

    private static void recordFrame(Minecraft mc) {
        if (clipTicksLeft-- % clipEvery == 0) {
            Path file = mc.gameDirectory.toPath().resolve("frames").resolve(clip).resolve(String.format("f%04d.png", frame++));
            Screenshot.takeScreenshot(mc.gameRenderer.mainRenderTarget(), image -> WRITER.execute(() -> {
                try (NativeImage img = image) {
                    Files.createDirectories(file.getParent());
                    img.writeToFile(file);
                } catch (Exception e) {
                    RadiantBeacons.LOGGER.error("[Showcase] cannot write {}", file, e);
                }
            }));
        }
        if (clipTicksLeft <= 0) {
            RadiantBeacons.LOGGER.info("[Showcase] clip {}: {} frames", clip, frame);
            clip = null;
        }
    }
}
