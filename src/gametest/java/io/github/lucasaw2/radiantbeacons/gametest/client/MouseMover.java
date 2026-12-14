package io.github.lucasaw2.radiantbeacons.gametest.client;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;

import java.lang.reflect.Field;

/** Puts the mouse at a place of the GUI, to show a tooltip in a screenshot (the game window may not have the focus). */
final class MouseMover {
    private MouseMover() {
    }

    static void moveTo(double guiX, double guiY) {
        Minecraft mc = Minecraft.getInstance();
        Window window = mc.getWindow();
        try {
            set(mc.mouseHandler, "xpos", guiX * window.getScreenWidth() / window.getGuiScaledWidth());
            set(mc.mouseHandler, "ypos", guiY * window.getScreenHeight() / window.getGuiScaledHeight());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("cannot move the mouse", e);
        }
    }

    /** Where the "i" of the beacon stats is: the beacon window is 230 x 219 and centered. */
    static void moveToBeaconStats() {
        Window window = Minecraft.getInstance().getWindow();
        int left = (window.getGuiScaledWidth() - 230) / 2;
        int top = (window.getGuiScaledHeight() - 219) / 2;
        moveTo(left + 207 + 6, top + 83 + 6);
    }

    private static void set(MouseHandler handler, String name, double value) throws ReflectiveOperationException {
        Field field = MouseHandler.class.getDeclaredField(name);
        field.setAccessible(true);
        field.setDouble(handler, value);
    }
}
