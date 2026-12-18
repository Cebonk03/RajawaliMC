// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.level;

import net.minecraft.world.level.chunk.status.ChunkPyramid;
import org.jetbrains.annotations.Contract;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.status.ChunkStep;

public class ChunkLevel
{
    public static final int FULL_CHUNK_LEVEL = 33;
    public static final int BLOCK_TICKING_LEVEL = 32;
    public static final int ENTITY_TICKING_LEVEL = 31;
    private static final ChunkStep FULL_CHUNK_STEP;
    public static final int RADIUS_AROUND_FULL_CHUNK;
    public static final int MAX_LEVEL;
    
    public static ChunkStatus generationStatus(final int level) {
        return getStatusAroundFullChunk(level - 33, null);
    }
    
    @Contract("_,!null->!null;_,_->_")
    public static ChunkStatus getStatusAroundFullChunk(final int distance, final ChunkStatus chunkStatus) {
        if (distance > ChunkLevel.RADIUS_AROUND_FULL_CHUNK) {
            return chunkStatus;
        }
        return (distance <= 0) ? ChunkStatus.FULL : ChunkLevel.FULL_CHUNK_STEP.accumulatedDependencies().get(distance);
    }
    
    public static ChunkStatus getStatusAroundFullChunk(final int distance) {
        return getStatusAroundFullChunk(distance, ChunkStatus.EMPTY);
    }
    
    public static int byStatus(final ChunkStatus status) {
        return 33 + ChunkLevel.FULL_CHUNK_STEP.getAccumulatedRadiusOf(status);
    }
    
    public static FullChunkStatus fullStatus(final int level) {
        if (level <= 31) {
            return FullChunkStatus.ENTITY_TICKING;
        }
        if (level <= 32) {
            return FullChunkStatus.BLOCK_TICKING;
        }
        return (level <= 33) ? FullChunkStatus.FULL : FullChunkStatus.INACCESSIBLE;
    }
    
    public static int byStatus(final FullChunkStatus status) {
        return switch (status) {
            default -> throw new MatchException(null, null);
            case INACCESSIBLE -> ChunkLevel.MAX_LEVEL;
            case FULL -> 33;
            case BLOCK_TICKING -> 32;
            case ENTITY_TICKING -> 31;
        };
    }
    
    public static boolean isEntityTicking(final int level) {
        return level <= 31;
    }
    
    public static boolean isBlockTicking(final int level) {
        return level <= 32;
    }
    
    public static boolean isLoaded(final int level) {
        return level <= ChunkLevel.MAX_LEVEL;
    }
    
    static {
        FULL_CHUNK_STEP = ChunkPyramid.GENERATION_PYRAMID.getStepTo(ChunkStatus.FULL);
        RADIUS_AROUND_FULL_CHUNK = ChunkLevel.FULL_CHUNK_STEP.accumulatedDependencies().getRadius();
        MAX_LEVEL = 33 + ChunkLevel.RADIUS_AROUND_FULL_CHUNK;
    }
}
