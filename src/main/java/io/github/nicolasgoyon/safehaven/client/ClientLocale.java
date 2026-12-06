package io.github.nicolasgoyon.safehaven.client;

import io.github.nicolasgoyon.safehaven.cost.CostRules;
import java.util.Locale;
import net.minecraft.client.Minecraft;

/** Gives the locale of the language of the game, for the number format of the texts of the mod. */
public final class ClientLocale {
    private ClientLocale() {
    }

    /**
     * Gives the locale of the language that the player selected.
     *
     * @return the locale, for example the French locale for "fr_fr"
     */
    public static Locale current() {
        return CostRules.localeOf(Minecraft.getInstance().getLanguageManager().getSelected());
    }
}
