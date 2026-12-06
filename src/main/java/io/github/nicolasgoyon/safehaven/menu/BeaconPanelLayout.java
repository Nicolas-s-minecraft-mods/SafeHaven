package io.github.nicolasgoyon.safehaven.menu;

/**
 * The layout of the beacon screen of the mod. This class uses no class of the game. The menu and the screen use it.
 *
 * <p>The panel is the vanilla beacon panel, wider by {@link #extraWidth(int)} columns and by
 * {@link #SECONDARY_EXTRA} columns. The section "Primary Power" gets the extra columns. The section "Secondary Power"
 * gets {@link #SECONDARY_EXTRA} columns, so that a long title has a margin at each side. It shows the vanilla primary powers, then the primary powers of the mods in columns of 3
 * buttons, on the rows of the vanilla powers. The section "Secondary Power" shows the secondary powers of the mods on
 * a row under the vanilla secondary powers.
 *
 * <p>The row of the vanilla payment items is the consumable row: the icons of the consumables, three lines of text
 * (the stock, the cost and the state) and the stock slot in place of the payment slot. The buttons "Done" and "Cancel"
 * stay at the right of the stock slot.
 *
 * <p>The screen draws the panel from the vanilla texture {@code textures/gui/container/beacon.png}. The upper part
 * (the dark sections and the consumable row) splits at the column {@link #UPPER_SPLIT}. The lower part (the inventory)
 * splits at the column {@link #LOWER_SPLIT}, at the right of the inventory. At each split, the screen stretches one
 * column of the texture to the extra width. The upper part also splits at the columns {@link #SECONDARY_LEFT_SPLIT}
 * and {@link #SECONDARY_RIGHT_SPLIT} in "Secondary Power". Each of these splits gets half of {@link #SECONDARY_EXTRA}.
 * Thus the vanilla buttons stay at the center of "Secondary Power", and the slots of the inventory keep their vanilla
 * positions.
 *
 * <p>All the positions are in pixels, from the top left corner of the panel.
 */
public final class BeaconPanelLayout {
    /** The width of the vanilla beacon panel. */
    public static final int VANILLA_WIDTH = 230;

    /** The height of the panel. It is the height of the vanilla beacon panel. */
    public static final int HEIGHT = 219;

    /** The smallest width of the GUI area that the game gives, in scaled pixels. */
    public static final int MIN_GUI_WIDTH = 320;

    /** The smallest height of the GUI area that the game gives, in scaled pixels. */
    public static final int MIN_GUI_HEIGHT = 240;

    /** The column of the texture where the upper part splits: in the dark area of "Primary Power". */
    public static final int UPPER_SPLIT = 112;

    /** The columns that the section "Secondary Power" has more than in vanilla. */
    public static final int SECONDARY_EXTRA = 8;

    /** The column of the texture where the upper part splits at the left of the vanilla secondary buttons. */
    public static final int SECONDARY_LEFT_SPLIT = 120;

    /** The column of the texture where the upper part splits at the right of the vanilla secondary buttons. */
    public static final int SECONDARY_RIGHT_SPLIT = 212;

    /** The left edge of the dark area of "Secondary Power" in the vanilla texture, after the divider. */
    public static final int VANILLA_SECONDARY_LEFT = 117;

    /** The first column after the dark area of "Secondary Power" in the vanilla texture. */
    public static final int VANILLA_SECONDARY_RIGHT = 220;

    /** The smallest space between a title and the edge of its dark section. */
    public static final int TITLE_MARGIN = 4;

    /** The column of the texture where the lower part splits: at the right of the inventory. */
    public static final int LOWER_SPLIT = 205;

    /** The height of the upper part: the dark sections and the consumable row, above the inventory. */
    public static final int UPPER_HEIGHT = 132;

    /** The right edge of the dark area of "Primary Power" in the vanilla texture. */
    public static final int VANILLA_PRIMARY_RIGHT = 113;

    /** The left edge of the dark area of "Primary Power". */
    public static final int PRIMARY_LEFT = 8;

    /** The smallest extra width: the consumable row needs it for its texts. */
    public static final int MIN_EXTRA_WIDTH = 40;

