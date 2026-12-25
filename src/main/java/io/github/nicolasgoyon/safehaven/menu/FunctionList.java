package io.github.nicolasgoyon.safehaven.menu;

import io.github.nicolasgoyon.safehaven.api.BeaconFunction;
import io.github.nicolasgoyon.safehaven.api.PowerSlot;
import io.github.nicolasgoyon.safehaven.registry.ModRegistries;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import net.minecraft.resources.ResourceKey;

/**
 * The sorted list of the functions of the registry. The server and the client have the same registry, so they have the
 * same list.
 */
public final class FunctionList {
    private FunctionList() {
    }

    /**
     * Gives the functions of the registry, sorted by id.
     *
     * @return a new list
     */
    public static List<ResourceKey<BeaconFunction>> sorted() {
        return ModRegistries.FUNCTIONS.registryKeySet().stream()
                .sorted(Comparator.comparing(ResourceKey::identifier))
                .toList();
    }

    /**
     * Gives the index of a function in the sorted list.
     *
     * @param function the function, or an empty value
     * @return the index, or -1 for no function or for a function that is not in the list
     */
    public static int indexOf(Optional<ResourceKey<BeaconFunction>> function) {
        return function.map(key -> sorted().indexOf(key)).orElse(-1);
    }

    /**
     * Gives the functions of a slot, sorted by id.
     *
     * @param slot the slot
     * @return the keys of the functions of the slot
     */
    public static List<ResourceKey<BeaconFunction>> sorted(PowerSlot slot) {
        return sorted().stream()
                .filter(key -> {
                    BeaconFunction function = ModRegistries.FUNCTIONS.getValue(key);
                    return function != null && function.slot() == slot;
                })
                .toList();
    }

    /**
     * Gives the number of primary functions. The layout of the beacon screen uses it.
     *
     * @return the number of functions with the slot {@link PowerSlot#PRIMARY}
     */
    public static int primaryCount() {
        return sorted(PowerSlot.PRIMARY).size();
    }
}
