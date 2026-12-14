package io.github.lucasaw2.radiantbeacons.client;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;

/** One netherite effect in the beacon screen, drawn like the vanilla effect buttons. */
public class NetheriteEffectButton extends AbstractButton {
    private static final Identifier DISABLED = Identifier.withDefaultNamespace("container/beacon/button_disabled");
    private static final Identifier SELECTED = Identifier.withDefaultNamespace("container/beacon/button_selected");
    private static final Identifier HIGHLIGHTED = Identifier.withDefaultNamespace("container/beacon/button_highlighted");
    private static final Identifier NORMAL = Identifier.withDefaultNamespace("container/beacon/button");

    private final BeaconScreenAccess screen;
    private final Holder<MobEffect> effect;
    private final Identifier icon;
    private final Component lockedMessage;
    private boolean selected;
    private Boolean shownUnlocked;

    public NetheriteEffectButton(int x, int y, Holder<MobEffect> effect, BeaconScreenAccess screen, int thresholdPercent) {
        super(x, y, 22, 22, Component.translatable(effect.value().getDescriptionId()));
        this.screen = screen;
        this.effect = effect;
        this.icon = Gui.getMobEffectSprite(effect);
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
    public void onPress(InputWithModifiers input) {
        if (!selected) {
            screen.radiantbeacons$selectPrimary(effect);
        }
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        Identifier sprite = !active ? DISABLED : selected ? SELECTED : isHoveredOrFocused() ? HIGHLIGHTED : NORMAL;
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, getX(), getY(), width, height);
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, icon, getX() + 2, getY() + 2, 18, 18);
    }

    @Override
    public void updateWidgetNarration(NarrationElementOutput output) {
        this.defaultButtonNarrationText(output);
    }
}
