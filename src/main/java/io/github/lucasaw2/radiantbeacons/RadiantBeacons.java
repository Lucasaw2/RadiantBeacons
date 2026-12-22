package io.github.lucasaw2.radiantbeacons;

import com.mojang.logging.LogUtils;
import fuzs.forgeconfigapiport.fabric.api.neoforge.v4.NeoForgeConfigRegistry;
import io.github.lucasaw2.radiantbeacons.config.ModConfigs;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.config.ModConfig;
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
        // SERVER = gameplay settings decided by the server (per world, in serverconfig/) and sent to every player.
        // Forge Config API Port gives Fabric the NeoForge config system, so the files are the same as on NeoForge.
        NeoForgeConfigRegistry.INSTANCE.register(MOD_ID, ModConfig.Type.SERVER, ModConfigs.COMMON_SPEC);
        NeoForgeConfigRegistry.INSTANCE.register(MOD_ID, ModConfig.Type.CLIENT, ModConfigs.CLIENT_SPEC);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
