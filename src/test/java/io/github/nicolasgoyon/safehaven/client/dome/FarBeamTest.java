package io.github.nicolasgoyon.safehaven.client.dome;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class FarBeamTest {
    private static final double EPSILON = 1e-6;

    @Test
    void theFarBeamHasNoLightInTheRenderDistance() {
        assertEquals(0.0, FarBeam.fade(80, 128, 5, 512), EPSILON);
        assertEquals(0.0, FarBeam.fade(104, 128, 29, 512), EPSILON);
        assertEquals(1.0, FarBeam.fade(128, 128, 53, 512), EPSILON);
        assertEquals(1.0, FarBeam.fade(200, 128, 125, 512), EPSILON);
        assertEquals(1.0, FarBeam.fade(400, 128, 325, 512), EPSILON);
        assertTrue(FarBeam.fade(116, 128, 41, 512) > 0.0 && FarBeam.fade(116, 128, 41, 512) < 1.0);
    }

    @Test
    void theFarBeamFadesOutAsTheFarDome() {
        assertEquals(0.0, FarBeam.fade(600, 128, 525, 512), EPSILON);
        assertEquals(DomeShell.farFade(480, 512), FarBeam.fade(555, 128, 480, 512), EPSILON);
        assertEquals(0.0, FarBeam.fade(300, 128, 225, 0), EPSILON, "A far distance of 0 hides the beam");
    }

    @Test
    void theWidthGrowsWithTheDistance() {
        assertEquals(0.4, FarBeam.width(10), EPSILON);
        assertEquals(0.6, FarBeam.width(200), EPSILON);
        assertEquals(1.2, FarBeam.width(400), EPSILON);
    }

    @Test
    void theOpacityIsLimited() {
        assertEquals(0.8F, FarBeam.alpha(1.0), EPSILON);
        assertEquals(0.4F, FarBeam.alpha(0.5), EPSILON);
        assertEquals(0.0F, FarBeam.alpha(-1.0), EPSILON);
        assertEquals(0.15F, FarBeam.glowAlpha(2.0), EPSILON);
    }
}
