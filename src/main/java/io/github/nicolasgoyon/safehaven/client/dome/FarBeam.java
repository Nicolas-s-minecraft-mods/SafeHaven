package io.github.nicolasgoyon.safehaven.client.dome;

/**
 * The rules of the far beam: a thin beam that the client draws for a beacon out of its render distance. In the render
 * distance, the vanilla beam shows. This class uses no class of the game.
 *
 * <p>The far beam is a vertical quad that turns to the camera. Its width grows with the distance, so that it keeps
 * about the same width on the screen. It fades in over the last {@link #FADE_IN_BLOCKS} blocks of the render distance,
 * and it fades out as the far dome at the far distance of the client.
 */
public final class FarBeam {
    /** The width of the beam, as a fraction of the distance from the camera. */
    static final double WIDTH_FRACTION = 0.003;

    /** The minimum width of the beam, in blocks. The vanilla beam is 0.4 blocks wide. */
    static final double MIN_WIDTH = 0.4;

    /** The width of the glow around the beam, as a factor of the width of the beam. */
    public static final double GLOW_FACTOR = 3.0;

    /** The opacity of the beam at its full light. */
    static final double ALPHA = 0.8;

    /** The opacity of the glow at its full light. */
    static final double GLOW_ALPHA = 0.15;

    /** The length in blocks where the far beam fades in, before the end of the render distance. */
    static final double FADE_IN_BLOCKS = 24.0;

    /** The height of the beam above the beacon, in blocks. The vanilla beam has the same height. */
    public static final double HEIGHT = 2048.0;

    private FarBeam() {
    }

    /**
     * Gives the width of the beam.
     *
     * @param distance the horizontal distance from the camera to the beacon
     * @return the width in blocks
     */
    public static double width(double distance) {
        return Math.max(MIN_WIDTH, distance * WIDTH_FRACTION);
    }

    /**
     * Gives the fade of the beam. The far beam has no light in the render distance, where the vanilla beam shows.
     *
     * @param distance the horizontal distance from the camera to the beacon
     * @param renderDistance the render distance of the client, in blocks
     * @param edgeDistance the horizontal distance from the camera to the edge of the area
     * @param farDistance the value of the client option {@code dome.farDistance}
     * @return a value from 0 to 1
     */
    public static double fade(double distance, double renderDistance, double edgeDistance, int farDistance) {
        double in = DomeShell.fade(distance, renderDistance - FADE_IN_BLOCKS, renderDistance);
        return in * DomeShell.farFade(edgeDistance, farDistance);
    }

    /**
     * Gives the opacity of the beam.
     *
     * @param fade the fade from {@link #fade(double, double, double, int)}
     * @return a value from 0 to 1
     */
    public static float alpha(double fade) {
        return (float) (ALPHA * Math.max(0.0, Math.min(1.0, fade)));
    }

    /**
     * Gives the opacity of the glow around the beam.
     *
     * @param fade the fade from {@link #fade(double, double, double, int)}
     * @return a value from 0 to 1
     */
    public static float glowAlpha(double fade) {
        return (float) (GLOW_ALPHA * Math.max(0.0, Math.min(1.0, fade)));
    }
}
