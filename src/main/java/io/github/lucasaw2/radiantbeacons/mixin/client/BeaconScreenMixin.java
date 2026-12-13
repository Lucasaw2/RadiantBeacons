package io.github.lucasaw2.radiantbeacons.mixin.client;

import io.github.lucasaw2.radiantbeacons.beacon.Mineral;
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
 * Adds a "Netherite" tab on the left of the beacon screen, drawn behind the beacon window so it looks like part of
 * it, in the same colors as the beacon's own effect areas. It holds the 4 netherite effects and shows how much
 * netherite the pyramid has. The client counts the blocks itself; the server checks again when the player confirms.
 */
@Mixin(BeaconScreen.class)
public abstract class BeaconScreenMixin extends AbstractContainerScreen<BeaconMenu> implements BeaconScreenAccess {
    // Layout, relative to the beacon window (leftPos, topPos)
    @Unique private static final int RB$TAB_LEFT = -36;   // the tab's right part is hidden under the beacon window
    @Unique private static final int RB$TAB_TOP = 10;
    @Unique private static final int RB$INNER_LEFT = -31;
    @Unique private static final int RB$INNER_RIGHT = -3;
    @Unique private static final int RB$INNER_TOP = 15;
    @Unique private static final int RB$INNER_BOTTOM = 159;
    @Unique private static final int RB$BUTTONS_TOP = RB$INNER_TOP + 22;

    // Colors measured on the vanilla beacon screen
    @Unique private static final int RB$BLACK = 0xFF000000;
    @Unique private static final int RB$WHITE = 0xFFFFFFFF;
    @Unique private static final int RB$GREY = 0xFFC6C6C6;
    @Unique private static final int RB$SHADOW = 0xFF555555;
    @Unique private static final int RB$DARK = 0xFF212121;

    @Shadow
    private @Nullable Holder<MobEffect> primary;
    @Shadow
    private @Nullable Holder<MobEffect> secondary;

    @Unique
    private final List<NetheriteEffectButton> radiantbeacons$buttons = new ArrayList<>();
    @Unique
    private @Nullable BlockPos radiantbeacons$beacon;
    /** Share of netherite in the pyramid (0 to 1), or -1 when unknown. */
    @Unique
    private double radiantbeacons$netherite = -1;

    private BeaconScreenMixin(BeaconMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Shadow
    protected abstract void updateButtons();

    @Inject(method = "init", at = @At("TAIL"))
    private void radiantbeacons$addNetheriteTab(CallbackInfo ci) {
        radiantbeacons$buttons.clear();
        if (!NetheriteEffects.enabled()) {
            return;
        }
        // The vanilla screen does not know where its beacon is: it is the block the player just clicked
        if (minecraft.hitResult instanceof BlockHitResult hit && minecraft.level != null
                && minecraft.level.getBlockState(hit.getBlockPos()).is(Blocks.BEACON)) {
            radiantbeacons$beacon = hit.getBlockPos();
        }
        int buttonX = leftPos + RB$INNER_LEFT + (RB$INNER_RIGHT - RB$INNER_LEFT - 22) / 2;
        for (int i = 0; i < NetheriteEffects.EFFECTS.size(); i++) {
            NetheriteEffectButton button = new NetheriteEffectButton(buttonX, topPos + RB$BUTTONS_TOP + i * 24,
                    NetheriteEffects.EFFECTS.get(i), this, radiantbeacons$thresholdPercent());
            radiantbeacons$buttons.add(button);
            addRenderableWidget(button);
        }
    }

    @Unique
    private static int radiantbeacons$thresholdPercent() {
        return (int) Math.round(ModConfigs.netheriteThreshold() * 100);
    }

    @Inject(method = "updateButtons", at = @At("TAIL"))
    private void radiantbeacons$updateNetheriteButtons(CallbackInfo ci) {
        if (radiantbeacons$buttons.isEmpty()) {
            return;
        }
        int levels = menu.getLevels();
        radiantbeacons$netherite = -1;
        boolean unlocked = false;
        if (levels >= 1 && radiantbeacons$beacon != null && minecraft.level != null) {
            var shares = PyramidScan.scan(minecraft.level, radiantbeacons$beacon, levels);
            radiantbeacons$netherite = shares.get(Mineral.NETHERITE);
            unlocked = NetheriteEffects.unlocked(shares);
        }
        for (int i = 0; i < radiantbeacons$buttons.size(); i++) {
            radiantbeacons$buttons.get(i).update(unlocked, Objects.equals(primary, NetheriteEffects.EFFECTS.get(i)));
        }
    }

    /** Drawn just before the beacon window itself, so the window covers the right edge of the tab. */
    @Inject(method = "extractBackground", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V"))
    private void radiantbeacons$drawNetheriteTab(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (radiantbeacons$buttons.isEmpty()) {
            return;
        }
        int x0 = leftPos + RB$TAB_LEFT, x1 = leftPos + 8;
        int y0 = topPos + RB$TAB_TOP, y1 = topPos + RB$INNER_BOTTOM + 5;
        // Frame like a vanilla window: black outline with cut corners, white top-left edge, dark bottom edge
        graphics.fill(x0 + 1, y0, x1, y1, RB$BLACK);
        graphics.fill(x0, y0 + 1, x1, y1 - 1, RB$BLACK);
        graphics.fill(x0 + 1, y0 + 1, x1, y1 - 1, RB$GREY);
        graphics.fill(x0 + 1, y0 + 1, x1, y0 + 3, RB$WHITE);
        graphics.fill(x0 + 1, y0 + 1, x0 + 3, y1 - 3, RB$WHITE);
        graphics.fill(x0 + 3, y1 - 3, x1, y1 - 1, RB$SHADOW);
        // Dark inner area, like the "Primary Power" and "Secondary Power" areas
        int ix0 = leftPos + RB$INNER_LEFT, ix1 = leftPos + RB$INNER_RIGHT;
        int iy0 = topPos + RB$INNER_TOP, iy1 = topPos + RB$INNER_BOTTOM;
        graphics.fill(ix0 - 1, iy0 - 1, ix1 + 1, iy1 + 1, RB$BLACK);
        graphics.fill(ix0, iy0, ix1, iy1, RB$SHADOW);
        graphics.fill(ix0 + 1, iy0 + 1, ix1, iy1, RB$DARK);
        int centerX = (ix0 + ix1) / 2;
        graphics.item(new ItemStack(Items.NETHERITE_INGOT), centerX - 8, iy0 + 3);
        // How much netherite the pyramid has (green when it is enough), and how much is needed
        int textY = topPos + RB$BUTTONS_TOP + 4 * 24 + 3;
        int threshold = radiantbeacons$thresholdPercent();
        if (radiantbeacons$netherite >= 0) {
            int percent = (int) Math.floor(radiantbeacons$netherite * 100 + 1e-6);
            graphics.centeredText(font, percent + "%", centerX, textY, percent >= threshold ? 0xFF55FF55 : 0xFFFF5555);
        } else {
            graphics.centeredText(font, "-", centerX, textY, 0xFFA0A0A0);
        }
        graphics.centeredText(font, "/" + threshold + "%", centerX, textY + 10, 0xFFA0A0A0);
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
