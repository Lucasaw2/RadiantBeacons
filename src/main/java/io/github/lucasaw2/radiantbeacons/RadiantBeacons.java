package io.github.lucasaw2.radiantbeacons;

import com.mojang.logging.LogUtils;
import io.github.lucasaw2.radiantbeacons.config.ModConfigs;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;

/**
 * Main mod class. NeoForge creates it once when the game starts.
 * <p>
 * Porting note: only this class, {@code config/ModConfigs} and the {@code client} package use NeoForge classes.
 * The beacon logic itself only uses Minecraft classes and mixins, so it can be shared with a Fabric version.
 */
@Mod(RadiantBeacons.MOD_ID)
public class RadiantBeacons {
    public static final String MOD_ID = "radiantbeacons";
    public static final Logger LOGGER = LogUtils.getLogger();

    public RadiantBeacons(IEventBus modBus, ModContainer container) {
        // SERVER = gameplay settings decided by the server (per world, in serverconfig/) and sent to every player
        container.registerConfig(ModConfig.Type.SERVER, ModConfigs.COMMON_SPEC);
        container.registerConfig(ModConfig.Type.CLIENT, ModConfigs.CLIENT_SPEC);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
