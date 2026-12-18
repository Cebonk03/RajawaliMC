// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.chunk.status;

import net.minecraft.resources.Identifier;
import com.google.common.annotations.VisibleForTesting;
import java.util.Collections;
import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.concurrent.atomic.AtomicBoolean;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.Heightmap;
import java.util.EnumSet;
import ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkSystemChunkStatus;

public class ChunkStatus implements ChunkSystemChunkStatus
{
    public static final int MAX_STRUCTURE_DISTANCE = 8;
    private static final EnumSet<Heightmap.Types> WORLDGEN_HEIGHTMAPS;
    public static final EnumSet<Heightmap.Types> FINAL_HEIGHTMAPS;
    public static final ChunkStatus EMPTY;
    public static final ChunkStatus STRUCTURE_STARTS;
    public static final ChunkStatus STRUCTURE_REFERENCES;
    public static final ChunkStatus BIOMES;
    public static final ChunkStatus NOISE;
    public static final ChunkStatus SURFACE;
    public static final ChunkStatus CARVERS;
    public static final ChunkStatus FEATURES;
    public static final ChunkStatus INITIALIZE_LIGHT;
    public static final ChunkStatus LIGHT;
    public static final ChunkStatus SPAWN;
    public static final ChunkStatus FULL;
    public static final Codec<ChunkStatus> CODEC;
    private final int index;
    private final ChunkStatus parent;
    private final ChunkType chunkType;
    private final EnumSet<Heightmap.Types> heightmapsAfter;
    private boolean isParallelCapable;
    private boolean emptyLoadTask;
    private int writeRadius;
    private ChunkStatus nextStatus;
    private AtomicBoolean warnedAboutNoImmediateComplete;
    
    private static ChunkStatus register(final String name, final ChunkStatus parent, final EnumSet<Heightmap.Types> heightmapsAfter, final ChunkType chunkType) {
        return Registry.register(BuiltInRegistries.CHUNK_STATUS, name, new ChunkStatus(parent, heightmapsAfter, chunkType));
    }
    
    public static List<ChunkStatus> getStatusList() {
        final List<ChunkStatus> list = (List<ChunkStatus>)Lists.newArrayList();
        ChunkStatus chunkStatus;
        for (chunkStatus = ChunkStatus.FULL; chunkStatus.getParent() != chunkStatus; chunkStatus = chunkStatus.getParent()) {
            list.add(chunkStatus);
        }
        list.add(chunkStatus);
        Collections.reverse(list);
        return list;
    }
    
    @Override
    public final boolean moonrise$isParallelCapable() {
        return this.isParallelCapable;
    }
    
    @Override
    public final void moonrise$setParallelCapable(final boolean value) {
        this.isParallelCapable = value;
    }
    
    @Override
    public final int moonrise$getWriteRadius() {
        return this.writeRadius;
    }
    
    @Override
    public final void moonrise$setWriteRadius(final int value) {
        this.writeRadius = value;
    }
    
    @Override
    public final ChunkStatus moonrise$getNextStatus() {
        return this.nextStatus;
    }
    
    @Override
    public final boolean moonrise$isEmptyLoadStatus() {
        return this.emptyLoadTask;
    }
    
    @Override
    public void moonrise$setEmptyLoadStatus(final boolean value) {
        this.emptyLoadTask = value;
    }
    
    @Override
    public final boolean moonrise$isEmptyGenStatus() {
        return this == ChunkStatus.EMPTY;
    }
    
    @Override
    public final AtomicBoolean moonrise$getWarnedAboutNoImmediateComplete() {
        return this.warnedAboutNoImmediateComplete;
    }
    
    @VisibleForTesting
    protected ChunkStatus(final ChunkStatus parent, final EnumSet<Heightmap.Types> heightmapsAfter, final ChunkType chunkType) {
        this.isParallelCapable = false;
        this.writeRadius = -1;
        this.nextStatus = this;
        if (parent != null) {
            parent.nextStatus = this;
        }
        this.warnedAboutNoImmediateComplete = new AtomicBoolean();
        this.parent = ((parent == null) ? this : parent);
        this.chunkType = chunkType;
        this.heightmapsAfter = heightmapsAfter;
        this.index = ((parent == null) ? 0 : (parent.getIndex() + 1));
    }
    
