package io.github.lucasaw2.radiantbeacons.gametest.mixin;

import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Puts the mouse somewhere without moving the real one. */
@Mixin(MouseHandler.class)
public interface MouseHandlerTestAccessor {
    @Accessor("xpos")
    void radiantbeaconsTest$setX(double x);

    @Accessor("ypos")
    void radiantbeaconsTest$setY(double y);
}
