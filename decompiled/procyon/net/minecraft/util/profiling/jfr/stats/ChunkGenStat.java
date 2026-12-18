// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.profiling.jfr.stats;

import jdk.jfr.consumer.RecordedEvent;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.server.level.ColumnPos;
import net.minecraft.world.level.ChunkPos;
import java.time.Duration;

record ChunkGenStat(Duration duration, ChunkPos chunkPos, ColumnPos worldPos, ChunkStatus status, String level) implements TimedStat {
    public static ChunkGenStat from(final RecordedEvent event) {
        return new ChunkGenStat(event.getDuration(), new ChunkPos(event.getInt("chunkPosX"), event.getInt("chunkPosX")), new ColumnPos(event.getInt("worldPosX"), event.getInt("worldPosZ")), ChunkStatus.byName(event.getString("status")), event.getString("level"));
    }
}
