package io.github.nicolasgoyon.safehaven.client.dome;

/**
 * The rules of the far dome: the visual of an area from far. This class uses no class of the game.
 *
 * <p>The far dome is a cupola: a shallow spherical cap that floats in the sky above the area, like a lid. Its centre
 * is on the vertical axis of the beacon. Its rim circle is above the beacon (client option {@code dome.elevation}),
 * and is wider than the area (client option {@code dome.width}). The height of the cap is a fraction of the diameter
 * of its sphere (client option {@code dome.capHeight}). The cap is an open surface. The surface is almost transparent.
 * The arc is bright: a vertex gets more light when the view direction is almost parallel to the surface. Thus from
 * far, the player sees a thin arc of light high above the area. The band of the cap near its rim fades out, so that
 * the ends of the arc dissolve in the sky. Near the edge and inside the area, the dome has no light, and the vertical
 * veil and the ring show the edge (see {@link DomeGeometry}).
 *
 * <p>The mesh is a fixed list of quads on a cap of a sphere of radius 1. The client scales and moves it for each dome.
 */
public final class DomeShell {
    /** The number of segments around the vertical axis. */
    public static final int SEGMENTS = 48;

    /** The number of rings from the base to the top. */
    public static final int RINGS = 12;

    /** The number of vertices of the mesh: 4 for each quad. */
    public static final int VERTEX_COUNT = SEGMENTS * RINGS * 4;

    /** The exponent of the rim function. A larger value gives a thinner rim. */
    static final double RIM_POWER = 5.0;

    /** The part of white that the color of the rim gets at the full light of the rim. */
    static final double RIM_WHITE = 0.6;

    /** The default opacity of the surface of the dome, in percent. */
    public static final int DEFAULT_SURFACE_OPACITY = 3;

    /** The default opacity of the rim of the dome, in percent. */
    public static final int DEFAULT_RIM_BRIGHTNESS = 85;

    /** The default height of the cap, in percent of the diameter of its sphere. */
    public static final int DEFAULT_CAP_HEIGHT = 25;

    /** The minimum height of the cap, in percent of the diameter of its sphere. */
    public static final int MIN_CAP_HEIGHT = 5;

    /** The maximum height of the cap, in percent of the diameter of its sphere. 50 gives a hemisphere. */
    public static final int MAX_CAP_HEIGHT = 50;

    /** The fraction of the height of the cap, from its rim, where the cap fades in. */
    static final double BASE_FADE_FRACTION = 0.35;

    /** The default height of the rim of the cap above the beacon, in percent of the radius of the area. */
    public static final int DEFAULT_ELEVATION = 100;

    /** The maximum height of the rim of the cap above the beacon, in percent of the radius of the area. */
    public static final int MAX_ELEVATION = 300;

    /** The minimum height of the rim of the cap above the beacon, in blocks. */
    public static final double MIN_ELEVATION_BLOCKS = 48.0;

    /** The default radius of the rim of the cap, in percent of the radius of the area. */
    public static final int DEFAULT_WIDTH = 150;

    /** The minimum radius of the rim of the cap, in percent of the radius of the area. */
    public static final int MIN_WIDTH = 50;

    /** The maximum radius of the rim of the cap, in percent of the radius of the area. */
    public static final int MAX_WIDTH = 300;

    /** The default horizontal distance in blocks from the edge of the area where the dome starts to fade in. */
    public static final int DEFAULT_FADE_START = 24;

    /** The default horizontal distance in blocks from the edge of the area where the dome has its full light. */
    public static final int DEFAULT_FADE_END = 128;

    /** The maximum number of domes that the client draws in one frame. The client draws the nearest domes. */
    public static final int MAX_DOMES = 16;

    /** The fraction of the far distance of the client where the dome fades out. */
    static final double FAR_FADE_FRACTION = 0.15;

    /** The fraction of the far plane distance that the farthest point of a dome can use. */
    static final double FAR_PLANE_FRACTION = 0.9;

    /** The last cap that {@link #cap(int)} made. The client uses one value of the option at a time. */
    private static Cap lastCap = new Cap(DEFAULT_CAP_HEIGHT);

    private DomeShell() {
    }

    /**
     * Gives the mesh of the cap for a height. The method keeps the last mesh, and makes a new mesh only when the height
     * changes.
     *
     * @param heightPercent the height of the cap, in percent of the diameter of its sphere
     * @return the mesh
     */
    public static Cap cap(int heightPercent) {
        int clamped = clampCapHeight(heightPercent);
        Cap cap = lastCap;
        if (cap.heightPercent() != clamped) {
            cap = new Cap(clamped);
            lastCap = cap;
        }
        return cap;
    }

