package io.github.nicolasgoyon.safehaven.cost;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * The rules of the cost of a function. This class uses no class of the game.
 *
 * <p>An active function uses one consumable item for each period of {@code ticksPerItem} ticks. With the default
 * period, one stack of 64 items lasts 10 game days (240,000 ticks).
 */
public final class CostRules {
    /** The number of ticks in one game day. */
    public static final int TICKS_PER_DAY = 24_000;

    /** The number of ticks in one second. */
    public static final int TICKS_PER_SECOND = 20;

    /** The number of items in one stack of the consumable. */
    public static final int STACK_SIZE = 64;

    /** The default number of ticks for each item: one stack lasts 10 game days. */
    public static final int DEFAULT_TICKS_PER_ITEM = 3_750;

    /** The minimum number of ticks for each item that the options accept: the interval of the beacon updates. */
    public static final int MIN_TICKS_PER_ITEM = 80;

    /** The maximum number of ticks for each item that the options accept: one game day. */
    public static final int MAX_TICKS_PER_ITEM = TICKS_PER_DAY;

    private CostRules() {
    }

    /**
     * Gives the full minutes of a time.
     *
     * @param ticks the time in ticks
     * @return the number of full minutes
     */
    public static int minutes(int ticks) {
        return Math.max(0, ticks) / TICKS_PER_SECOND / 60;
    }

    /**
     * Gives the seconds of a time, after the full minutes.
     *
     * @param ticks the time in ticks
     * @return the seconds, from 0 to 59
     */
    public static int seconds(int ticks) {
        return Math.max(0, ticks) / TICKS_PER_SECOND % 60;
    }

    /**
     * Gives the time that a number of items lasts.
     *
     * @param items the number of items
     * @param ticksPerItem the number of ticks for each item
     * @return the time in ticks
     */
    public static long duration(int items, int ticksPerItem) {
        return (long) Math.max(0, items) * Math.max(0, ticksPerItem);
    }

    /**
     * Gives the number of game days that a stack lasts, as a text with a decimal point.
     *
     * @param ticksPerItem the number of ticks for each item
     * @return the days with one decimal, or with no decimal for a full number. Example: "10" or "2.5".
     */
    public static String stackDays(int ticksPerItem) {
        return stackDays(ticksPerItem, Locale.ROOT);
    }

    /**
     * Gives the number of game days that a stack lasts, as a text in the number format of a language.
     *
     * @param ticksPerItem the number of ticks for each item
     * @param locale the language of the text
     * @return the days with one decimal, or with no decimal for a full number. Example: "10" or "2,5" in French.
     */
    public static String stackDays(int ticksPerItem, Locale locale) {
        return days(duration(STACK_SIZE, ticksPerItem), locale);
    }

    /**
     * Gives a time in game days, as a text with a decimal point.
     *
     * @param ticks the time in ticks
     * @return the days with one decimal, or with no decimal for a full number
     */
    public static String days(long ticks) {
        return days(ticks, Locale.ROOT);
    }

    /**
     * Gives a time in game days, as a text in the number format of a language. The text has no group separator, so
     * that the font of the game can show it.
     *
     * @param ticks the time in ticks
     * @param locale the language of the text
     * @return the days with one decimal, or with no decimal for a full number. Example: "10,1" in French.
     */
    public static String days(long ticks, Locale locale) {
        long tenths = Math.round(Math.max(0L, ticks) * 10.0 / TICKS_PER_DAY);
        DecimalFormat format = new DecimalFormat("0.#", DecimalFormatSymbols.getInstance(locale));
        format.setGroupingUsed(false);
        return format.format(BigDecimal.valueOf(tenths, 1));
    }

    /**
     * Gives the locale of a language code of the game.
     *
     * @param languageCode the code of the game, for example "fr_fr" or "en_us"
     * @return the locale, for example the French locale of France
     */
    public static Locale localeOf(String languageCode) {
        return Locale.forLanguageTag(languageCode.replace('_', '-'));
    }

    /**
     * Gives the signal of a comparator next to a beacon, from the level of the stock. The formula is the formula of a
     * container with one slot.
     *
     * @param count the number of items in the stock
     * @param maxStackSize the maximum stack size of the item
     * @return 0 for an empty stock, 1 to 14 for a partial stock, 15 for a full stack
     */
    public static int comparatorSignal(int count, int maxStackSize) {
        if (count <= 0 || maxStackSize <= 0) {
            return 0;
        }
        int clamped = Math.min(count, maxStackSize);
        return Math.min(15, clamped * 14 / maxStackSize + 1);
    }
}
