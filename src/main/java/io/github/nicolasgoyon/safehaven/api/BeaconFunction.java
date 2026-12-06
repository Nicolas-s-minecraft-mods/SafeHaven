package io.github.nicolasgoyon.safehaven.api;

import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

/**
 * A power of a beacon from a mod, for example "no hostile spawns". The class keeps the name {@code BeaconFunction}
 * for the compatibility of the API.
 *
 * <p>A power has a slot: {@link PowerSlot#PRIMARY} or {@link PowerSlot#SECONDARY}. The beacon screen shows it in the
 * section of its slot, after the vanilla powers. It also has a minimum pyramid level. The rules of the selection are in
 * the design document of the mod. A beacon has one power of a mod at a time, or no power of a mod.
 *
 * <p>Register each power in the registry {@link SafeHavenApi#FUNCTION_REGISTRY_KEY}, for example with a
 * {@code DeferredRegister}:
 *
 * <pre>{@code
 * DeferredRegister<BeaconFunction> POWERS =
 *         DeferredRegister.create(SafeHavenApi.FUNCTION_REGISTRY_KEY, "examplemod");
 * DeferredHolder<BeaconFunction, BeaconFunction> STORM_SHIELD = POWERS.register(
 *         "storm_shield",
 *         () -> BeaconFunction.builder()
 *                 .icon(() -> Items.LIGHTNING_ROD)
 *                 .slot(PowerSlot.SECONDARY)
 *                 .minPyramidLevel(4)
 *                 .build());
 * }</pre>
 *
 * <p>The name of the power is the translation key {@code beacon_function.<namespace>.<path>} of its id. Add this key
 * to the language files of your mod. The server behaviour of the power is in your mod: use the queries of
 * {@link SafeHavenApi} and the events {@link BeaconFunctionEvent}.
 */
public final class BeaconFunction {
    private final Supplier<? extends ItemLike> icon;
    private final boolean showsArea;
    private final PowerSlot slot;
    private final int minPyramidLevel;

    private BeaconFunction(Builder builder) {
        this.icon = builder.icon;
        this.showsArea = builder.showsArea;
        this.slot = builder.slot;
        this.minPyramidLevel = builder.minPyramidLevel;
    }

    /**
     * Gives a new builder of a function.
     *
     * @return a builder with the default values
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Gives the icon of the function.
     *
     * @return a new stack of one item
     */
    public ItemStack icon() {
        return new ItemStack(icon.get());
    }

    /**
     * Tells if the clients show the area of an active beacon with this function as an energy dome.
     *
     * @return true if the clients show the area. The default value is true.
     */
    public boolean showsArea() {
        return showsArea;
    }

    /**
     * Gives the slot of the power.
     *
     * @return the slot. The default value is {@link PowerSlot#PRIMARY}.
     */
    public PowerSlot slot() {
        return slot;
    }

    /**
     * Gives the minimum pyramid level of the power. The power is active only at this level or higher. A secondary power
     * also needs the level 4, as the vanilla secondary powers.
     *
     * @return the level, from 1 to 4. The default value is 1.
     */
    public int minPyramidLevel() {
        return minPyramidLevel;
    }

    /**
     * Gives the translation key of the name of a function.
     *
     * @param id the id of the function
     * @return the key {@code beacon_function.<namespace>.<path>}
     */
    public static String descriptionId(ResourceLocation id) {
        return Util.makeDescriptionId("beacon_function", id);
    }

    /**
     * Gives the name of a function, as a translatable text.
     *
     * @param function the key of the function
     * @return the name of the function
     */
    public static Component name(ResourceKey<BeaconFunction> function) {
        return Component.translatable(descriptionId(function.location()));
    }

    /** A builder of a {@link BeaconFunction}. */
    public static final class Builder {
        private Supplier<? extends ItemLike> icon = () -> Items.BEACON;
        private boolean showsArea = true;
        private PowerSlot slot = PowerSlot.PRIMARY;
        private int minPyramidLevel = 1;

        private Builder() {
        }

        /**
         * Sets the slot of the power. The default slot is {@link PowerSlot#PRIMARY}.
         *
         * @param slot the slot
         * @return this builder
         */
        public Builder slot(PowerSlot slot) {
            this.slot = Objects.requireNonNull(slot, "slot");
            return this;
        }

        /**
         * Sets the minimum pyramid level of the power. The default level is 1.
         *
         * @param level the level, from 1 to 4
         * @return this builder
         * @throws IllegalArgumentException if the level is not from 1 to 4
         */
        public Builder minPyramidLevel(int level) {
            if (level < 1 || level > 4) {
                throw new IllegalArgumentException("The minimum pyramid level must be from 1 to 4: " + level);
            }
            this.minPyramidLevel = level;
            return this;
        }

        /**
         * Sets the icon of the function. The default icon is the beacon.
         *
         * @param icon the item of the icon. The builder reads the item only when the game shows the icon.
         * @return this builder
         */
        public Builder icon(Supplier<? extends ItemLike> icon) {
            this.icon = Objects.requireNonNull(icon, "icon");
            return this;
        }

        /**
         * Sets if the clients show the area of an active beacon with this function as an energy dome. Use false for a
         * function that does not use the area of the beacon.
         *
         * @param showsArea true to show the area. The default value is true.
         * @return this builder
         */
        public Builder showsArea(boolean showsArea) {
            this.showsArea = showsArea;
            return this;
        }

        /**
         * Makes the function.
         *
         * @return a new function
         */
        public BeaconFunction build() {
            return new BeaconFunction(this);
        }
    }
}