    private static int clampCapHeight(int heightPercent) {
        return Math.max(MIN_CAP_HEIGHT, Math.min(MAX_CAP_HEIGHT, heightPercent));
    }

    /**
     * Gives the radius of the sphere of a cap. For a cap of height {@code h = 2 k R} and of base radius {@code a}, the
     * radius of the sphere is {@code R = a / (2 sqrt(k (1 - k)))}. For {@code k = 0.25}, {@code R = a / sqrt(0.75)}.
     *
     * @param baseRadius the radius of the base circle of the cap
     * @param heightPercent the height of the cap, in percent of the diameter of its sphere
     * @return the radius of the sphere
     */
    public static double sphereRadius(double baseRadius, int heightPercent) {
        double k = clampCapHeight(heightPercent) / 100.0;
        return baseRadius / (2.0 * Math.sqrt(k * (1.0 - k)));
    }

    /**
     * Gives the depth of the centre of the sphere of a cap below the base of the cap.
     *
     * @param baseRadius the radius of the base circle of the cap
     * @param heightPercent the height of the cap, in percent of the diameter of its sphere
     * @return the depth, 0 for a hemisphere
     */
    public static double centreDepth(double baseRadius, int heightPercent) {
        double k = clampCapHeight(heightPercent) / 100.0;
        return sphereRadius(baseRadius, heightPercent) * (1.0 - 2.0 * k);
    }

    /**
     * Gives the height of the rim of the cap above the beacon.
     *
     * @param areaRadius the radius of the area
     * @param elevationPercent the height in percent of the radius of the area
     * @return the height in blocks, {@link #MIN_ELEVATION_BLOCKS} at least
     */
    public static double elevation(double areaRadius, int elevationPercent) {
        double percent = Math.max(0, Math.min(MAX_ELEVATION, elevationPercent));
        return Math.max(MIN_ELEVATION_BLOCKS, areaRadius * percent / 100.0);
    }

    /**
     * Gives the radius of the rim of the cap.
     *
     * @param areaRadius the radius of the area
     * @param widthPercent the radius in percent of the radius of the area
     * @return the radius in blocks
     */
    public static double rimRadius(double areaRadius, int widthPercent) {
        return areaRadius * Math.max(MIN_WIDTH, Math.min(MAX_WIDTH, widthPercent)) / 100.0;
    }

    /**
     * Gives the fade of the band of the cap near its rim. The fade is smooth.
     *
     * @param heightFraction the height of the vertex above the rim, as a fraction of the height of the cap
     * @return 0 at the rim, 1 at {@link #BASE_FADE_FRACTION} of the height and higher
     */
    public static double baseFade(double heightFraction) {
        return fade(heightFraction, 0.0, BASE_FADE_FRACTION);
    }

    /**
     * Gives the distance from the camera where the vanilla fog starts. The client shows the terrain until about this
     * distance.
     *
     * @param renderDistance the render distance of the client, in blocks
     * @return the distance in blocks
     */
    public static double terrainDistance(double renderDistance) {
        return renderDistance - Math.max(4.0, Math.min(64.0, renderDistance / 10.0));
    }

    /**
     * Gives the factor that moves a dome out of the terrain distance to the edge of the terrain. The client moves the
     * base centre of the dome toward the camera by this factor, and makes the dome smaller by the same factor. Thus the
     * dome keeps its angular width, and its height above the last terrain that the player sees.
     *
     * @param toCenter the horizontal distance from the camera to the centre of the dome
     * @param terrainDistance the distance from {@link #terrainDistance(double)}
     * @return 1 when the centre is in the terrain distance, else a value less than 1
     */
    public static double groundScale(double toCenter, double terrainDistance) {
        if (toCenter <= terrainDistance || toCenter <= 0.0 || terrainDistance <= 0.0) {
            return 1.0;
        }
        return terrainDistance / toCenter;
    }

    /**
     * Gives the height of the ground under a dome that the client moves with {@link #groundScale(double, double)}.
     *
     * @param beaconY the height of the beacon
     * @param edgeGroundY the height of the ground at the terrain distance, in the direction of the dome
     * @param groundScale the factor from {@link #groundScale(double, double)}
     * @return the height of the beacon for a factor of 1, a height near the ground at the edge for a small factor
     */
    public static double baseY(double beaconY, double edgeGroundY, double groundScale) {
        return edgeGroundY + (beaconY - edgeGroundY) * groundScale;
    }

