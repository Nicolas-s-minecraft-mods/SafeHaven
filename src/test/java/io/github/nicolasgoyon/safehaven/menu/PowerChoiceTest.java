package io.github.nicolasgoyon.safehaven.menu;

import static io.github.nicolasgoyon.safehaven.beacon.PowerSelectionRule.NO_PRIMARY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.nicolasgoyon.safehaven.api.PowerSlot;
import io.github.nicolasgoyon.safehaven.beacon.PowerSelectionRule.Secondary;
import java.util.Map;
import javax.annotation.Nullable;
import org.junit.jupiter.api.Test;

class PowerChoiceTest {
    private static final String SPEED = "speed";
    private static final String HASTE = "haste";
    private static final String REGENERATION = "regeneration";
    private static final String SPAWNS = "no_hostile_spawns";
    private static final String CHUNKS = "loaded_chunks";
    private static final String SHIELD = "secondary_power";
    private static final Map<String, PowerSlot> SLOTS =
            Map.of(SPAWNS, PowerSlot.PRIMARY, CHUNKS, PowerSlot.PRIMARY, SHIELD, PowerSlot.SECONDARY);

    /** The screen with a beacon. Each step does what the screen does around a click. */
    private static final class Screen {
        private final PowerChoice<String, String> choice = new PowerChoice<>(SLOTS::get);
        private final int level;
        @Nullable
        private final String beaconPrimary;
        @Nullable
        private final String beaconSecondary;
        @Nullable
        private final String beaconPower;
        @Nullable
        private String vanillaPrimary;
        @Nullable
        private String vanillaSecondary;

        Screen(int level, @Nullable String beaconPrimary, @Nullable String beaconSecondary, @Nullable String beaconPower) {
            this.level = level;
            this.beaconPrimary = beaconPrimary;
            this.beaconSecondary = beaconSecondary;
            this.beaconPower = beaconPower;
            show();
        }

        private void show() {
            choice.follow(beaconPrimary, beaconSecondary, beaconPower);
            vanillaPrimary = choice.primary();
            vanillaSecondary = choice.secondary();
            choice.markShown();
        }

        /**
         * A click on the button of a power of a mod: the screen shows the choice, the button changes it, then the
         * screen reads the vanilla buttons.
         */
        Screen clickPower(String key) {
            show();
            choice.choosePower(key);
            show();
            choice.readVanilla(vanillaPrimary, vanillaSecondary);
            show();
            return this;
        }

        /** A click on a vanilla primary power button. */
        Screen clickPrimary(String effect) {
            show();
            vanillaPrimary = effect;
            choice.readVanilla(vanillaPrimary, vanillaSecondary);
            show();
            return this;
        }

        /** A click on a vanilla secondary power button. The button "primary II" gives the primary power. */
        Screen clickSecondary(String effect) {
            show();
            vanillaSecondary = effect;
            choice.readVanilla(vanillaPrimary, vanillaSecondary);
            show();
            return this;
        }

        boolean doneActive() {
            String primary = choice.primary();
            // Speed and Haste are in the row 0.
            int row = primary == null ? NO_PRIMARY : 0;
            Secondary kind = choice.secondary() == null
                    ? Secondary.NONE
                    : choice.secondary().equals(primary) ? Secondary.UPGRADE : Secondary.OTHER;
            return PowerChoice.canConfirm(
                    level,
                    row,
                    kind,
                    choice.powerSlot(),
                    1,
                    choice.removesPowers(beaconPrimary, beaconSecondary, beaconPower));
        }
    }

    @Test
    void modPowerAsPrimaryOnAnEmptyBeaconEnablesDone() {
        Screen screen = new Screen(1, null, null, null);
        assertFalse(screen.doneActive(), "No choice: nothing to confirm");
        screen.clickPower(SPAWNS);
        assertEquals(SPAWNS, screen.choice.power());
        assertTrue(screen.doneActive());
    }

    @Test
    void modPowerAsPrimaryOnABeaconWithSpeedEnablesDone() {
        Screen screen = new Screen(4, SPEED, null, null).clickPower(SPAWNS);
        assertEquals(SPAWNS, screen.choice.power(), "The click keeps the power of the mod");
        assertNull(screen.choice.primary(), "The power of the mod takes the place of Speed");
        assertTrue(screen.doneActive());
    }

