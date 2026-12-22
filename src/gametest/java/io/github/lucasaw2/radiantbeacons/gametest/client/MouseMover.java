package io.github.lucasaw2.radiantbeacons.gametest.client;

import com.mojang.blaze3d.platform.Window;
import io.github.lucasaw2.radiantbeacons.gametest.mixin.MouseHandlerTestAccessor;
import net.minecraft.client.Minecraft;

/** Puts the mouse at a place of the GUI, to show a tooltip in a screenshot (the game window may not have the focus). */
final class MouseMover {
    private MouseMover() {
    }

    static void moveTo(double guiX, double guiY) {
        Minecraft mc = Minecraft.getInstance();
        Window window = mc.getWindow();
        MouseHandlerTestAccessor mouse = (MouseHandlerTestAccessor) mc.mouseHandler;
        mouse.radiantbeaconsTest$setX(guiX * window.getScreenWidth() / window.getGuiScaledWidth());
        mouse.radiantbeaconsTest$setY(guiY * window.getScreenHeight() / window.getGuiScaledHeight());
    }

    /** Where the "i" of the beacon stats is: the beacon window is 230 x 219 and centered. */
    static void moveToBeaconStats() {
        Window window = Minecraft.getInstance().getWindow();
        int left = (window.getGuiScaledWidth() - 230) / 2;
        int top = (window.getGuiScaledHeight() - 219) / 2;
        moveTo(left + 207 + 6, top + 83 + 6);
    }
}
