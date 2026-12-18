package io.github.lucasaw2.radiantbeacons;

import com.mojang.logging.LogUtils;
import fuzs.forgeconfigapiport.fabric.api.v6.ConfigRegistry;
import fuzs.forgeconfigapiport.fabric.fml.config.ModConfig;
import io.github.lucasaw2.radiantbeacons.config.ModConfigs;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;

/**
 * Main mod class. Fabric calls it once when the game starts.
 * <p>
 * Only this class, {@code config/ModConfigs} and the {@code client} package use loader classes. The beacon logic
 * itself only uses Minecraft classes and mixins, so it is the same as in the NeoForge version.
 */
public class RadiantBeacons implements ModInitializer {
    public static final String MOD_ID = "radiantbeacons";
    public static final Logger LOGGER = LogUtils.getLogger();

    @Override
    public void onInitialize() {
        // SYNCED = gameplay settings decided by the server (config/radiantbeacons-synced.toml) and sent to every player.
        // Forge Config API Port gives Fabric the NeoForge config system, so the files are the same as on NeoForge.
        ConfigRegistry.INSTANCE.register(MOD_ID, ModConfig.Type.SYNCED, ModConfigs.COMMON_SPEC);
        ConfigRegistry.INSTANCE.register(MOD_ID, ModConfig.Type.CLIENT, ModConfigs.CLIENT_SPEC);
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