    @Test
    void modPowerAsPrimaryRemovesThePrimaryPowerTwo() {
        Screen screen = new Screen(4, SPEED, SPEED, null).clickPower(SPAWNS);
        assertEquals(SPAWNS, screen.choice.power());
        assertNull(screen.choice.primary());
        assertNull(screen.choice.secondary(), "No primary power II with a primary power of a mod");
        assertTrue(screen.doneActive());
    }

    @Test
    void modPowerAsPrimaryKeepsRegeneration() {
        Screen screen = new Screen(4, SPEED, REGENERATION, null).clickPower(SPAWNS);
        assertEquals(REGENERATION, screen.choice.secondary());
        assertTrue(screen.doneActive());
    }

    @Test
    void modPowerAsSecondaryAtLevelFourEnablesDone() {
        Screen screen = new Screen(4, null, null, null).clickPower(SHIELD);
        assertEquals(SHIELD, screen.choice.power());
        assertTrue(screen.doneActive());
        Screen withSpeed = new Screen(4, SPEED, REGENERATION, null).clickPower(SHIELD);
        assertEquals(SPEED, withSpeed.choice.primary(), "A secondary power of a mod keeps the primary power");
        assertNull(withSpeed.choice.secondary(), "A secondary power of a mod takes the place of Regeneration");
        assertTrue(withSpeed.doneActive());
    }

    @Test
    void modPowerAsSecondaryUnderLevelFourKeepsDoneDisabled() {
        assertFalse(new Screen(3, null, null, null).clickPower(SHIELD).doneActive());
    }

    @Test
    void noPowerEnablesDoneOnlyWhenTheBeaconHasAPower() {
        assertTrue(PowerChoice.canConfirm(4, NO_PRIMARY, Secondary.NONE, null, 1, true),
                "The choice removes the powers of the beacon");
        assertFalse(PowerChoice.canConfirm(4, NO_PRIMARY, Secondary.NONE, null, 1, false),
                "The beacon has no power and the choice has no power");
        assertFalse(new Screen(4, null, null, null).doneActive());
    }

    @Test
    void changeOfTheSecondaryOnlyEnablesDone() {
        Screen screen = new Screen(4, null, null, SPAWNS).clickSecondary(REGENERATION);
        assertEquals(SPAWNS, screen.choice.power(), "Regeneration keeps the primary power of the mod");
        assertEquals(REGENERATION, screen.choice.secondary());
        assertTrue(screen.doneActive());
        Screen vanilla = new Screen(4, SPEED, null, null).clickSecondary(SPEED);
        assertEquals(SPEED, vanilla.choice.secondary(), "Speed II");
        assertTrue(vanilla.doneActive());
    }

    @Test
    void vanillaPrimaryReplacesThePrimaryPowerOfAMod() {
        Screen screen = new Screen(4, null, REGENERATION, SPAWNS).clickPrimary(HASTE);
        assertNull(screen.choice.power());
        assertEquals(HASTE, screen.choice.primary());
        assertEquals(REGENERATION, screen.choice.secondary());
        assertTrue(screen.doneActive());
    }

    @Test
    void vanillaPrimaryRemovesThePrimaryPowerTwo() {
        Screen screen = new Screen(4, SPEED, SPEED, null).clickPrimary(HASTE);
        assertEquals(HASTE, screen.choice.primary());
        assertNull(screen.choice.secondary(), "The power II follows the primary power");
    }

    @Test
    void newPowerOfAModReplacesThePowerOfAMod() {
        Screen screen = new Screen(1, null, null, SPAWNS);
        assertTrue(screen.doneActive(), "The beacon keeps its power");
        screen.clickPower(CHUNKS);
        assertEquals(CHUNKS, screen.choice.power());
        assertTrue(screen.doneActive());
    }

    @Test
    void doneNeedsAPyramid() {
        assertFalse(new Screen(0, null, null, null).clickPower(SPAWNS).doneActive());
        assertFalse(PowerChoice.canConfirm(0, 0, Secondary.NONE, null, 1, true));
    }
}