    /** The size of a power button. It is the size of a vanilla power button. */
    public static final int BUTTON_SIZE = 22;

    /** The distance between two power buttons. It is the distance between two vanilla power buttons. */
    public static final int BUTTON_STEP_X = 24;

    /** The distance between two rows of power buttons. It is the distance between two vanilla power rows. */
    public static final int BUTTON_STEP_Y = 25;

    /** The row of the first power button. It is the first row of the vanilla primary powers. */
    public static final int FIRST_ROW_Y = 22;

    /** The number of rows of primary power buttons. */
    public static final int PRIMARY_ROWS = 3;

    /** The maximum number of columns of primary powers of the mods. */
    public static final int MAX_PRIMARY_COLUMNS = 3;

    /** The maximum number of primary powers of the mods that the screen shows. */
    public static final int MAX_PRIMARY_POWERS = PRIMARY_ROWS * MAX_PRIMARY_COLUMNS;

    /** The column of the first primary power of a mod: after the vanilla buttons. */
    public static final int MOD_PRIMARY_X = 104;

    /** The space between the last column of buttons and the right edge of the dark area. */
    public static final int DARK_MARGIN = 4;

    /** The maximum number of secondary powers of the mods that the screen shows. */
    public static final int MAX_SECONDARY_POWERS = 4;

    /** The row of the secondary powers of the mods: under the vanilla secondary powers. */
    public static final int MOD_SECONDARY_Y = 72;

    /** The vanilla center of the section "Secondary Power". The vanilla buttons and the label use it. */
    public static final int VANILLA_SECONDARY_CENTER = 167;

    /** The vanilla center of the label "Secondary Power". */
    public static final int VANILLA_SECONDARY_LABEL_X = 169;

    /** The vertical position of the labels of the dark sections. */
    public static final int LABEL_Y = 10;

    /** The vanilla position of the payment slot: the stock slot uses it, moved by the extra width. */
    public static final int VANILLA_SLOT_X = 136;

    public static final int SLOT_Y = 110;

    /** The vanilla position of the buttons "Done" and "Cancel". */
    public static final int VANILLA_CONFIRM_X = 164;

    public static final int VANILLA_CANCEL_X = 190;

    public static final int CONFIRM_Y = 107;

    /** The area of the consumable row that the screen paints grey, so that the vanilla marks between the icons go. */
    public static final int ROW_LEFT = 12;

    public static final int ROW_TOP = 103;

    public static final int ROW_BOTTOM = 132;

    /** The icons of the consumables: the number, the position of the first icon and the distance between two icons. */
    public static final int ROW_ICONS = 3;

    public static final int ROW_ICON_X = 16;

    public static final int ROW_ICON_Y = 109;

    public static final int ROW_ICON_STEP = 20;

    /** The size of an item icon. */
    public static final int ICON_SIZE = 16;

    /** The left edge of the three lines of text of the consumable row. */
    public static final int ROW_TEXT_X = ROW_ICON_X + ROW_ICONS * ROW_ICON_STEP;

    /** The vertical position of the first line of text, and the distance between two lines. */
    public static final int ROW_TEXT_Y = 104;

    public static final int ROW_LINE_HEIGHT = 10;

    /** The number of lines of text in the consumable row. */
    public static final int ROW_LINES = 3;

    /** The height of the characters of the font. */
    public static final int FONT_HEIGHT = 9;

    /** The size of a slot with its frame. */
    public static final int SLOT_FRAME = 18;

    /** The space between the texts and the stock slot. */
    public static final int TEXT_GAP = 3;

    /** The position of the inventory of the player with its frame. */
    public static final int INVENTORY_LEFT = 35;

    public static final int INVENTORY_TOP = 136;

    public static final int INVENTORY_RIGHT = 198;

    public static final int INVENTORY_BOTTOM = 213;

    private BeaconPanelLayout() {
    }

