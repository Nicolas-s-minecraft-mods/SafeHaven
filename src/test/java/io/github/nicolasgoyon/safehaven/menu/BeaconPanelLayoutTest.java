package io.github.nicolasgoyon.safehaven.menu;

import static io.github.nicolasgoyon.safehaven.menu.BeaconPanelLayout.BUTTON_SIZE;
import static io.github.nicolasgoyon.safehaven.menu.BeaconPanelLayout.HEIGHT;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class BeaconPanelLayoutTest {
    /** A rectangle in pixels, from the top left corner of the panel. */
    private record Box(String name, int x, int y, int width, int height) {
        boolean overlaps(Box other) {
            return x < other.x + other.width
                    && other.x < x + width
                    && y < other.y + other.height
                    && other.y < y + height;
        }

        boolean isInside(int left, int top, int right, int bottom) {
            return x >= left && y >= top && x + width <= right && y + height <= bottom;
        }
    }

    /** The first and the last rows of the dark area in the vanilla texture, without the edges. */
    private static final int DARK_TOP = 7;

    private static final int DARK_BOTTOM = 98;

    /** The left edge of the dark area of "Secondary Power" in the vanilla texture, after the divider. */
    private static final int VANILLA_SECONDARY_LEFT = 117;

    /** The right edge of the dark area of "Secondary Power" in the vanilla texture. */
    private static final int VANILLA_SECONDARY_RIGHT = 222;

    /** The pyramid icons at the left of the vanilla primary rows. */
    private static final int PYRAMID_RIGHT = 38;

    /** The numbers of powers of the mods that the tests check. */
    private static final int MAX_TESTED_POWERS = 12;

    private static int shifted(int vanillaX, int extra) {
        return BeaconPanelLayout.shiftedX(vanillaX, extra);
    }

    /** The elements of the vanilla beacon screen, at their positions in the panel of the mod. */
    private static List<Box> vanillaElements(int extra) {
        List<Box> boxes = new ArrayList<>();
        int[][] primary = {{53, 22}, {77, 22}, {53, 47}, {77, 47}, {65, 72}};
        for (int[] button : primary) {
            boxes.add(new Box("primary power", shifted(button[0], extra), button[1], BUTTON_SIZE, BUTTON_SIZE));
        }
        boxes.add(new Box("pyramid icons", 18, 20, PYRAMID_RIGHT - 18, 76));
        boxes.add(new Box("secondary power", shifted(144, extra), 47, BUTTON_SIZE, BUTTON_SIZE));
        boxes.add(new Box("secondary power II", shifted(168, extra), 47, BUTTON_SIZE, BUTTON_SIZE));
        boxes.add(new Box("confirm", shifted(BeaconPanelLayout.VANILLA_CONFIRM_X, extra), BeaconPanelLayout.CONFIRM_Y,
                BUTTON_SIZE, BUTTON_SIZE));
        boxes.add(new Box("cancel", shifted(BeaconPanelLayout.VANILLA_CANCEL_X, extra), BeaconPanelLayout.CONFIRM_Y,
                BUTTON_SIZE, BUTTON_SIZE));
        boxes.add(new Box(
                "inventory",
                BeaconPanelLayout.INVENTORY_LEFT,
                BeaconPanelLayout.INVENTORY_TOP,
                BeaconPanelLayout.INVENTORY_RIGHT - BeaconPanelLayout.INVENTORY_LEFT,
                BeaconPanelLayout.INVENTORY_BOTTOM - BeaconPanelLayout.INVENTORY_TOP));
        return boxes;
    }

    /** The elements of the mod for a number of primary and secondary powers of the mods. */
    private static List<Box> modElements(int primaryPowers, int secondaryPowers) {
        int extra = BeaconPanelLayout.extraWidth(primaryPowers);
        List<Box> boxes = new ArrayList<>();
        for (int i = 0; i < Math.min(primaryPowers, BeaconPanelLayout.MAX_PRIMARY_POWERS); i++) {
            boxes.add(new Box("primary power of a mod " + i, BeaconPanelLayout.primaryX(i),
                    BeaconPanelLayout.primaryY(i), BUTTON_SIZE, BUTTON_SIZE));
        }
        int secondaryShown = Math.min(secondaryPowers, BeaconPanelLayout.MAX_SECONDARY_POWERS);
        for (int i = 0; i < secondaryShown; i++) {
            boxes.add(new Box("secondary power of a mod " + i, BeaconPanelLayout.secondaryX(i, secondaryShown, extra),
                    BeaconPanelLayout.MOD_SECONDARY_Y, BUTTON_SIZE, BUTTON_SIZE));
        }
        boxes.add(new Box("stock slot", BeaconPanelLayout.slotX(extra) - 1, BeaconPanelLayout.SLOT_Y - 1,
                BeaconPanelLayout.SLOT_FRAME, BeaconPanelLayout.SLOT_FRAME));
        boxes.add(new Box("consumable icons", BeaconPanelLayout.ROW_ICON_X, BeaconPanelLayout.ROW_ICON_Y,
                BeaconPanelLayout.ROW_TEXT_X - BeaconPanelLayout.ROW_ICON_X - 1, BeaconPanelLayout.ICON_SIZE));
        boxes.add(new Box(
                "texts of the consumable row",
                BeaconPanelLayout.ROW_TEXT_X,
                BeaconPanelLayout.rowTextY(0),
                BeaconPanelLayout.rowTextRight(extra) - BeaconPanelLayout.ROW_TEXT_X,
                (BeaconPanelLayout.ROW_LINES - 1) * BeaconPanelLayout.ROW_LINE_HEIGHT + BeaconPanelLayout.FONT_HEIGHT));
        return boxes;
    }

    @Test
    void panelFitsInTheSmallestGuiArea() {
        for (int powers = 0; powers <= MAX_TESTED_POWERS; powers++) {
            int width = BeaconPanelLayout.width(powers);
            assertTrue(width <= BeaconPanelLayout.MIN_GUI_WIDTH, powers + " powers: the panel fits in 320 pixels");
            assertTrue(width >= BeaconPanelLayout.VANILLA_WIDTH);
        }
        assertEquals(278, BeaconPanelLayout.width(2), "The width with the two powers of SafeHaven");
        assertEquals(303, BeaconPanelLayout.width(BeaconPanelLayout.MAX_PRIMARY_POWERS));
        assertTrue(HEIGHT <= BeaconPanelLayout.MIN_GUI_HEIGHT, "The panel fits in 240 scaled pixels");
    }

    @Test
    void primaryPowersUseUpToThreeColumns() {
        assertEquals(0, BeaconPanelLayout.primaryColumns(0));
        assertEquals(1, BeaconPanelLayout.primaryColumns(1));
        assertEquals(1, BeaconPanelLayout.primaryColumns(3));
        assertEquals(2, BeaconPanelLayout.primaryColumns(4));
        assertEquals(3, BeaconPanelLayout.primaryColumns(9));
        assertEquals(3, BeaconPanelLayout.primaryColumns(20), "The screen shows at most 9 primary powers");
        assertEquals(BeaconPanelLayout.MIN_EXTRA_WIDTH, BeaconPanelLayout.extraWidth(0));
    }

    @Test
    void gameGivesTheGuiScaleOfTheWindow() {
        assertEquals(1, BeaconPanelLayout.guiScale(854, 480, 1));
        assertEquals(2, BeaconPanelLayout.guiScale(854, 480, 2));
        assertEquals(2, BeaconPanelLayout.guiScale(854, 480, 3), "The game limits the scale to the window");
        assertEquals(2, BeaconPanelLayout.guiScale(854, 480, 4), "The game limits the scale to the window");
        assertEquals(2, BeaconPanelLayout.guiScale(854, 480, 0), "Auto scale");
        assertEquals(4, BeaconPanelLayout.guiScale(1920, 1080, 4));
        assertEquals(427, BeaconPanelLayout.scaledSize(854, 2));
        assertEquals(240, BeaconPanelLayout.scaledSize(480, 2));
        assertEquals(480, BeaconPanelLayout.scaledSize(1920, 4));
    }

    @Test
    void panelFitsAtAllGuiScales() {
        int[][] windows = {{854, 480}, {640, 480}, {1280, 720}, {1366, 768}, {1920, 1080}, {2560, 1440}, {3840, 2160}};
        for (int[] window : windows) {
            for (int option = 0; option <= 4; option++) {
                for (int powers = 0; powers <= MAX_TESTED_POWERS; powers++) {
                    assertTrue(
                            BeaconPanelLayout.fits(window[0], window[1], option, powers),
                            "The panel fits in " + window[0] + "x" + window[1] + " at the GUI scale option " + option);
                }
            }
        }
    }

    @Test
    void fitsRefusesAPanelLargerThanTheGuiArea() {
        // A window of 300x200 pixels gives the GUI scale 1 and 300x200 scaled pixels: the panel does not fit.
        assertFalse(BeaconPanelLayout.fits(300, 200, 0, 2));
    }

    @Test
    void allElementsAreInsideThePanel() {
        for (int primary = 0; primary <= MAX_TESTED_POWERS; primary++) {
            for (int secondary = 0; secondary <= 6; secondary++) {
                int right = BeaconPanelLayout.width(primary) - 4;
                List<Box> all = new ArrayList<>(modElements(primary, secondary));
                all.addAll(vanillaElements(BeaconPanelLayout.extraWidth(primary)));
                for (Box box : all) {
                    assertTrue(box.isInside(4, 4, right, HEIGHT - 4), box.name() + " is inside the panel");
                }
            }
        }
    }

    @Test
    void powerButtonsAreInTheDarkSections() {
        for (int primary = 0; primary <= MAX_TESTED_POWERS; primary++) {
            int extra = BeaconPanelLayout.extraWidth(primary);
            int primaryRight = BeaconPanelLayout.VANILLA_PRIMARY_RIGHT + extra;
            for (Box box : modElements(primary, 6)) {
                if (box.name().startsWith("primary")) {
                    assertTrue(
                            box.isInside(BeaconPanelLayout.PRIMARY_LEFT, DARK_TOP, primaryRight, DARK_BOTTOM),
                            box.name() + " is in \"Primary Power\"");
                } else if (box.name().startsWith("secondary")) {
                    assertTrue(
                            box.isInside(
                                    VANILLA_SECONDARY_LEFT + extra,
                                    DARK_TOP,
                                    VANILLA_SECONDARY_RIGHT + extra,
                                    DARK_BOTTOM),
                            box.name() + " is in \"Secondary Power\"");
                }
            }
        }
    }

    @Test
    void primaryPowersUseTheRowsOfTheVanillaPrimaryPowers() {
        assertEquals(22, BeaconPanelLayout.primaryY(0));
        assertEquals(47, BeaconPanelLayout.primaryY(1));
        assertEquals(72, BeaconPanelLayout.primaryY(2));
        assertEquals(22, BeaconPanelLayout.primaryY(3));
        assertEquals(BeaconPanelLayout.primaryX(0) + BeaconPanelLayout.BUTTON_STEP_X, BeaconPanelLayout.primaryX(3));
    }

    @Test
    void noElementOverlapsAnotherElement() {
        for (int primary = 0; primary <= MAX_TESTED_POWERS; primary++) {
            for (int secondary = 0; secondary <= 6; secondary++) {
                List<Box> mod = modElements(primary, secondary);
                for (Box box : mod) {
                    for (Box vanilla : vanillaElements(BeaconPanelLayout.extraWidth(primary))) {
                        assertFalse(box.overlaps(vanilla), box.name() + " overlaps the vanilla " + vanilla.name());
                    }
                }
                for (int i = 0; i < mod.size(); i++) {
                    for (int j = i + 1; j < mod.size(); j++) {
                        assertFalse(mod.get(i).overlaps(mod.get(j)),
                                mod.get(i).name() + " overlaps " + mod.get(j).name());
                    }
                }
            }
        }
    }

    @Test
    void consumableRowHasRoomForItsTexts() {
        for (int primary = 0; primary <= MAX_TESTED_POWERS; primary++) {
            int extra = BeaconPanelLayout.extraWidth(primary);
            assertTrue(BeaconPanelLayout.rowTextRight(extra) - BeaconPanelLayout.ROW_TEXT_X >= 90,
                    "The texts of the row have 90 pixels or more");
        }
        int lastLineBottom = BeaconPanelLayout.rowTextY(BeaconPanelLayout.ROW_LINES - 1) + BeaconPanelLayout.FONT_HEIGHT;
        assertTrue(lastLineBottom <= BeaconPanelLayout.INVENTORY_TOP, "The texts are above the inventory");
        assertTrue(BeaconPanelLayout.rowTextY(0) > DARK_BOTTOM + 2, "The texts are under the dark sections");
    }

    @Test
    void texturePartsMakeThePanel() {
        assertTrue(BeaconPanelLayout.LOWER_SPLIT > BeaconPanelLayout.INVENTORY_RIGHT,
                "The lower split has no slot of the inventory");
        assertTrue(BeaconPanelLayout.UPPER_SPLIT < BeaconPanelLayout.VANILLA_PRIMARY_RIGHT,
                "The upper split is in the dark area of \"Primary Power\"");
        assertTrue(BeaconPanelLayout.UPPER_HEIGHT <= BeaconPanelLayout.INVENTORY_TOP,
                "The upper part ends above the inventory");
        assertTrue(BeaconPanelLayout.ROW_BOTTOM <= BeaconPanelLayout.INVENTORY_TOP);
        assertEquals(BeaconPanelLayout.VANILLA_SLOT_X + 40 + BeaconPanelLayout.SECONDARY_EXTRA / 2,
                BeaconPanelLayout.slotX(40), "The stock slot moves with the right part");
        assertEquals(100, BeaconPanelLayout.shiftedX(100, 40), "The left part does not move");
    }

    /** The width of "Pouvoir secondaire", the longest title of the game languages of the mod, in the font of the game. */
    private static final int LONGEST_TITLE_WIDTH = 98;

    @Test
    void titlesHaveAMarginInTheirSections() {
        for (int primary = 0; primary <= MAX_TESTED_POWERS; primary++) {
            int extra = BeaconPanelLayout.extraWidth(primary);
            int secondaryRoom = BeaconPanelLayout.titleRoom(
                    BeaconPanelLayout.secondaryLeft(extra), BeaconPanelLayout.secondaryRight(extra));
            assertTrue(secondaryRoom >= LONGEST_TITLE_WIDTH,
                    "\"Pouvoir secondaire\" has a margin of " + BeaconPanelLayout.TITLE_MARGIN + " pixels");
            int primaryRoom = BeaconPanelLayout.titleRoom(
                    BeaconPanelLayout.PRIMARY_LEFT, BeaconPanelLayout.primaryRight(extra));
            assertTrue(primaryRoom >= LONGEST_TITLE_WIDTH, "\"Pouvoir primaire\" has a margin");
            int center = BeaconPanelLayout.secondaryLabelX(extra);
            assertTrue(center - LONGEST_TITLE_WIDTH / 2
                    >= BeaconPanelLayout.secondaryLeft(extra) + BeaconPanelLayout.TITLE_MARGIN,
                    "The centered title is not near the left edge");
            assertTrue(center + LONGEST_TITLE_WIDTH / 2
                    <= BeaconPanelLayout.secondaryRight(extra) - BeaconPanelLayout.TITLE_MARGIN,
                    "The centered title is not near the right edge");
        }
    }

    @Test
    void secondarySplitsAreInTheDarkAreaOfSecondaryPower() {
        assertTrue(BeaconPanelLayout.SECONDARY_LEFT_SPLIT > VANILLA_SECONDARY_LEFT);
        assertTrue(BeaconPanelLayout.SECONDARY_LEFT_SPLIT <= 144, "The split is at the left of the vanilla buttons");
        assertTrue(BeaconPanelLayout.SECONDARY_RIGHT_SPLIT >= 168 + BUTTON_SIZE,
                "The split is at the right of the vanilla buttons");
        assertTrue(BeaconPanelLayout.SECONDARY_RIGHT_SPLIT < BeaconPanelLayout.VANILLA_SECONDARY_RIGHT);
        assertEquals(BeaconPanelLayout.width(0) - BeaconPanelLayout.VANILLA_WIDTH
                        - BeaconPanelLayout.extraWidth(0),
                BeaconPanelLayout.SECONDARY_EXTRA, "The panel gets the columns of \"Secondary Power\"");
    }
}
