package io.github.nicolasgoyon.safehaven.client.dome;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DomeShellTest {
    private static final double EPSILON = 1e-6;

    @Test
    void theMeshHasAFixedSmallSize() {
        assertEquals(2304, DomeShell.VERTEX_COUNT);
        assertEquals(DomeShell.SEGMENTS * DomeShell.RINGS * 4, DomeShell.VERTEX_COUNT);
    }

    @Test
    void eachVertexIsOnTheCapOfTheUnitSphere() {
        for (int percent : new int[] {DomeShell.DEFAULT_CAP_HEIGHT, DomeShell.MAX_CAP_HEIGHT, 10}) {
            DomeShell.Cap cap = DomeShell.cap(percent);
            double baseY = 1.0 - 2.0 * percent / 100.0;
            assertEquals(baseY, cap.baseY(), 1e-6);
            float minY = 1.0F;
            float maxY = -1.0F;
            for (int v = 0; v < DomeShell.VERTEX_COUNT; v++) {
                double x = cap.x(v);
                double y = cap.y(v);
                double z = cap.z(v);
                assertEquals(1.0, Math.sqrt(x * x + y * y + z * z), 1e-5, "Vertex " + v);
                assertTrue(y >= baseY - 1e-6, "Vertex " + v + " is under the base");
                assertEquals((y - baseY) / (1.0 - baseY), cap.heightFraction(v), 1e-5);
                minY = Math.min(minY, (float) y);
                maxY = Math.max(maxY, (float) y);
            }
            assertEquals(baseY, minY, 1e-6, "The cap touches its base circle");
            assertEquals(1.0, maxY, 1e-6, "The cap has a top");
        }
        assertEquals(0.0, DomeShell.cap(DomeShell.MAX_CAP_HEIGHT).baseY(), 1e-6, "50 % gives a hemisphere");
    }

    @Test
    void theDefaultCapIsAQuarterOfTheSphereDiameter() {
        double base = 75.0;
        double sphere = DomeShell.sphereRadius(base, DomeShell.DEFAULT_CAP_HEIGHT);
        assertEquals(base / Math.sqrt(0.75), sphere, 1e-9);
        double depth = DomeShell.centreDepth(base, DomeShell.DEFAULT_CAP_HEIGHT);
        double height = sphere - depth;
        assertEquals(0.25 * 2.0 * sphere, height, 1e-9, "The cap height is 25 % of the diameter");
        assertEquals(base, Math.sqrt(sphere * sphere - depth * depth), 1e-9, "The base circle is the area circle");
        assertEquals(base * DomeShell.cap(DomeShell.DEFAULT_CAP_HEIGHT).baseY() / Math.sqrt(0.75), depth, 1e-4);
        assertEquals(base, DomeShell.sphereRadius(base, 50), 1e-9, "A hemisphere has the radius of the area");
        assertEquals(0.0, DomeShell.centreDepth(base, 50), 1e-9);
        assertEquals(DomeShell.sphereRadius(base, 5), DomeShell.sphereRadius(base, 1), 1e-9, "The minimum is 5 %");
    }

    @Test
    void theBandNearTheRimOfTheCapFadesIn() {
        assertEquals(0.0, DomeShell.baseFade(0.0), EPSILON, "No line at the rim");
        assertEquals(1.0, DomeShell.baseFade(0.35), EPSILON);
        assertEquals(1.0, DomeShell.baseFade(1.0), EPSILON);
        assertTrue(DomeShell.baseFade(0.05) < DomeShell.baseFade(0.25));
    }

    @Test
    void theCapFloatsAboveTheAreaAndIsWiderThanTheArea() {
        assertEquals(75.0, DomeShell.elevation(75, DomeShell.DEFAULT_ELEVATION), EPSILON);
        assertEquals(112.5, DomeShell.elevation(75, 150), EPSILON);
        assertEquals(48.0, DomeShell.elevation(20, DomeShell.DEFAULT_ELEVATION), EPSILON, "A small area");
        assertEquals(48.0, DomeShell.elevation(75, 0), EPSILON, "The minimum height");
        assertEquals(225.0, DomeShell.elevation(75, 1000), EPSILON, "The maximum is 300 %");
        assertEquals(112.5, DomeShell.rimRadius(75, DomeShell.DEFAULT_WIDTH), EPSILON);
        assertEquals(37.5, DomeShell.rimRadius(75, 10), EPSILON, "The minimum is 50 %");
        assertEquals(225.0, DomeShell.rimRadius(75, 900), EPSILON, "The maximum is 300 %");
    }

    @Test
    void aDomeOutOfTheTerrainStandsOnTheEdgeOfTheTerrain() {
        assertEquals(128 - 12.8, DomeShell.terrainDistance(128), EPSILON);
        assertEquals(32 - 4, DomeShell.terrainDistance(32), EPSILON);
        assertEquals(512 - 51.2, DomeShell.terrainDistance(512), EPSILON);
        assertEquals(1024 - 64, DomeShell.terrainDistance(1024), EPSILON);
        assertEquals(1.0, DomeShell.groundScale(100, 115.2), EPSILON, "In the terrain distance");
        assertEquals(115.2 / 400, DomeShell.groundScale(400, 115.2), EPSILON);
        assertEquals(67.0, DomeShell.baseY(67.0, 63.0, 1.0), EPSILON, "In the terrain, at the beacon");
        assertEquals(64.0, DomeShell.baseY(67.0, 63.0, 0.25), EPSILON);
        assertEquals(63.0, DomeShell.baseY(67.0, 63.0, 0.0), EPSILON);
        double previous = 67.0;
        for (int d = 100; d <= 600; d++) {
            double y = DomeShell.baseY(67.0, 63.0, DomeShell.groundScale(d, 115.2));
            assertTrue(Math.abs(y - previous) < 0.1, "No jump of the base at " + d);
            previous = y;
        }
    }

    @Test
    void theRimIsBrightWhenTheViewIsParallelToTheSurface() {
        assertEquals(1.0, DomeShell.rim(0.0), EPSILON);
        assertEquals(0.0, DomeShell.rim(1.0), EPSILON);
        assertEquals(0.0, DomeShell.rim(-1.0), EPSILON);
        assertEquals(DomeShell.rim(0.3), DomeShell.rim(-0.3), EPSILON);
        assertTrue(DomeShell.rim(0.1) > DomeShell.rim(0.5));
        assertEquals(0.0, DomeShell.rim(1.5), EPSILON);
    }

    @Test
    void theRimIsWhiterThanTheSurface() {
        assertEquals(0.4F, DomeShell.rimColor(0.4F, 0.0), EPSILON);
        assertEquals(0.4F + 0.6F * 0.6F, DomeShell.rimColor(0.4F, 1.0), EPSILON);
        assertEquals(1.0F, DomeShell.rimColor(1.0F, 1.0), EPSILON);
        assertTrue(DomeShell.rimColor(0.4F, 0.5) < DomeShell.rimColor(0.4F, 1.0));
    }

    @Test
    void theAlphaGoesFromTheSurfaceToTheRim() {
        assertEquals(0.04F, DomeShell.alpha(0.0, 4, 70, 1.0), EPSILON);
        assertEquals(0.70F, DomeShell.alpha(1.0, 4, 70, 1.0), EPSILON);
        assertEquals(0.35F, DomeShell.alpha(1.0, 4, 70, 0.5), EPSILON);
        assertEquals(0.0F, DomeShell.alpha(1.0, 4, 70, 0.0), EPSILON);
        assertEquals(1.0F, DomeShell.alpha(1.0, 4, 300, 1.0), EPSILON);
        assertEquals(0.0F, DomeShell.alpha(0.0, -5, 70, 1.0), EPSILON);
    }

    @Test
    void theDomeFadesInSmoothlyWithTheDistanceFromTheEdge() {
        assertEquals(0.0, DomeShell.fade(-30, 24, 128), EPSILON, "Inside the area");
        assertEquals(0.0, DomeShell.fade(24, 24, 128), EPSILON);
        assertEquals(0.5, DomeShell.fade(76, 24, 128), EPSILON);
        assertEquals(1.0, DomeShell.fade(128, 24, 128), EPSILON);
        assertEquals(1.0, DomeShell.fade(1000, 24, 128), EPSILON);
        double previous = 0.0;
        for (int d = 24; d <= 128; d++) {
            double value = DomeShell.fade(d, 24, 128);
            assertTrue(value >= previous, "The fade only goes up");
            assertTrue(value - previous < 0.02, "No pop at " + d);
            previous = value;
        }
        assertEquals(1.0, DomeShell.fade(25, 24, 24), EPSILON, "With no fade length, a step");
    }

    @Test
    void theDomeFadesOutSmoothlyAtTheFarDistanceOfTheClient() {
        assertEquals(1.0, DomeShell.farFade(100, 512), EPSILON);
        assertEquals(1.0, DomeShell.farFade(435, 512), EPSILON);
        assertEquals(0.0, DomeShell.farFade(512, 512), EPSILON);
        assertEquals(0.0, DomeShell.farFade(900, 512), EPSILON);
        assertEquals(0.0, DomeShell.farFade(10, 0), EPSILON, "A far distance of 0 hides the dome");
        double previous = 1.0;
        for (int d = 430; d <= 512; d++) {
            double value = DomeShell.farFade(d, 512);
            assertTrue(value <= previous, "The fade only goes down");
            assertTrue(previous - value < 0.03, "No pop at " + d);
            previous = value;
        }
        assertEquals(0.0, DomeShell.fade(10, 24, 128, 512), EPSILON, "Near the edge");
        assertEquals(1.0, DomeShell.fade(300, 24, 128, 512), EPSILON, "At 300 blocks");
        assertEquals(0.0, DomeShell.fade(600, 24, 128, 512), EPSILON, "Out of the far distance");
    }

    @Test
    void aDomeBehindTheFarPlaneMovesTowardTheCamera() {
        assertEquals(1.0, DomeShell.farScale(400, 512), EPSILON);
        double scale = DomeShell.farScale(1000, 512);
        assertEquals(512 * 0.9 / 1000, scale, EPSILON);
        assertTrue(1000 * scale < 512);
    }

    @Test
    void theSelectionKeepsTheNearestItemsInOrder() {
        double[] distances = {50, 10, 70, 30, 20, 90, 5};
        int[] selected = new int[3];
        double[] selectedDistances = new double[3];
        assertEquals(3, DomeShell.selectNearest(distances, distances.length, selected, selectedDistances));
        assertArrayEquals(new int[] {6, 1, 4}, selected);
        assertArrayEquals(new double[] {5, 10, 20}, selectedDistances, EPSILON);
        assertEquals(2, DomeShell.selectNearest(distances, 2, selected, selectedDistances));
        assertEquals(1, selected[0]);
        assertEquals(0, DomeShell.selectNearest(distances, 7, new int[0], new double[0]));
    }
}
