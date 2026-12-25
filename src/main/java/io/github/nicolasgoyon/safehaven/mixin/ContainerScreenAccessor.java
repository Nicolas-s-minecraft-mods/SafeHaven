package io.github.nicolasgoyon.safehaven.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Lets the beacon screen of the mod set its size. The constructor of the vanilla beacon screen has a fixed size. */
@Mixin(AbstractContainerScreen.class)
public interface ContainerScreenAccessor {
    /**
     * Sets the width of the panel of the screen.
     *
     * @param width the width in pixels
     */
    @Mutable
    @Accessor("imageWidth")
    void safehaven$setImageWidth(int width);

    /**
     * Sets the height of the panel of the screen.
     *
     * @param height the height in pixels
     */
    @Mutable
    @Accessor("imageHeight")
    void safehaven$setImageHeight(int height);
}