    /**
     * Gives the number of columns of the primary powers of the mods.
     *
     * @param primaryPowers the number of primary powers of the mods
     * @return 0 with no power, else from 1 to {@link #MAX_PRIMARY_COLUMNS}
     */
    public static int primaryColumns(int primaryPowers) {
        if (primaryPowers <= 0) {
            return 0;
        }
        return Math.min(MAX_PRIMARY_COLUMNS, (primaryPowers + PRIMARY_ROWS - 1) / PRIMARY_ROWS);
    }

    /**
     * Gives the number of columns that the panel has more than the vanilla panel.
     *
     * @param primaryPowers the number of primary powers of the mods
     * @return the extra width, {@link #MIN_EXTRA_WIDTH} at least
     */
    public static int extraWidth(int primaryPowers) {
        int columns = primaryColumns(primaryPowers);
        int buttonsRight = MOD_PRIMARY_X + columns * BUTTON_STEP_X - (BUTTON_STEP_X - BUTTON_SIZE) + DARK_MARGIN;
        int needed = columns == 0 ? 0 : buttonsRight - VANILLA_PRIMARY_RIGHT;
        return Math.max(MIN_EXTRA_WIDTH, needed);
    }

    /**
     * Gives the width of the panel.
     *
     * @param primaryPowers the number of primary powers of the mods
     * @return the width
     */
    public static int width(int primaryPowers) {
        return VANILLA_WIDTH + extraWidth(primaryPowers) + SECONDARY_EXTRA;
    }

    /**
     * Gives the position of a primary power of a mod. The buttons fill the columns from the top.
     *
     * @param index the index of the power, from 0 to {@link #MAX_PRIMARY_POWERS} - 1
     * @return the horizontal position
     */
    public static int primaryX(int index) {
        return MOD_PRIMARY_X + (index / PRIMARY_ROWS) * BUTTON_STEP_X;
    }

    /**
     * Gives the vertical position of a primary power of a mod.
     *
     * @param index the index of the power, from 0 to {@link #MAX_PRIMARY_POWERS} - 1
     * @return the vertical position, on a row of the vanilla primary powers
     */
    public static int primaryY(int index) {
        return FIRST_ROW_Y + (index % PRIMARY_ROWS) * BUTTON_STEP_Y;
    }

    /**
     * Gives the position of a secondary power of a mod. The buttons are at the center of the section.
     *
     * @param index the index of the power
     * @param count the number of secondary powers that the screen shows
     * @param extraWidth the extra width of the panel
     * @return the horizontal position
     */
    public static int secondaryX(int index, int count, int extraWidth) {
        int shown = Math.min(count, MAX_SECONDARY_POWERS);
        int total = shown * BUTTON_STEP_X - (BUTTON_STEP_X - BUTTON_SIZE);
        return shiftedX(VANILLA_SECONDARY_CENTER, extraWidth) - total / 2 + index * BUTTON_STEP_X;
    }

    /**
     * Gives the horizontal center of the label "Primary Power".
     *
     * @param extraWidth the extra width of the panel
     * @return the center of the dark area of the section
     */
    public static int primaryLabelX(int extraWidth) {
        return (PRIMARY_LEFT + VANILLA_PRIMARY_RIGHT + extraWidth) / 2;
    }

    /**
     * Gives the horizontal center of the label "Secondary Power".
     *
     * @param extraWidth the extra width of the panel
     * @return the vanilla center, moved as the vanilla buttons of the section
     */
    public static int secondaryLabelX(int extraWidth) {
        return shiftedX(VANILLA_SECONDARY_LABEL_X, extraWidth);
    }

    /**
     * Gives the first column after the dark area of "Primary Power".
     *
     * @param extraWidth the extra width of the panel
     * @return the right edge
     */
    public static int primaryRight(int extraWidth) {
        return VANILLA_PRIMARY_RIGHT + extraWidth;
    }

    /**
     * Gives the left edge of the dark area of "Secondary Power".
     *
     * @param extraWidth the extra width of the panel
     * @return the left edge
     */
    public static int secondaryLeft(int extraWidth) {
        return shiftedX(VANILLA_SECONDARY_LEFT, extraWidth);
    }

