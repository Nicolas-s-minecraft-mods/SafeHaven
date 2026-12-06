package io.github.nicolasgoyon.safehaven.mixin;

import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Gives access to the pyramid level and to the vanilla powers of a beacon. */
@Mixin(BeaconBlockEntity.class)
public interface BeaconBlockEntityAccessor {
    /**
     * Gives the pyramid level of the beacon.
     *
     * @return the number of complete layers of the pyramid, from 0 to 4
     */
    @Accessor("levels")
    int getSafeHavenLevels();

    /**
     * Gives the vanilla primary power of the beacon.
     *
     * @return the power, or {@code null}
     */
    @Nullable
    @Accessor("primaryPower")
    Holder<MobEffect> safehaven$getPrimaryPower();

    /**
     * Sets the vanilla primary power of the beacon.
     *
     * @param power the power, or {@code null}
     */
    @Accessor("primaryPower")
    void safehaven$setPrimaryPower(@Nullable Holder<MobEffect> power);

    /**
     * Gives the vanilla secondary power of the beacon.
     *
     * @return the power, or {@code null}
     */
    @Nullable
    @Accessor("secondaryPower")
    Holder<MobEffect> safehaven$getSecondaryPower();

    /**
     * Sets the vanilla secondary power of the beacon.
     *
     * @param power the power, or {@code null}
     */
    @Accessor("secondaryPower")
    void safehaven$setSecondaryPower(@Nullable Holder<MobEffect> power);
}
