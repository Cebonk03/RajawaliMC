// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.level.progress;

import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.resources.ResourceKey;

public class LevelLoadProgressTracker implements LevelLoadListener
{
    private static final int PREPARE_SERVER_WEIGHT = 10;
    private static final int EXPECTED_PLAYER_CHUNKS;
    private final boolean includePlayerChunks;
    private int totalWeight;
    private int finalizedWeight;
    private int segmentWeight;
    private float segmentFraction;
    private volatile float progress;
    
    public LevelLoadProgressTracker(final boolean includePlayerChunks) {
        this.includePlayerChunks = includePlayerChunks;
    }
    
    @Override
    public void start(final Stage stage, final int totalChunks) {
        if (this.tracksStage(stage)) {
            switch (stage) {
                case LOAD_INITIAL_CHUNKS: {
                    final int i = this.includePlayerChunks ? LevelLoadProgressTracker.EXPECTED_PLAYER_CHUNKS : 0;
                    this.totalWeight = 10 + totalChunks + i;
                    this.beginSegment(10);
                    this.finishSegment();
                    this.beginSegment(totalChunks);
                    break;
                }
                case LOAD_PLAYER_CHUNKS: {
                    this.beginSegment(LevelLoadProgressTracker.EXPECTED_PLAYER_CHUNKS);
                    break;
                }
            }
        }
    }
    
    private void beginSegment(final int segmentWeight) {
        this.segmentWeight = segmentWeight;
        this.segmentFraction = 0.0f;
        this.updateProgress();
    }
    
    @Override
    public void update(final Stage stage, final int readyChunks, final int totalChunks) {
        if (this.tracksStage(stage)) {
            this.segmentFraction = ((totalChunks == 0) ? 0.0f : (readyChunks / (float)totalChunks));
            this.updateProgress();
        }
    }
    
    @Override
    public void finish(final Stage stage) {
        if (this.tracksStage(stage)) {
            this.finishSegment();
        }
    }
    
    private void finishSegment() {
        this.finalizedWeight += this.segmentWeight;
        this.segmentWeight = 0;
        this.updateProgress();
    }
    
    private boolean tracksStage(final Stage stage) {
        return switch (stage) {
            case LOAD_INITIAL_CHUNKS -> true;
            case LOAD_PLAYER_CHUNKS -> this.includePlayerChunks;
            default -> false;
        };
    }
    
    private void updateProgress() {
        if (this.totalWeight == 0) {
            this.progress = 0.0f;
        }
        else {
            final float f = this.finalizedWeight + this.segmentFraction * this.segmentWeight;
            this.progress = f / this.totalWeight;
        }
    }
    
    public float get() {
        return this.progress;
    }
    
    @Override
    public void updateFocus(final ResourceKey<Level> dimension, final ChunkPos chunkPos) {
    }
    
    static {
        EXPECTED_PLAYER_CHUNKS = Mth.square(7);
    }
}
