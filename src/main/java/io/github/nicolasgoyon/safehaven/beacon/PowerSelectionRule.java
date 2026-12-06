package io.github.nicolasgoyon.safehaven.beacon;

import io.github.nicolasgoyon.safehaven.api.PowerSlot;
import javax.annotation.Nullable;

/**
 * The rule of the selection of the powers of a beacon. This class uses no class of the game, so that the rule is easy
 * to change and to test.
 *
 * <p>The rule starts from the vanilla rule: a beacon has one primary power, and at the pyramid level 4 one secondary
 * power. The secondary power is Regeneration, or the primary power at level II.
 *
 * <ul>
 *   <li>A power of a mod has a slot. A primary power of a mod takes the place of the vanilla primary power. Then the
 *       beacon has no Speed, Haste, Resistance, Jump Boost or Strength, and no "primary power II". Regeneration stays
 *       available as the secondary power at level 4.
 *   <li>A secondary power of a mod takes the place of the vanilla secondary power. It needs the pyramid level 4.
 *   <li>A beacon has one power of a mod at a time. The selection of a power of a mod removes the other power of a mod.
 *   <li>A power of a mod needs its minimum pyramid level.
 *   <li>A vanilla primary power needs the pyramid level of its row: row 0 needs level 1, row 2 needs level 3.
 * </ul>
 */
public final class PowerSelectionRule {
    /** The pyramid level of the vanilla secondary powers. */
    public static final int SECONDARY_LEVEL = 4;

    /** The value of a primary row for no vanilla primary power. */
    public static final int NO_PRIMARY = -1;

    private PowerSelectionRule() {
    }

    /** The kind of the vanilla secondary power. */
    public enum Secondary {
        /** No vanilla secondary power. */
        NONE,

        /** The primary power at level II. */
        UPGRADE,

        /** Another power of the secondary row, for example Regeneration. */
        OTHER
    }

    /**
     * The selection that the beacon keeps.
     *
     * @param primary true if the beacon keeps the vanilla primary power
     * @param secondary true if the beacon keeps the vanilla secondary power
     * @param modPower true if the beacon keeps the power of the mod
     */
    public record Selection(boolean primary, boolean secondary, boolean modPower) {}

    /**
     * Gives the pyramid level that a power of a mod needs.
     *
     * @param slot the slot of the power
     * @param minPyramidLevel the minimum pyramid level of the power
     * @return the level, from 1 to 4
     */
    public static int requiredLevel(PowerSlot slot, int minPyramidLevel) {
        int level = Math.max(1, Math.min(SECONDARY_LEVEL, minPyramidLevel));
        return slot == PowerSlot.SECONDARY ? SECONDARY_LEVEL : level;
    }

    /**
     * Tells if a power of a mod is available at a pyramid level.
     *
     * @param slot the slot of the power
     * @param minPyramidLevel the minimum pyramid level of the power
     * @param pyramidLevel the pyramid level of the beacon
     * @return true if the level is high enough
     */
    public static boolean isAvailable(PowerSlot slot, int minPyramidLevel, int pyramidLevel) {
        return pyramidLevel >= requiredLevel(slot, minPyramidLevel);
    }

    /**
     * Tells if a vanilla primary power is available at a pyramid level.
     *
     * @param row the row of the power in the section "Primary Power", from 0
     * @param pyramidLevel the pyramid level of the beacon
     * @return true if the level is high enough
     */
    public static boolean isPrimaryAvailable(int row, int pyramidLevel) {
        return row >= 0 && row < pyramidLevel;
    }

    /**
     * Gives the vanilla powers that stay with a power of a mod, with no check of the pyramid level. A primary power of a
     * mod removes the vanilla primary power and the "primary power II". A secondary power of a mod removes the vanilla
     * secondary power. The commands and the API use this rule. {@link #resolve} uses it too.
     *
     * @param primary true if the beacon has a vanilla primary power
     * @param secondary the vanilla secondary power of the beacon
     * @param modSlot the slot of the power of a mod, or {@code null} for no power of a mod
     * @return the parts that the beacon keeps. {@link Selection#modPower()} is true when there is a power of a mod
     */
    public static Selection replace(boolean primary, Secondary secondary, @Nullable PowerSlot modSlot) {
        boolean primaryKept = primary && modSlot != PowerSlot.PRIMARY;
        boolean secondaryKept = modSlot != PowerSlot.SECONDARY
                && switch (secondary) {
                    case NONE -> false;
                    case UPGRADE -> primaryKept;
                    case OTHER -> true;
                };
        return new Selection(primaryKept, secondaryKept, modSlot != null);
    }

    /**
     * Gives the selection that a beacon keeps when a player confirms a choice of powers.
     *
     * @param pyramidLevel the pyramid level of the beacon
     * @param primaryRow the row of the chosen vanilla primary power, or {@link #NO_PRIMARY}
     * @param secondary the chosen vanilla secondary power
     * @param modSlot the slot of the chosen power of a mod, or {@code null} for no power of a mod
     * @param modMinPyramidLevel the minimum pyramid level of the chosen power of a mod
     * @return the parts of the choice that the beacon keeps
     */
    public static Selection resolve(
            int pyramidLevel,
            int primaryRow,
            Secondary secondary,
            @Nullable PowerSlot modSlot,
            int modMinPyramidLevel) {
        boolean modPower = modSlot != null && isAvailable(modSlot, modMinPyramidLevel, pyramidLevel);
        Selection kept = replace(
                isPrimaryAvailable(primaryRow, pyramidLevel),
                pyramidLevel >= SECONDARY_LEVEL ? secondary : Secondary.NONE,
                modPower ? modSlot : null);
        return new Selection(kept.primary(), kept.secondary(), modPower);
    }
}