    public int getIndex() {
        return this.index;
    }
    
    public ChunkStatus getParent() {
        return this.parent;
    }
    
    public ChunkType getChunkType() {
        return this.chunkType;
    }
    
    public static ChunkStatus byName(final String name) {
        return BuiltInRegistries.CHUNK_STATUS.getValue(Identifier.tryParse(name));
    }
    
    public EnumSet<Heightmap.Types> heightmapsAfter() {
        return this.heightmapsAfter;
    }
    
    public boolean isOrAfter(final ChunkStatus chunkStatus) {
        return this.getIndex() >= chunkStatus.getIndex();
    }
    
    public boolean isAfter(final ChunkStatus chunkStatus) {
        return this.getIndex() > chunkStatus.getIndex();
    }
    
    public boolean isOrBefore(final ChunkStatus chunkStatus) {
        return this.getIndex() <= chunkStatus.getIndex();
    }
    
    public boolean isBefore(final ChunkStatus chunkStatus) {
        return this.getIndex() < chunkStatus.getIndex();
    }
    
    public static ChunkStatus max(final ChunkStatus first, final ChunkStatus second) {
        return first.isAfter(second) ? first : second;
    }
    
    @Override
    public String toString() {
        return this.getName();
    }
    
    public String getName() {
        return BuiltInRegistries.CHUNK_STATUS.getKey(this).toString();
    }
    
    static {
        WORLDGEN_HEIGHTMAPS = EnumSet.of(Heightmap.Types.OCEAN_FLOOR_WG, Heightmap.Types.WORLD_SURFACE_WG);
        FINAL_HEIGHTMAPS = EnumSet.of(Heightmap.Types.OCEAN_FLOOR, Heightmap.Types.WORLD_SURFACE, Heightmap.Types.MOTION_BLOCKING, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES);
        EMPTY = register("empty", null, ChunkStatus.WORLDGEN_HEIGHTMAPS, ChunkType.PROTOCHUNK);
        STRUCTURE_STARTS = register("structure_starts", ChunkStatus.EMPTY, ChunkStatus.WORLDGEN_HEIGHTMAPS, ChunkType.PROTOCHUNK);
        STRUCTURE_REFERENCES = register("structure_references", ChunkStatus.STRUCTURE_STARTS, ChunkStatus.WORLDGEN_HEIGHTMAPS, ChunkType.PROTOCHUNK);
        BIOMES = register("biomes", ChunkStatus.STRUCTURE_REFERENCES, ChunkStatus.WORLDGEN_HEIGHTMAPS, ChunkType.PROTOCHUNK);
        NOISE = register("noise", ChunkStatus.BIOMES, ChunkStatus.WORLDGEN_HEIGHTMAPS, ChunkType.PROTOCHUNK);
        SURFACE = register("surface", ChunkStatus.NOISE, ChunkStatus.WORLDGEN_HEIGHTMAPS, ChunkType.PROTOCHUNK);
        CARVERS = register("carvers", ChunkStatus.SURFACE, ChunkStatus.FINAL_HEIGHTMAPS, ChunkType.PROTOCHUNK);
        FEATURES = register("features", ChunkStatus.CARVERS, ChunkStatus.FINAL_HEIGHTMAPS, ChunkType.PROTOCHUNK);
        INITIALIZE_LIGHT = register("initialize_light", ChunkStatus.FEATURES, ChunkStatus.FINAL_HEIGHTMAPS, ChunkType.PROTOCHUNK);
        LIGHT = register("light", ChunkStatus.INITIALIZE_LIGHT, ChunkStatus.FINAL_HEIGHTMAPS, ChunkType.PROTOCHUNK);
        SPAWN = register("spawn", ChunkStatus.LIGHT, ChunkStatus.FINAL_HEIGHTMAPS, ChunkType.PROTOCHUNK);
        FULL = register("full", ChunkStatus.SPAWN, ChunkStatus.FINAL_HEIGHTMAPS, ChunkType.LEVELCHUNK);
        CODEC = BuiltInRegistries.CHUNK_STATUS.byNameCodec();
    }
}
