package io.github.nicolasgoyon.safehaven.registry;

import com.mojang.serialization.MapCodec;
import io.github.nicolasgoyon.safehaven.SafeHaven;
import io.github.nicolasgoyon.safehaven.api.SafeHavenApi;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.SavedDataStorage;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.ValueInput;
import net.neoforged.neoforge.attachment.AttachmentHolder;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The ids of the saved worlds of the mod id {@value #NAMESPACE}. The aliases and the methods of this class read these
 * ids as the ids of the mod. Thus such a world opens with the mod and keeps its beacons, its loaded chunks and its
 * options.
 *
 * <ul>
 *   <li>The registries read {@code beaconhold:<path>} as {@code safehaven:<path>}.
 *   <li>The files {@code data/safehaven_<name>.dat} and {@code data/beaconhold_<name>.dat} give the data of the saved
 *       lists {@code safehaven:<name>}.
 *   <li>The attachments with a value that is not a compound tag give the attachments of the mod.
 *   <li>The config files {@code beaconhold-<type>.toml} give the values of the files {@code safehaven-<type>.toml}.
 *   <li>The command {@code /beaconhold} and the item tag {@code #beaconhold:beacon_consumables} stay available.
 * </ul>
 */
public final class LegacyIds {
    /** The namespace of the ids of the saved worlds. */
    public static final String NAMESPACE = "beaconhold";

    private LegacyIds() {
    }

    /**
     * Gives the id of the mod for an id of a saved world.
     *
     * @param id an id
     * @return the id with the namespace of the mod if the id has the namespace {@value #NAMESPACE}, else the same id
     */
    public static Identifier migrate(Identifier id) {
        if (!NAMESPACE.equals(id.getNamespace())) {
            return id;
        }
        return Identifier.fromNamespaceAndPath(SafeHavenApi.MOD_ID, id.getPath());
    }

    /**
     * Adds an alias {@code beaconhold:<path>} for each entry of a register. Call this method before the registration
     * of the register on the mod event bus.
     *
     * @param register the register
     */
    public static void addAliases(DeferredRegister<?> register) {
        for (DeferredHolder<?, ?> entry : register.getEntries()) {
            register.addAlias(Identifier.fromNamespaceAndPath(NAMESPACE, entry.getId().getPath()), entry.getId());
        }
    }

    /**
     * Gives the names of the files of a saved list in the saved worlds, in the order of their priority.
     *
     * @param id the id of a saved list of the mod, {@code safehaven:<name>}
     * @return the names {@code safehaven_<name>.dat} and {@code beaconhold_<name>.dat}
     */
    public static List<String> savedDataFiles(Identifier id) {
        if (!SafeHavenApi.MOD_ID.equals(id.getNamespace())) {
            throw new IllegalArgumentException("The id must have the namespace " + SafeHavenApi.MOD_ID + ": " + id);
        }
        return List.of(SafeHavenApi.MOD_ID + "_" + id.getPath() + ".dat", NAMESPACE + "_" + id.getPath() + ".dat");
    }

    /**
     * Gives the folder of the saved lists of a dimension in the saved worlds (see {@link #savedDataFiles(Identifier)}).
     *
     * @param world the folder of the world
     * @param dimension the dimension
     * @return the folder {@code data}, {@code DIM-1/data} or {@code DIM1/data} for the vanilla dimensions, else the
     *     folder {@code data} of the dimension
     */
    public static Path savedDataFolder(Path world, ResourceKey<Level> dimension) {
        Path folder;
        if (dimension.equals(Level.OVERWORLD)) {
            folder = world;
        } else if (dimension.equals(Level.NETHER)) {
            folder = world.resolve("DIM-1");
        } else if (dimension.equals(Level.END)) {
            folder = world.resolve("DIM1");
        } else {
            folder = DimensionType.getStorageFolder(dimension, world);
        }
        return folder.resolve("data");
    }

    /**
     * Gives a saved list of a dimension. When the dimension has no list with this id, a file of the saved world (see
     * {@link #savedDataFiles(Identifier)}) gives the data. The dimension then saves the data with the id. When there is
     * no such file, the dimension makes a new list.
     *
     * @param level the dimension
     * @param type the type of the list
     * @param <T> the type of the list
     * @return the saved list
     */
    public static <T extends SavedData> T computeIfAbsent(ServerLevel level, SavedDataType<T> type) {
        SavedDataStorage storage = level.getDataStorage();
        T data = storage.get(type);
        if (data != null) {
            return data;
        }
        Path folder = savedDataFolder(level.getServer().getWorldPath(LevelResource.ROOT), level.dimension());
        for (String name : savedDataFiles(type.id())) {
            Path file = folder.resolve(name);
            if (Files.isRegularFile(file)) {
                T saved = read(level, type, file);
                if (saved != null) {
                    storage.set(type, saved);
                    return saved;
                }
            }
        }
        return storage.computeIfAbsent(type);
    }

    @Nullable
    private static <T extends SavedData> T read(ServerLevel level, SavedDataType<T> type, Path file) {
        try {
            CompoundTag tag = NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap());
            return type.codecFactory()
                    .create(level)
                    .parse(level.registryAccess().createSerializationContext(NbtOps.INSTANCE), tag.getCompoundOrEmpty("data"))
                    .resultOrPartial(error -> SafeHaven.LOGGER.error("Cannot read the saved list {}: {}", file, error))
                    .orElse(null);
        } catch (IOException e) {
            SafeHaven.LOGGER.error("Cannot read the saved list {}", file, e);
            return null;
        }
    }

    /**
     * Gives the data of a beacon with the attachments in the format of the mod. A saved world can have an attachment
     * of the mod with a value that is not a compound tag. NeoForge reads only compound tags, so the method puts such a
     * value in a compound tag.
     *
     * @param input the data of the beacon
     * @return the same data when all the attachments of the mod are compound tags, else a copy with these attachments
     */
    // The game marks the methods to read a whole compound tag and the registries as deprecated, with no other method.
    @SuppressWarnings("deprecation")
    public static ValueInput wrapAttachments(ValueInput input) {
        CompoundTag attachments = input.read(AttachmentHolder.ATTACHMENTS_NBT_KEY, CompoundTag.CODEC).orElse(null);
        if (attachments == null) {
            return input;
        }
        CompoundTag wrapped = new CompoundTag();
        boolean changed = false;
        for (Map.Entry<String, Tag> entry : attachments.entrySet()) {
            Tag value = entry.getValue();
            if (isOfTheMod(entry.getKey()) && !(value instanceof CompoundTag)) {
                CompoundTag compound = new CompoundTag();
                compound.put(ModRegistries.VALUE, value);
                value = compound;
                changed = true;
            }
            wrapped.put(entry.getKey(), value);
        }
        if (!changed) {
            return input;
        }
        CompoundTag tag = input.read(MapCodec.assumeMapUnsafe(CompoundTag.CODEC)).orElseGet(CompoundTag::new).copy();
        tag.put(AttachmentHolder.ATTACHMENTS_NBT_KEY, wrapped);
        return TagValueInput.create(ProblemReporter.DISCARDING, input.lookup(), tag);
    }

    private static boolean isOfTheMod(String key) {
        Identifier id = Identifier.tryParse(key);
        return id != null && SafeHavenApi.MOD_ID.equals(migrate(id).getNamespace());
    }

    /**
     * Copies the config file {@code beaconhold-<type>.toml} of a folder to {@code safehaven-<type>.toml}. The method
     * does nothing when the file of the mod exists or when the folder has no file {@code beaconhold-<type>.toml}.
     *
     * @param folder the folder of the config files
     * @param type the type of the config: {@code server}, {@code client} or {@code common}
     * @return true if the method copied the file
     * @throws UncheckedIOException if the copy fails
     */
    public static boolean copyConfigFile(Path folder, String type) {
        Path source = folder.resolve(NAMESPACE + "-" + type + ".toml");
        Path target = folder.resolve(SafeHavenApi.MOD_ID + "-" + type + ".toml");
        if (!Files.isRegularFile(source) || Files.exists(target)) {
            return false;
        }
        try {
            Files.copy(source, target);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot copy the config file " + source, e);
        }
        return true;
    }
}
