// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.level.progress;

import com.mojang.logging.LogUtils;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.server.level.ServerLevel;
import org.slf4j.Logger;

public class LoggingLevelLoadListener implements LevelLoadListener
{
    private static final Logger LOGGER;
    private final boolean includePlayerChunks;
    private final LevelLoadProgressTracker progressTracker;
    private boolean closed;
    private long startTime;
    private long nextLogTime;
    private final ServerLevel level;
    
    public LoggingLevelLoadListener(final boolean includePlayerChunks, final ServerLevel level) {
        this.startTime = Long.MAX_VALUE;
        this.nextLogTime = Long.MAX_VALUE;
        this.level = level;
        this.includePlayerChunks = includePlayerChunks;
        this.progressTracker = new LevelLoadProgressTracker(includePlayerChunks);
    }
    
    public static LoggingLevelLoadListener forDedicatedServer() {
        return new LoggingLevelLoadListener(false, null);
    }
    
    public static LoggingLevelLoadListener forSingleplayer() {
        return new LoggingLevelLoadListener(true, null);
    }
    
    @Override
    public void start(final Stage stage, final int totalChunks) {
        if (!this.closed) {
            if (this.startTime == Long.MAX_VALUE) {
                final long millis = Util.getMillis();
                this.startTime = millis;
                this.nextLogTime = millis;
            }
            this.progressTracker.start(stage, totalChunks);
            switch (stage) {
                case PREPARE_GLOBAL_SPAWN: {
                    if (this.level != null) {
                        LoggingLevelLoadListener.LOGGER.info("Selecting spawn point for world '{}'...", this.level.dimension().identifier());
                        break;
                    }
                    LoggingLevelLoadListener.LOGGER.info("Selecting global world spawn...");
                    break;
                }
                case LOAD_INITIAL_CHUNKS: {
                    if (this.level != null) {
                        LoggingLevelLoadListener.LOGGER.info("Loading {} persistent chunks for world '{}'...", (Object)totalChunks, this.level.dimension().identifier());
                        break;
                    }
                    LoggingLevelLoadListener.LOGGER.info("Loading {} persistent chunks...", (Object)totalChunks);
                    break;
                }
                case LOAD_PLAYER_CHUNKS: {
                    LoggingLevelLoadListener.LOGGER.info("Loading {} chunks for player spawn...", (Object)totalChunks);
                    break;
                }
            }
        }
    }
    
    @Override
    public void update(final Stage stage, final int readyChunks, final int totalChunks) {
        if (!this.closed) {
            this.progressTracker.update(stage, readyChunks, totalChunks);
            if (Util.getMillis() > this.nextLogTime) {
                this.nextLogTime += 500L;
                final int floor = Mth.floor(this.progressTracker.get() * 100.0f);
                LoggingLevelLoadListener.LOGGER.info(Component.translatable("menu.preparingSpawn", floor).getString());
            }
        }
    }
    
    @Override
    public void finish(final Stage stage) {
        if (!this.closed) {
            this.progressTracker.finish(stage);
            final Stage stage2 = this.includePlayerChunks ? Stage.LOAD_PLAYER_CHUNKS : Stage.LOAD_INITIAL_CHUNKS;
            if (stage == stage2) {
                LoggingLevelLoadListener.LOGGER.info("Prepared spawn area in {} ms", (Object)(Util.getMillis() - this.startTime));
                this.nextLogTime = Long.MAX_VALUE;
                this.closed = true;
            }
        }
    }
    
    @Override
    public void updateFocus(final ResourceKey<Level> dimension, final ChunkPos chunkPos) {
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
