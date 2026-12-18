// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.level.progress;

import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.resources.ResourceKey;

public interface LevelLoadListener
{
    default LevelLoadListener compose(final LevelLoadListener levelLoadListener1, final LevelLoadListener levelLoadListener2) {
        return new LevelLoadListener() {
            @Override
            public void start(final Stage stage, final int totalChunks) {
                levelLoadListener1.start(stage, totalChunks);
                levelLoadListener2.start(stage, totalChunks);
            }
            
            @Override
            public void update(final Stage stage, final int readyChunks, final int totalChunks) {
                levelLoadListener1.update(stage, readyChunks, totalChunks);
                levelLoadListener2.update(stage, readyChunks, totalChunks);
            }
            
            @Override
            public void finish(final Stage stage) {
                levelLoadListener1.finish(stage);
                levelLoadListener2.finish(stage);
            }
            
            @Override
            public void updateFocus(final ResourceKey<Level> dimension, final ChunkPos chunkPos) {
                levelLoadListener1.updateFocus(dimension, chunkPos);
                levelLoadListener2.updateFocus(dimension, chunkPos);
            }
        };
    }
    
    void start(final Stage p0, final int p1);
    
    void update(final Stage p0, final int p1, final int p2);
    
    void finish(final Stage p0);
    
    void updateFocus(final ResourceKey<Level> p0, final ChunkPos p1);
    
    default LevelLoadListener noop() {
        return new LevelLoadListener() {
            @Override
            public void start(final Stage stage, final int totalChunks) {
            }
            
            @Override
            public void update(final Stage stage, final int readyChunks, final int totalChunks) {
            }
            
            @Override
            public void finish(final Stage stage) {
            }
            
            @Override
            public void updateFocus(final ResourceKey<Level> dimension, final ChunkPos chunkPos) {
            }
        };
    }
    
    public enum Stage
    {
        START_SERVER, 
        PREPARE_GLOBAL_SPAWN, 
        LOAD_INITIAL_CHUNKS, 
        LOAD_PLAYER_CHUNKS;
    }
}
