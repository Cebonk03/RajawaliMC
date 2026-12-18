// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.profiling.jfr.event;

import jdk.jfr.Event;
import net.minecraft.world.level.chunk.storage.RegionFileVersion;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import jdk.jfr.EventType;
import net.minecraft.obfuscate.DontObfuscate;
import jdk.jfr.Label;
import jdk.jfr.Name;

@Name("minecraft.ChunkRegionWrite")
@Label("Region File Write")
@DontObfuscate
public class ChunkRegionWriteEvent extends ChunkRegionIoEvent
{
    public static final String EVENT_NAME = "minecraft.ChunkRegionWrite";
    public static final EventType TYPE;
    
    public ChunkRegionWriteEvent(final RegionStorageInfo regionStorageInfo, final ChunkPos chunkPos, final RegionFileVersion version, final int bytes) {
        super(regionStorageInfo, chunkPos, version, bytes);
    }
    
    static {
        TYPE = EventType.getEventType(ChunkRegionWriteEvent.class);
    }
}
