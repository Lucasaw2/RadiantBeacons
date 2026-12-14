package io.github.lucasaw2.radiantbeacons.client;

import io.github.lucasaw2.radiantbeacons.beacon.BeaconStats;
import io.github.lucasaw2.radiantbeacons.beacon.Mineral;
import io.github.lucasaw2.radiantbeacons.config.ModConfigs;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * A small "i" inside the beacon window. The mouse over it shows what the beacon gives: level, range, duration,
 * area effects and the share of each mineral. It stays inside the window, so it never goes under JEI or similar mods.
 */
public class BeaconStatsButton extends AbstractButton {
    public static final int SIZE = 12;

    private BeaconStats shown;
    private List<Component> lines = List.of();

    public BeaconStatsButton(int x, int y) {
        super(x, y, SIZE, SIZE, Component.translatable("radiantbeacons.stats.title"));
        this.setTabOrderGroup(4);
    }

    /** What the tooltip shows now (for the tests). */
    public BeaconStats shown() {
        return shown;
    }

    /** Called when the pyramid may have changed. */
    public void update(BeaconStats stats) {
        if (!stats.equals(shown)) {
            shown = stats;
            lines = lines(stats);
        }
    }

    /**
     * Drawn next to the mouse and kept inside the screen. (A vanilla widget tooltip goes above or below the widget,
     * and this one is too tall for that on small screens.)
     */
    private void extractStatsTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (isHovered() && !lines.isEmpty()) {
            graphics.setComponentTooltipForNextFrame(Minecraft.getInstance().font, lines, mouseX, mouseY);
        }
    }

    /** The lines of the tooltip. */
    public static List<Component> lines(BeaconStats stats) {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable("radiantbeacons.stats.title").withStyle(ChatFormatting.YELLOW));
        if (stats.levels() <= 0) {
            lines.add(Component.translatable("radiantbeacons.stats.none").withStyle(ChatFormatting.GRAY));
            return lines;
        }
        lines.add(Component.translatable("radiantbeacons.stats.level", stats.levels()));

        MutableComponent range = Component.translatable("radiantbeacons.stats.range", Math.round(stats.range()));
        if (stats.rangeBonus() > 0.005) {
            range.append(" ").append(Component.translatable("radiantbeacons.stats.range_bonus",
                    Math.round(stats.rangeBonus() * 100)).withStyle(ChatFormatting.GRAY));
        }
        lines.add(range);

        MutableComponent duration = Component.translatable("radiantbeacons.stats.duration", stats.durationSeconds());
        if (stats.extraSeconds() > 0) {
            duration.append(" ").append(Component.translatable("radiantbeacons.stats.duration_bonus",
                    stats.extraSeconds()).withStyle(ChatFormatting.GRAY));
        }
        lines.add(duration);

        if (stats.extraAmplifier() > 0) {
            lines.add(Component.translatable("radiantbeacons.stats.amplifier", stats.extraAmplifier()));
        }

        if (stats.areaEffects()) {
            lines.add(Component.translatable("radiantbeacons.stats.area", decimal(stats.areaStrength()))
                    .withStyle(ChatFormatting.GREEN));
            if (ModConfigs.noMonsterSpawns()) {
                lines.add(bullet(Component.translatable("radiantbeacons.stats.area_spawns")));
            }
            if (ModConfigs.fasterCrops()) {
                lines.add(bullet(Component.translatable("radiantbeacons.stats.area_crops", Math.round(stats.cropBonus() * 100))));
            }
            if (ModConfigs.villagerDiscounts()) {
                lines.add(bullet(Component.translatable("radiantbeacons.stats.area_discount", Math.round(stats.discount() * 100))));
            }
        } else if (ModConfigs.fifthLayer()) {
            lines.add(Component.translatable("radiantbeacons.stats.area_locked").withStyle(ChatFormatting.GRAY));
        }

        if (ModConfigs.netheriteEffects()) {
            lines.add(stats.netheriteUnlocked()
                    ? Component.translatable("radiantbeacons.stats.netherite_on").withStyle(ChatFormatting.GREEN)
                    : Component.translatable("radiantbeacons.stats.netherite_off",
                            percent(stats.shares().get(Mineral.NETHERITE)),
                            Math.round(ModConfigs.netheriteThreshold() * 100)).withStyle(ChatFormatting.GRAY));
        }

        lines.add(Component.translatable("radiantbeacons.stats.pyramid").withStyle(ChatFormatting.YELLOW));
        List<Mineral> minerals = new ArrayList<>(List.of(Mineral.values()));
        minerals.sort(Comparator.comparingDouble((Mineral m) -> stats.shares().get(m)).reversed());
        // 3 minerals per line, so the tooltip fits on small screens
        MutableComponent line = null;
        int onLine = 0;
        for (Mineral mineral : minerals) {
            double share = stats.shares().get(mineral);
            if (share <= 0) {
                continue;
            }
            Component entry = Component.translatable("radiantbeacons.stats.share",
                    Component.translatable("radiantbeacons.mineral." + mineral.name().toLowerCase()), percent(share));
            if (line == null) {
                line = Component.literal(" ").append(entry);
            } else {
                line.append(Component.literal(" · ").withStyle(ChatFormatting.DARK_GRAY)).append(entry);
            }
            if (++onLine == 3) {
                lines.add(line);
                line = null;
                onLine = 0;
            }
        }
        if (line != null) {
            lines.add(line);
        }
        return lines;
    }

    private static Component bullet(Component text) {
        return Component.literal(" · ").append(text);
    }

    /** A share as a whole percent, rounded down like the netherite tab (19.9% is not 20%). */
    private static int percent(double share) {
        return (int) Math.floor(share * 100 + 1e-6);
    }

    /** 1.15 or 2, without useless zeros. */
    private static String decimal(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }

    @Override
    public void onPress(InputWithModifiers input) {
        // Only a tooltip
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        extractStatsTooltip(graphics, mouseX, mouseY);
        int x0 = getX(), y0 = getY(), x1 = x0 + width, y1 = y0 + height;
        // A small vanilla-like button: black outline, light top-left edge, dark bottom-right edge
        graphics.fill(x0, y0, x1, y1, 0xFF000000);
        graphics.fill(x0 + 1, y0 + 1, x1 - 1, y1 - 1, isHoveredOrFocused() ? 0xFF8C8CD0 : 0xFF8B8B8B);
        graphics.fill(x0 + 1, y0 + 1, x1 - 1, y0 + 2, 0xFFFFFFFF);
        graphics.fill(x0 + 1, y0 + 1, x0 + 2, y1 - 1, 0xFFFFFFFF);
        graphics.fill(x0 + 2, y1 - 2, x1 - 1, y1 - 1, 0xFF373737);
        graphics.fill(x1 - 2, y0 + 2, x1 - 1, y1 - 1, 0xFF373737);
        var font = Minecraft.getInstance().font;
        graphics.centeredText(font, "i", x0 + width / 2 + 1, y0 + 2, isHoveredOrFocused() ? 0xFFFFFF55 : 0xFFFFFFFF);
    }

    @Override
    public void updateWidgetNarration(NarrationElementOutput output) {
        this.defaultButtonNarrationText(output);
    }
}
