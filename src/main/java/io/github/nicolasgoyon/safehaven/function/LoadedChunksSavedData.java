package io.github.nicolasgoyon.safehaven.function;

import io.github.nicolasgoyon.safehaven.api.SafeHavenApi;
import io.github.nicolasgoyon.safehaven.registry.LegacyIds;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.LongSets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/** The saved list of the chunks that each beacon of a dimension loads. */
public final class LoadedChunksSavedData extends SavedData {
    private static final String TAG_BEACONS = "beacons";
    private static final String TAG_POS = "pos";
    private static final String TAG_CHUNKS = "chunks";

    private static final SavedDataType<LoadedChunksSavedData> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(SafeHavenApi.MOD_ID, "loaded_chunks"),
            LoadedChunksSavedData::new,
            CompoundTag.CODEC.xmap(LoadedChunksSavedData::load, LoadedChunksSavedData::save));

    private final Map<BlockPos, LongSet> beacons = new LinkedHashMap<>();

    /**
     * Gives the saved list of a dimension. The dimension makes a new list when it has no list.
     *
     * @param level the dimension
     * @return the saved list
     */
    public static LoadedChunksSavedData get(ServerLevel level) {
        return LegacyIds.computeIfAbsent(level, TYPE);
    }

    static LoadedChunksSavedData load(CompoundTag tag) {
        LoadedChunksSavedData data = new LoadedChunksSavedData();
        for (CompoundTag entry : tag.getListOrEmpty(TAG_BEACONS).compoundStream().toList()) {
            data.beacons.put(
                    BlockPos.of(entry.getLongOr(TAG_POS, 0L)),
                    new LongOpenHashSet(entry.getLongArray(TAG_CHUNKS).orElse(new long[0])));
        }
        return data;
    }

    CompoundTag save() {
        ListTag list = new ListTag();
        beacons.forEach((pos, chunks) -> {
            CompoundTag entry = new CompoundTag();
            entry.putLong(TAG_POS, pos.asLong());
            entry.put(TAG_CHUNKS, new LongArrayTag(chunks.toLongArray()));
            list.add(entry);
        });
        CompoundTag tag = new CompoundTag();
        tag.put(TAG_BEACONS, list);
        return tag;
    }

    /**
     * Gives the chunks of a beacon.
     *
     * @param pos the position of the beacon
     * @return a view of the chunks, or {@code null} if the beacon loads no chunk
     */
    @Nullable
    public LongSet get(BlockPos pos) {
        LongSet chunks = beacons.get(pos);
        return chunks == null ? null : LongSets.unmodifiable(chunks);
    }

    /**
     * Sets or removes the chunks of a beacon.
     *
     * @param pos the position of the beacon
     * @param chunks the chunks, or {@code null} to remove the beacon
     */
    public void set(BlockPos pos, @Nullable LongSet chunks) {
        if (chunks == null) {
            beacons.remove(pos);
        } else {
            beacons.put(pos.immutable(), new LongOpenHashSet(chunks));
        }
        setDirty();
    }

    /**
     * Gives the positions of the beacons that load chunks.
     *
     * @return a copy of the positions
     */
    public List<BlockPos> positions() {
        return List.copyOf(beacons.keySet());
    }

    /**
     * Gives the number of chunks that the beacons of this dimension load.
     *
     * @return the sum of the chunks of all the beacons
     */
    public int total() {
        int total = 0;
        for (LongSet chunks : beacons.values()) {
            total += chunks.size();
        }
        return total;
    }
}
