package io.github.lucasaw2.radiantbeacons.client;

import io.github.lucasaw2.radiantbeacons.RadiantBeacons;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

/** Client-only start-up: adds a "Config" button for the mod in the Mods menu. */
@Mod(value = RadiantBeacons.MOD_ID, dist = Dist.CLIENT)
public class RadiantBeaconsClient {
    public RadiantBeaconsClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }
}
