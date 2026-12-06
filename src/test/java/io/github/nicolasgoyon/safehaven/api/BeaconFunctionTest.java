package io.github.nicolasgoyon.safehaven.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class BeaconFunctionTest {
    @Test
    void aPowerIsPrimaryAtLevelOneByDefault() {
        BeaconFunction power = BeaconFunction.builder().build();
        assertEquals(PowerSlot.PRIMARY, power.slot());
        assertEquals(1, power.minPyramidLevel());
        assertTrue(power.showsArea());
    }

    @Test
    void theBuilderSetsTheSlotAndTheLevel() {
        BeaconFunction power =
                BeaconFunction.builder().slot(PowerSlot.SECONDARY).minPyramidLevel(4).build();
        assertEquals(PowerSlot.SECONDARY, power.slot());
        assertEquals(4, power.minPyramidLevel());
        assertThrows(IllegalArgumentException.class, () -> BeaconFunction.builder().minPyramidLevel(0));
        assertThrows(IllegalArgumentException.class, () -> BeaconFunction.builder().minPyramidLevel(5));
        assertThrows(NullPointerException.class, () -> BeaconFunction.builder().slot(null));
    }
}
