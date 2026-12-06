package io.github.nicolasgoyon.safehaven.mixin;

import javax.annotation.Nullable;
import net.minecraft.client.gui.screens.inventory.BeaconScreen;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Gives the beacon screen of the mod the vanilla choice of the powers. */
@Mixin(BeaconScreen.class)
public interface BeaconScreenAccessor {
    /**
     * Gives the chosen vanilla primary power.
     *
     * @return the power, or {@code null}
     */
    @Nullable
    @Accessor("primary")
    Holder<MobEffect> safehaven$getPrimary();

    /**
     * Sets the chosen vanilla primary power.
     *
     * @param primary the power, or {@code null}
     */
    @Accessor("primary")
    void safehaven$setPrimary(@Nullable Holder<MobEffect> primary);

    /**
     * Gives the chosen vanilla secondary power.
     *
     * @return the power, or {@code null}
     */
    @Nullable
    @Accessor("secondary")
    Holder<MobEffect> safehaven$getSecondary();

    /**
     * Sets the chosen vanilla secondary power.
     *
     * @param secondary the power, or {@code null}
     */
    @Accessor("secondary")
    void safehaven$setSecondary(@Nullable Holder<MobEffect> secondary);
}