    /**
     * Gives the first column after the dark area of "Secondary Power".
     *
     * @param extraWidth the extra width of the panel
     * @return the right edge
     */
    public static int secondaryRight(int extraWidth) {
        return shiftedX(VANILLA_SECONDARY_RIGHT, extraWidth);
    }

    /**
     * Gives the width that a title can use in a dark section, with {@link #TITLE_MARGIN} at each side.
     *
     * @param left the left edge of the section
     * @param right the first column after the section
     * @return the width for the title
     */
    public static int titleRoom(int left, int right) {
        return right - left - 2 * TITLE_MARGIN;
    }

    /**
     * Gives the position of the stock slot. The slot is at the vanilla position of the payment slot, moved by the
     * extra width.
     *
     * @param extraWidth the extra width of the panel
     * @return the horizontal position of the slot, without its frame
     */
    public static int slotX(int extraWidth) {
        return shiftedX(VANILLA_SLOT_X, extraWidth);
    }

    /**
     * Gives the right limit of the texts of the consumable row.
     *
     * @param extraWidth the extra width of the panel
     * @return the right limit, at the left of the frame of the stock slot
     */
    public static int rowTextRight(int extraWidth) {
        return slotX(extraWidth) - 1 - TEXT_GAP;
    }

    /**
     * Gives the vertical position of a line of text of the consumable row.
     *
     * @param line the index of the line, from 0
     * @return the vertical position
     */
    public static int rowTextY(int line) {
        return ROW_TEXT_Y + line * ROW_LINE_HEIGHT;
    }

    /**
     * Gives the new position of a vanilla element. The elements at the right of {@link #UPPER_SPLIT} move by the
     * extra width. The elements at the right of {@link #SECONDARY_LEFT_SPLIT} also move by half of
     * {@link #SECONDARY_EXTRA}, and the elements at the right of {@link #SECONDARY_RIGHT_SPLIT} by all of it.
     *
     * @param vanillaX the vanilla horizontal position
     * @param extraWidth the extra width of the panel
     * @return the position in the panel of the mod
     */
    public static int shiftedX(int vanillaX, int extraWidth) {
        if (vanillaX >= SECONDARY_RIGHT_SPLIT) {
            return vanillaX + extraWidth + SECONDARY_EXTRA;
        } else if (vanillaX >= SECONDARY_LEFT_SPLIT) {
            return vanillaX + extraWidth + SECONDARY_EXTRA / 2;
        } else if (vanillaX >= UPPER_SPLIT) {
            return vanillaX + extraWidth;
        }
        return vanillaX;
    }

    /**
     * Gives the GUI scale that the game uses. This is the rule of the game for a window and a scale option.
     *
     * @param windowWidth the width of the window, in pixels
     * @param windowHeight the height of the window, in pixels
     * @param option the GUI scale option: 0 for auto, else the scale
     * @return the scale
     */
    public static int guiScale(int windowWidth, int windowHeight, int option) {
        int scale = 1;
        while (scale != option
                && scale < windowWidth
                && scale < windowHeight
                && windowWidth / (scale + 1) >= MIN_GUI_WIDTH
                && windowHeight / (scale + 1) >= MIN_GUI_HEIGHT) {
            scale++;
        }
        return scale;
    }

    /**
     * Gives a size of the GUI area in scaled pixels. This is the rule of the game: the division rounds up.
     *
     * @param windowSize the width or the height of the window, in pixels
     * @param scale the GUI scale
     * @return the size in scaled pixels
     */
    public static int scaledSize(int windowSize, int scale) {
        return (windowSize + scale - 1) / scale;
    }

    /**
     * Tells if the panel fits in a window at a GUI scale option.
     *
     * @param windowWidth the width of the window, in pixels
     * @param windowHeight the height of the window, in pixels
     * @param option the GUI scale option: 0 for auto, else the scale
     * @param primaryPowers the number of primary powers of the mods
     * @return true if the full panel is in the GUI area
     */
    public static boolean fits(int windowWidth, int windowHeight, int option, int primaryPowers) {
        int scale = guiScale(windowWidth, windowHeight, option);
        return width(primaryPowers) <= scaledSize(windowWidth, scale) && HEIGHT <= scaledSize(windowHeight, scale);
    }
}
