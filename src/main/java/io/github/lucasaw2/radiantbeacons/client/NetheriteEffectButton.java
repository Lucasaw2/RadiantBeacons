package io.github.lucasaw2.radiantbeacons.client;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;

/** One netherite effect in the beacon screen, drawn like the vanilla effect buttons. */
public class NetheriteEffectButton extends AbstractButton {
    private static final ResourceLocation DISABLED = ResourceLocation.withDefaultNamespace("container/beacon/button_disabled");
    private static final ResourceLocation SELECTED = ResourceLocation.withDefaultNamespace("container/beacon/button_selected");
    private static final ResourceLocation HIGHLIGHTED = ResourceLocation.withDefaultNamespace("container/beacon/button_highlighted");
    private static final ResourceLocation NORMAL = ResourceLocation.withDefaultNamespace("container/beacon/button");

    private final BeaconScreenAccess screen;
    private final Holder<MobEffect> effect;
    private final TextureAtlasSprite icon;
    private final Component lockedMessage;
    private boolean selected;
    private Boolean shownUnlocked;

    public NetheriteEffectButton(int x, int y, Holder<MobEffect> effect, BeaconScreenAccess screen, int thresholdPercent) {
        super(x, y, 22, 22, Component.translatable(effect.value().getDescriptionId()));
        this.screen = screen;
        this.effect = effect;
        this.icon = Minecraft.getInstance().getMobEffectTextures().get(effect);
        this.lockedMessage = Component.translatable("radiantbeacons.beacon.netherite_locked", thresholdPercent).withStyle(ChatFormatting.RED);
        this.active = false;
        this.setTabOrderGroup(3);
    }

    /** Called every tick by the screen. */
    public void update(boolean unlocked, boolean selected) {
        this.active = unlocked;
        this.selected = selected;
        if (!Boolean.valueOf(unlocked).equals(shownUnlocked)) {
            shownUnlocked = unlocked;
            Component name = Component.translatable(effect.value().getDescriptionId());
            this.setTooltip(Tooltip.create(unlocked ? name : name.copy().append("\n").append(lockedMessage)));
        }
    }

    @Override
    public void onPress() {
        if (!selected) {
            screen.radiantbeacons$selectPrimary(effect);
        }
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        ResourceLocation sprite = !active ? DISABLED : selected ? SELECTED : isHoveredOrFocused() ? HIGHLIGHTED : NORMAL;
        graphics.blitSprite(sprite, getX(), getY(), width, height);
        graphics.blit(getX() + 2, getY() + 2, 0, 18, 18, icon);
    }

    @Override
    public void updateWidgetNarration(NarrationElementOutput output) {
        this.defaultButtonNarrationText(output);
    }
}