    /**
     * Gives the light of the rim at a vertex.
     *
     * @param cosine the cosine of the angle between the view direction and the normal of the surface, from -1 to 1
     * @return 1 when the view direction is parallel to the surface, 0 when it is perpendicular to the surface
     */
    public static double rim(double cosine) {
        double edgeOn = 1.0 - Math.min(1.0, Math.abs(cosine));
        return Math.pow(edgeOn, RIM_POWER);
    }

    /**
     * Gives one part (red, green or blue) of the color of a vertex. The rim is whiter than the surface, so that it shows
     * on a light sky by day.
     *
     * @param channel the part of the color of the option, from 0 to 1
     * @param rim the light of the rim, from {@link #rim(double)}
     * @return a value from {@code channel} to 1
     */
    public static float rimColor(float channel, double rim) {
        return (float) (channel + (1.0 - channel) * RIM_WHITE * Math.max(0.0, Math.min(1.0, rim)));
    }

    /**
     * Gives the opacity of a vertex of the dome.
     *
     * @param rim the light of the rim, from {@link #rim(double)}
     * @param surfacePercent the opacity of the surface, in percent
     * @param rimPercent the opacity of the rim, in percent
     * @param fade the fade of the dome, from {@link #fade(double, int, int)}
     * @return a value from 0 to 1
     */
    public static float alpha(double rim, int surfacePercent, int rimPercent, double fade) {
        double surface = clampPercent(surfacePercent);
        double value = surface + (clampPercent(rimPercent) - surface) * rim;
        return (float) Math.max(0.0, Math.min(1.0, value * fade));
    }

    private static double clampPercent(int percent) {
        return Math.max(0, Math.min(100, percent)) / 100.0;
    }

    /**
     * Gives the fade of the dome with the distance from the player to the edge of the area. The fade is smooth: its
     * slope is 0 at the start and at the end.
     *
     * @param edgeDistance the horizontal distance from the player to the edge, negative inside the area
     * @param start the distance where the dome starts to fade in
     * @param end the distance where the dome has its full light
     * @return 0 at {@code start} and nearer, 1 at {@code end} and farther, a smooth value between
     */
    public static double fade(double edgeDistance, double start, double end) {
        if (edgeDistance <= start) {
            return 0.0;
        }
        if (edgeDistance >= end) {
            return 1.0;
        }
        double t = (edgeDistance - start) / (end - start);
        return t * t * (3.0 - 2.0 * t);
    }

    /**
     * Gives the fade of the dome at the limit of the far distance of the client. The fade is smooth over the last
     * {@link #FAR_FADE_FRACTION} of the distance.
     *
     * @param edgeDistance the horizontal distance from the player to the edge of the area
     * @param farDistance the value of the client option {@code dome.farDistance}
     * @return 1 far from the limit, 0 at the limit and farther, a smooth value between
     */
    public static double farFade(double edgeDistance, int farDistance) {
        if (farDistance <= 0) {
            return 0.0;
        }
        double start = farDistance * (1.0 - FAR_FADE_FRACTION);
        return 1.0 - fade(edgeDistance, start, farDistance);
    }

    /**
     * Gives the full fade of the dome: the fade in near the area and the fade out at the far distance of the client.
     *
     * @param edgeDistance the horizontal distance from the player to the edge, negative inside the area
     * @param start the distance where the dome starts to fade in
     * @param end the distance where the dome has its full light
     * @param farDistance the value of the client option {@code dome.farDistance}
     * @return a value from 0 to 1
     */
    public static double fade(double edgeDistance, int start, int end, int farDistance) {
        return fade(edgeDistance, start, end) * farFade(edgeDistance, farDistance);
    }

    /**
     * Gives the factor that moves a dome toward the camera, so that the dome stays in front of the far plane of the
     * projection. The client multiplies the vector from the camera to each vertex by this factor. Thus the dome keeps
     * its angular size.
     *
     * @param farthest the distance from the camera to the farthest point of the dome
     * @param farPlane the distance of the far plane of the projection
     * @return 1 when the dome is in front of {@link #FAR_PLANE_FRACTION} of the far plane, else a value less than 1
     */
    public static double farScale(double farthest, double farPlane) {
        double limit = farPlane * FAR_PLANE_FRACTION;
        if (farthest <= limit || farthest <= 0.0) {
            return 1.0;
        }
        return limit / farthest;
    }

