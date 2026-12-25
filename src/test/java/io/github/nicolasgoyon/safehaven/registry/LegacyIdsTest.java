package io.github.nicolasgoyon.safehaven.registry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LegacyIdsTest {
    @Test
    void migrateGivesTheIdOfTheMod() {
        assertEquals(
                Identifier.fromNamespaceAndPath("safehaven", "loaded_chunks"),
                LegacyIds.migrate(Identifier.fromNamespaceAndPath("beaconhold", "loaded_chunks")));
    }

    @Test
    void migrateKeepsTheIdsOfOtherMods() {
        Identifier id = Identifier.fromNamespaceAndPath("othermod", "shield");
        assertEquals(id, LegacyIds.migrate(id));
        Identifier own = Identifier.fromNamespaceAndPath("safehaven", "no_hostile_spawns");
        assertEquals(own, LegacyIds.migrate(own));
    }

    @Test
    void savedDataFilesGivesTheFilesOfTheSavedWorlds() {
        assertEquals(
                List.of("safehaven_loaded_chunks.dat", "beaconhold_loaded_chunks.dat"),
                LegacyIds.savedDataFiles(Identifier.fromNamespaceAndPath("safehaven", "loaded_chunks")));
    }

    @Test
    void savedDataFilesRefusesAnIdOfAnotherMod() {
        Identifier id = Identifier.fromNamespaceAndPath("othermod", "beacons");
        assertThrows(IllegalArgumentException.class, () -> LegacyIds.savedDataFiles(id));
    }

    @Test
    void savedDataFolderGivesTheFolderOfEachDimension(@TempDir Path world) {
        assertEquals(world.resolve("data"), LegacyIds.savedDataFolder(world, Level.OVERWORLD));
        assertEquals(world.resolve("DIM-1/data"), LegacyIds.savedDataFolder(world, Level.NETHER));
        assertEquals(world.resolve("DIM1/data"), LegacyIds.savedDataFolder(world, Level.END));
        ResourceKey<Level> other =
                ResourceKey.create(Registries.DIMENSION, Identifier.fromNamespaceAndPath("othermod", "moon"));
        assertEquals(world.resolve("dimensions/othermod/moon/data"), LegacyIds.savedDataFolder(world, other));
    }

    @Test
    void copyConfigFileCopiesTheFileOfTheSavedWorld(@TempDir Path folder) throws IOException {
        Files.writeString(folder.resolve("beaconhold-server.toml"), "[chunks]\nmaxLoadedChunks = 12\n");
        assertTrue(LegacyIds.copyConfigFile(folder, "server"));
        assertEquals("[chunks]\nmaxLoadedChunks = 12\n", Files.readString(folder.resolve("safehaven-server.toml")));
        assertTrue(Files.exists(folder.resolve("beaconhold-server.toml")));
    }

    @Test
    void copyConfigFileKeepsAnExistingFile(@TempDir Path folder) throws IOException {
        Files.writeString(folder.resolve("beaconhold-client.toml"), "old");
        Files.writeString(folder.resolve("safehaven-client.toml"), "new");
        assertFalse(LegacyIds.copyConfigFile(folder, "client"));
        assertEquals("new", Files.readString(folder.resolve("safehaven-client.toml")));
    }

    @Test
    void copyConfigFileDoesNothingWithNoFile(@TempDir Path folder) {
        assertFalse(LegacyIds.copyConfigFile(folder, "server"));
        assertFalse(Files.exists(folder.resolve("safehaven-server.toml")));
    }
}
