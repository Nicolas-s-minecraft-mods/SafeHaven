package io.github.nicolasgoyon.safehaven.menu;

import io.github.nicolasgoyon.safehaven.api.PowerSlot;
import io.github.nicolasgoyon.safehaven.beacon.PowerSelectionRule;
import io.github.nicolasgoyon.safehaven.beacon.PowerSelectionRule.Secondary;
import io.github.nicolasgoyon.safehaven.beacon.PowerSelectionRule.Selection;
import java.util.Objects;
import java.util.function.Function;
import javax.annotation.Nullable;

/**
 * The choice of the powers in the beacon screen, before the confirmation. This class uses no class of the game, so that
 * the rules are easy to test.
 *
 * <p>The choice has a vanilla primary power, a vanilla secondary power and a power of a mod. Before the first choice of
 * the player, the choice follows the beacon. The vanilla buttons of the screen keep their own copy of the vanilla
 * powers. The screen gives this copy to the choice after each click with {@link #readVanilla}. The choice compares it
 * with the values that the screen showed last ({@link #markShown}), so a click on the button of a power of a mod does
 * not look like a click on a vanilla button.
 *
 * @param <E> the type of a vanilla power
 * @param <P> the type of the key of a power of a mod
 */
public final class PowerChoice<E, P> {
    private final Function<P, PowerSlot> slotOf;
    private boolean chosen;

    @Nullable
    private E primary;

    @Nullable
    private E secondary;

    @Nullable
    private P power;

    @Nullable
    private E shownPrimary;

    @Nullable
    private E shownSecondary;

    /**
     * Makes an empty choice.
     *
     * @param slotOf gives the slot of a power of a mod, or {@code null} for an unknown power
     */
    public PowerChoice(Function<P, PowerSlot> slotOf) {
        this.slotOf = slotOf;
    }

    /**
     * Gives the powers of the beacon to the choice. Before the first choice of the player, the choice takes them.
     *
     * @param beaconPrimary the vanilla primary power of the beacon, or {@code null}
     * @param beaconSecondary the vanilla secondary power of the beacon, or {@code null}
     * @param beaconPower the power of a mod of the beacon, or {@code null}
     */
    public void follow(@Nullable E beaconPrimary, @Nullable E beaconSecondary, @Nullable P beaconPower) {
        if (!chosen) {
            primary = beaconPrimary;
            secondary = beaconSecondary;
            power = beaconPower;
        }
    }

    /**
     * Records the vanilla powers that the screen gives to its vanilla buttons.
     */
    public void markShown() {
        shownPrimary = primary;
        shownSecondary = secondary;
    }

    /**
     * Selects a power of a mod. A primary power of a mod removes the vanilla primary power and the "primary power II".
     * A secondary power of a mod removes the vanilla secondary power.
     *
     * @param key the key of the power
     */
    public void choosePower(P key) {
        chosen = true;
        power = key;
        if (slotOf.apply(key) == PowerSlot.PRIMARY) {
            if (Objects.equals(secondary, primary)) {
                secondary = null;
            }
            primary = null;
        } else {
            secondary = null;
        }
    }

    /**
     * Reads the vanilla powers of the vanilla buttons after a click. A value that is not the value of {@link #markShown}
     * comes from a click on a vanilla button. A vanilla power removes the power of a mod of the same slot.
     *
     * @param vanillaPrimary the primary power of the vanilla buttons, or {@code null}
     * @param vanillaSecondary the secondary power of the vanilla buttons, or {@code null}
     */
    public void readVanilla(@Nullable E vanillaPrimary, @Nullable E vanillaSecondary) {
        boolean primaryClicked = !Objects.equals(vanillaPrimary, shownPrimary);
        boolean secondaryClicked = !Objects.equals(vanillaSecondary, shownSecondary);
        if (primaryClicked) {
            chosen = true;
            if (Objects.equals(secondary, primary)) {
                // The secondary power "primary II" follows the primary power.
                secondary = null;
            }
            primary = vanillaPrimary;
            if (slotOf(power) == PowerSlot.PRIMARY) {
                power = null;
            }
        }
        if (secondaryClicked) {
            chosen = true;
            secondary = vanillaSecondary;
            if (slotOf(power) == PowerSlot.SECONDARY) {
                power = null;
            }
        }
        markShown();
    }

    @Nullable
    private PowerSlot slotOf(@Nullable P key) {
        return key == null ? null : slotOf.apply(key);
    }

    /**
     * Gives the chosen vanilla primary power.
     *
     * @return the power, or {@code null}
     */
    @Nullable
    public E primary() {
        return primary;
    }

    /**
     * Gives the chosen vanilla secondary power.
     *
     * @return the power, or {@code null}
     */
    @Nullable
    public E secondary() {
        return secondary;
    }

    /**
     * Gives the chosen power of a mod.
     *
     * @return the key of the power, or {@code null}
     */
    @Nullable
    public P power() {
        return power;
    }

    /**
     * Gives the slot of the chosen power of a mod.
     *
     * @return the slot, or {@code null} for no power of a mod
     */
    @Nullable
    public PowerSlot powerSlot() {
        return slotOf(power);
    }

    /**
     * Tells if the choice removes all the powers of the beacon: the choice has no power, and the beacon has one power or
     * more.
     *
     * @param beaconPrimary the vanilla primary power of the beacon, or {@code null}
     * @param beaconSecondary the vanilla secondary power of the beacon, or {@code null}
     * @param beaconPower the power of a mod of the beacon, or {@code null}
     * @return true if the confirmation removes the powers of the beacon
     */
    public boolean removesPowers(@Nullable E beaconPrimary, @Nullable E beaconSecondary, @Nullable P beaconPower) {
        boolean choiceEmpty = primary == null && secondary == null && power == null;
        boolean beaconEmpty = beaconPrimary == null && beaconSecondary == null && beaconPower == null;
        return choiceEmpty && !beaconEmpty;
    }

    /**
     * Tells if the button "Done" is active. The confirmation needs a pyramid. Then the button is active when the
     * selection rule keeps one power or more of the choice, or when the choice removes the powers of the beacon.
     *
     * @param pyramidLevel the pyramid level of the beacon
     * @param primaryRow the row of the chosen vanilla primary power, or {@link PowerSelectionRule#NO_PRIMARY}
     * @param secondaryKind the kind of the chosen vanilla secondary power
     * @param modSlot the slot of the chosen power of a mod, or {@code null}
     * @param modMinPyramidLevel the minimum pyramid level of the chosen power of a mod
     * @param removesPowers true if the choice has no power and the beacon has one power or more
     * @return true if the player can confirm the choice
     */
    public static boolean canConfirm(
            int pyramidLevel,
            int primaryRow,
            Secondary secondaryKind,
            @Nullable PowerSlot modSlot,
            int modMinPyramidLevel,
            boolean removesPowers) {
        if (pyramidLevel <= 0) {
            return false;
        }
        Selection kept = PowerSelectionRule.resolve(
                pyramidLevel, primaryRow, secondaryKind, modSlot, modMinPyramidLevel);
        return kept.primary() || kept.secondary() || kept.modPower() || removesPowers;
    }
}