    /**
     * Selects the nearest items. The method makes no new objects.
     *
     * @param distances the distance of each item
     * @param count the number of items in {@code distances}
     * @param selected the array that gets the indices of the selected items, nearest first. Its length is the maximum
     *     number of items to select.
     * @param selectedDistances an array with the same length as {@code selected}, for the distances
     * @return the number of selected items
     */
    public static int selectNearest(double[] distances, int count, int[] selected, double[] selectedDistances) {
        int size = 0;
        int cap = selected.length;
        if (cap == 0) {
            return 0;
        }
        for (int i = 0; i < count; i++) {
            double distance = distances[i];
            if (size == cap && distance >= selectedDistances[size - 1]) {
                continue;
            }
            int position = size < cap ? size++ : size - 1;
            while (position > 0 && selectedDistances[position - 1] > distance) {
                selected[position] = selected[position - 1];
                selectedDistances[position] = selectedDistances[position - 1];
                position--;
            }
            selected[position] = i;
            selectedDistances[position] = distance;
        }
        return size;
    }

    /**
     * The mesh of a cap on a sphere of radius 1, with the centre of the sphere at the origin. The vertices are in quads:
     * 4 vertices for each quad. The position of a vertex is also the normal of the surface at this vertex.
     */
    public static final class Cap {
        private final int heightPercent;
        private final float[] positions = new float[VERTEX_COUNT * 3];
        private final float[] heights = new float[VERTEX_COUNT];
        private final float baseY;

        Cap(int heightPercent) {
            this.heightPercent = clampCapHeight(heightPercent);
            double baseSine = 1.0 - 2.0 * (this.heightPercent / 100.0);
            double baseElevation = Math.asin(baseSine);
            this.baseY = (float) baseSine;
            int i = 0;
            for (int ring = 0; ring < RINGS; ring++) {
                for (int segment = 0; segment < SEGMENTS; segment++) {
                    int[][] corners = {{segment, ring}, {segment + 1, ring}, {segment + 1, ring + 1}, {segment, ring + 1}};
                    for (int[] corner : corners) {
                        double azimuth = 2.0 * Math.PI * (corner[0] % SEGMENTS) / SEGMENTS;
                        double elevation = baseElevation + (0.5 * Math.PI - baseElevation) * corner[1] / RINGS;
                        double horizontal = Math.cos(elevation);
                        double y = Math.sin(elevation);
                        heights[i] = (float) ((y - baseSine) / (1.0 - baseSine));
                        positions[i * 3] = (float) (horizontal * Math.cos(azimuth));
                        positions[i * 3 + 1] = (float) y;
                        positions[i * 3 + 2] = (float) (horizontal * Math.sin(azimuth));
                        i++;
                    }
                }
            }
        }

        /**
         * Gives the height of the cap.
         *
         * @return the height, in percent of the diameter of the sphere
         */
        public int heightPercent() {
            return heightPercent;
        }

        /**
         * Gives the height of the base circle on the sphere of radius 1.
         *
         * @return the Y coordinate of the base, 0 for a hemisphere
         */
        public float baseY() {
            return baseY;
        }

        /**
         * Gives the X coordinate of a vertex.
         *
         * @param vertex the index of the vertex, from 0 to {@link #VERTEX_COUNT} - 1
         * @return the X coordinate, also the X part of the normal
         */
        public float x(int vertex) {
            return positions[vertex * 3];
        }

        /**
         * Gives the Y coordinate of a vertex.
         *
         * @param vertex the index of the vertex, from 0 to {@link #VERTEX_COUNT} - 1
         * @return the Y coordinate, from {@link #baseY()} to 1, also the Y part of the normal
         */
        public float y(int vertex) {
            return positions[vertex * 3 + 1];
        }

        /**
         * Gives the Z coordinate of a vertex.
         *
         * @param vertex the index of the vertex, from 0 to {@link #VERTEX_COUNT} - 1
         * @return the Z coordinate, also the Z part of the normal
         */
        public float z(int vertex) {
            return positions[vertex * 3 + 2];
        }

        /**
         * Gives the height of a vertex above the base, as a fraction of the height of the cap.
         *
         * @param vertex the index of the vertex, from 0 to {@link #VERTEX_COUNT} - 1
         * @return 0 at the base, 1 at the top
         */
        public float heightFraction(int vertex) {
            return heights[vertex];
        }
    }
}
