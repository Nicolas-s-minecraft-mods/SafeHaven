package io.github.nicolasgoyon.safehaven.beacon;

import io.github.nicolasgoyon.safehaven.beacon.PowerSelectionRule.Secondary;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;

/** Gives the values of {@link PowerSelectionRule} for the vanilla powers of a beacon. */
public final class VanillaPowers {
    /** The row of the vanilla secondary powers in {@link BeaconBlockEntity#BEACON_EFFECTS}. */
    private static final int SECONDARY_ROW = 3;

    private VanillaPowers() {
    }

    /**
     * Gives the row of a vanilla primary power.
     *
     * @param primary the power, or {@code null}
     * @return the row from 0 to 2, or {@link PowerSelectionRule#NO_PRIMARY} for no power or a power that is not primary
     */
    public static int primaryRow(@Nullable Holder<MobEffect> primary) {
        if (primary == null) {
            return PowerSelectionRule.NO_PRIMARY;
        }
        List<List<Holder<MobEffect>>> rows = BeaconBlockEntity.BEACON_EFFECTS;
        for (int row = 0; row < SECONDARY_ROW; row++) {
            if (rows.get(row).contains(primary)) {
                return row;
            }
        }
        return PowerSelectionRule.NO_PRIMARY;
    }

    /**
     * Gives the kind of a vanilla secondary power.
     *
     * @param primary the primary power, or {@code null}
     * @param secondary the secondary power, or {@code null}
     * @return {@link Secondary#UPGRADE} for the primary power at level II, {@link Secondary#OTHER} for a power of the
     *     secondary row, else {@link Secondary#NONE}
     */
    public static Secondary secondaryKind(@Nullable Holder<MobEffect> primary, @Nullable Holder<MobEffect> secondary) {
        if (secondary == null) {
            return Secondary.NONE;
        }
        if (secondary.equals(primary)) {
            return Secondary.UPGRADE;
        }
        return BeaconBlockEntity.BEACON_EFFECTS.get(SECONDARY_ROW).contains(secondary) ? Secondary.OTHER : Secondary.NONE;
    }
}
