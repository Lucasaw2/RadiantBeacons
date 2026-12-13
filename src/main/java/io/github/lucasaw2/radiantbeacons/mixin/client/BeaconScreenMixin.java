package io.github.lucasaw2.radiantbeacons.mixin.client;

import io.github.lucasaw2.radiantbeacons.beacon.NetheriteEffects;
import io.github.lucasaw2.radiantbeacons.beacon.PyramidScan;
import io.github.lucasaw2.radiantbeacons.client.BeaconScreenAccess;
import io.github.lucasaw2.radiantbeacons.client.NetheriteEffectButton;
import io.github.lucasaw2.radiantbeacons.config.ModConfigs;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.BeaconScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.BeaconMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Adds a "Netherite" panel on the left of the beacon screen, with the 4 netherite effects. They become clickable when
 * the pyramid has enough netherite (the client counts the blocks itself; the server checks again on confirm).
 */
@Mixin(BeaconScreen.class)
public abstract class BeaconScreenMixin extends AbstractContainerScreen<BeaconMenu> implements BeaconScreenAccess {
    @Unique
    private static final int RADIANTBEACONS$PANEL_WIDTH = 32;

    @Shadow
    private @Nullable Holder<MobEffect> primary;
    @Shadow
    private @Nullable Holder<MobEffect> secondary;

    @Unique
    private final List<NetheriteEffectButton> radiantbeacons$buttons = new ArrayList<>();
    @Unique
    private @Nullable BlockPos radiantbeacons$beacon;

    private BeaconScreenMixin(BeaconMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Shadow
    protected abstract void updateButtons();

    @Inject(method = "init", at = @At("TAIL"))
    private void radiantbeacons$addNetheritePanel(CallbackInfo ci) {
        radiantbeacons$buttons.clear();
        if (!NetheriteEffects.enabled()) {
            return;
        }
        // The vanilla screen does not know where its beacon is: it is the block the player just clicked
        if (minecraft.hitResult instanceof BlockHitResult hit && minecraft.level != null
                && minecraft.level.getBlockState(hit.getBlockPos()).is(Blocks.BEACON)) {
            radiantbeacons$beacon = hit.getBlockPos();
        }
        int percent = (int) Math.round(ModConfigs.netheriteThreshold() * 100);
        for (int i = 0; i < NetheriteEffects.EFFECTS.size(); i++) {
            NetheriteEffectButton button = new NetheriteEffectButton(leftPos - RADIANTBEACONS$PANEL_WIDTH + 3,
                    topPos + 26 + i * 24, NetheriteEffects.EFFECTS.get(i), this, percent);
            radiantbeacons$buttons.add(button);
            addRenderableWidget(button);
        }
    }

    @Inject(method = "updateButtons", at = @At("TAIL"))
    private void radiantbeacons$updateNetheriteButtons(CallbackInfo ci) {
        if (radiantbeacons$buttons.isEmpty()) {
            return;
        }
        int levels = menu.getLevels();
        boolean unlocked = levels >= 1 && radiantbeacons$beacon != null && minecraft.level != null
                && NetheriteEffects.unlocked(PyramidScan.scan(minecraft.level, radiantbeacons$beacon, levels));
        for (int i = 0; i < radiantbeacons$buttons.size(); i++) {
            radiantbeacons$buttons.get(i).update(unlocked, Objects.equals(primary, NetheriteEffects.EFFECTS.get(i)));
        }
    }

    @Inject(method = "extractBackground", at = @At("TAIL"))
    private void radiantbeacons$drawNetheritePanel(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (radiantbeacons$buttons.isEmpty()) {
            return;
        }
        int x0 = leftPos - RADIANTBEACONS$PANEL_WIDTH - 1, x1 = leftPos - 1;
        int y0 = topPos + 4, y1 = topPos + 26 + 4 * 24 + 2;
        // Same look as a vanilla container: black outline, light grey, white top-left edge, dark bottom-right edge
        graphics.fill(x0 + 1, y0, x1 - 1, y1, 0xFF000000);
        graphics.fill(x0, y0 + 1, x1, y1 - 1, 0xFF000000);
        graphics.fill(x0 + 1, y0 + 1, x1 - 1, y1 - 1, 0xFFC6C6C6);
        graphics.fill(x0 + 1, y0 + 1, x1 - 2, y0 + 3, 0xFFFFFFFF);
        graphics.fill(x0 + 1, y0 + 1, x0 + 3, y1 - 2, 0xFFFFFFFF);
        graphics.fill(x0 + 3, y1 - 3, x1 - 1, y1 - 1, 0xFF555555);
        graphics.fill(x1 - 3, y0 + 3, x1 - 1, y1 - 1, 0xFF555555);
        graphics.item(new ItemStack(Items.NETHERITE_INGOT), x0 + (RADIANTBEACONS$PANEL_WIDTH - 16) / 2 + 1, y0 + 5);
    }

    @Override
    public void radiantbeacons$selectPrimary(Holder<MobEffect> effect) {
        primary = effect;
        if (!Objects.equals(secondary, effect)) {
            secondary = null;
        }
        updateButtons();
    }
}
