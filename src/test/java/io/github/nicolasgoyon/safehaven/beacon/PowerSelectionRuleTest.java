package io.github.nicolasgoyon.safehaven.beacon;

import static io.github.nicolasgoyon.safehaven.beacon.PowerSelectionRule.NO_PRIMARY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.nicolasgoyon.safehaven.api.PowerSlot;
import io.github.nicolasgoyon.safehaven.beacon.PowerSelectionRule.Secondary;
import io.github.nicolasgoyon.safehaven.beacon.PowerSelectionRule.Selection;
import org.junit.jupiter.api.Test;

class PowerSelectionRuleTest {
    @Test
    void theVanillaRuleStaysWithNoPowerOfAMod() {
        assertEquals(new Selection(true, false, false), PowerSelectionRule.resolve(1, 0, Secondary.NONE, null, 1));
        assertEquals(new Selection(false, false, false), PowerSelectionRule.resolve(2, 2, Secondary.NONE, null, 1),
                "Strength needs the level 3");
        assertEquals(new Selection(true, false, false), PowerSelectionRule.resolve(3, 2, Secondary.OTHER, null, 1),
                "The secondary power needs the level 4");
        assertEquals(new Selection(true, true, false), PowerSelectionRule.resolve(4, 2, Secondary.OTHER, null, 1));
        assertEquals(new Selection(true, true, false), PowerSelectionRule.resolve(4, 0, Secondary.UPGRADE, null, 1));
        assertEquals(new Selection(false, false, false),
                PowerSelectionRule.resolve(4, NO_PRIMARY, Secondary.UPGRADE, null, 1),
                "No upgrade with no primary power");
    }

    @Test
    void aPrimaryPowerOfAModTakesThePlaceOfTheVanillaPrimaryPower() {
        assertEquals(new Selection(false, false, true),
                PowerSelectionRule.resolve(1, 0, Secondary.NONE, PowerSlot.PRIMARY, 1),
                "No Speed or Haste with a primary power of a mod");
        assertEquals(new Selection(false, true, true),
                PowerSelectionRule.resolve(4, NO_PRIMARY, Secondary.OTHER, PowerSlot.PRIMARY, 1),
                "Regeneration stays at level 4");
        assertEquals(new Selection(false, false, true),
                PowerSelectionRule.resolve(4, 1, Secondary.UPGRADE, PowerSlot.PRIMARY, 1),
                "No primary power II");
    }

    @Test
    void aSecondaryPowerOfAModTakesThePlaceOfTheVanillaSecondaryPower() {
        assertEquals(new Selection(true, false, true),
                PowerSelectionRule.resolve(4, 0, Secondary.OTHER, PowerSlot.SECONDARY, 1));
        assertEquals(new Selection(true, false, false),
                PowerSelectionRule.resolve(3, 0, Secondary.NONE, PowerSlot.SECONDARY, 1),
                "A secondary power needs the level 4");
    }

    @Test
    void aPowerOfAModNeedsItsMinimumLevel() {
        assertFalse(PowerSelectionRule.isAvailable(PowerSlot.PRIMARY, 3, 2));
        assertTrue(PowerSelectionRule.isAvailable(PowerSlot.PRIMARY, 3, 3));
        assertTrue(PowerSelectionRule.isAvailable(PowerSlot.PRIMARY, 1, 1));
        assertFalse(PowerSelectionRule.isAvailable(PowerSlot.PRIMARY, 1, 0), "No pyramid");
        assertFalse(PowerSelectionRule.isAvailable(PowerSlot.SECONDARY, 1, 3));
        assertTrue(PowerSelectionRule.isAvailable(PowerSlot.SECONDARY, 1, 4));
        assertEquals(1, PowerSelectionRule.requiredLevel(PowerSlot.PRIMARY, 0));
        assertEquals(4, PowerSelectionRule.requiredLevel(PowerSlot.PRIMARY, 9));
        assertEquals(new Selection(true, false, false),
                PowerSelectionRule.resolve(2, 0, Secondary.NONE, PowerSlot.PRIMARY, 3),
                "Under its level, the power of the mod is refused and the vanilla power stays");
    }

    @Test
    void replaceRemovesTheVanillaPowersOfTheSlotWithNoLevelCheck() {
        assertEquals(new Selection(false, false, true),
                PowerSelectionRule.replace(true, Secondary.UPGRADE, PowerSlot.PRIMARY),
                "A primary power of a mod removes Speed and Speed II");
        assertEquals(new Selection(false, true, true),
                PowerSelectionRule.replace(true, Secondary.OTHER, PowerSlot.PRIMARY),
                "Regeneration stays");
        assertEquals(new Selection(true, false, true),
                PowerSelectionRule.replace(true, Secondary.OTHER, PowerSlot.SECONDARY),
                "A secondary power of a mod removes Regeneration");
        assertEquals(new Selection(true, true, false),
                PowerSelectionRule.replace(true, Secondary.UPGRADE, null),
                "No power of a mod: the vanilla powers stay");
        assertEquals(new Selection(false, false, false), PowerSelectionRule.replace(false, Secondary.UPGRADE, null),
                "No upgrade with no primary power");
    }

    @Test
    void resolveUsesTheRuleOfReplace() {
        for (int level = 0; level <= 4; level++) {
            for (int row = NO_PRIMARY; row <= 2; row++) {
                for (Secondary secondary : Secondary.values()) {
                    for (PowerSlot slot : new PowerSlot[] {null, PowerSlot.PRIMARY, PowerSlot.SECONDARY}) {
                        Selection resolved = PowerSelectionRule.resolve(level, row, secondary, slot, 1);
                        Selection replaced = PowerSelectionRule.replace(
                                PowerSelectionRule.isPrimaryAvailable(row, level),
                                level >= PowerSelectionRule.SECONDARY_LEVEL ? secondary : Secondary.NONE,
                                resolved.modPower() ? slot : null);
                        assertEquals(replaced, resolved, "level " + level + ", row " + row + ", " + secondary);
                    }
                }
            }
        }
    }
}
