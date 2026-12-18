// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.profiling.jfr.stats;

import jdk.jfr.consumer.RecordedEvent;
import net.minecraft.world.level.ChunkPos;
import java.time.Duration;

record StructureGenStat(Duration duration, ChunkPos chunkPos, String structureName, String level, boolean success) implements TimedStat {
    public static StructureGenStat from(final RecordedEvent event) {
        return new StructureGenStat(event.getDuration(), new ChunkPos(event.getInt("chunkPosX"), event.getInt("chunkPosX")), event.getString("structure"), event.getString("level"), event.getBoolean("success"));
    }
}
