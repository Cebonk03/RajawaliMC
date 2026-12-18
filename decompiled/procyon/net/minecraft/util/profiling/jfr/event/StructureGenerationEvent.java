// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.profiling.jfr.event;

import net.minecraft.world.level.Level;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.core.Holder;
import net.minecraft.world.level.ChunkPos;
import jdk.jfr.EventType;
import net.minecraft.obfuscate.DontObfuscate;
import jdk.jfr.Enabled;
import jdk.jfr.StackTrace;
import jdk.jfr.Category;
import jdk.jfr.Label;
import jdk.jfr.Name;
import jdk.jfr.Event;

@Name("minecraft.StructureGeneration")
@Label("Structure Generation")
@Category({ "Minecraft", "World Generation" })
@StackTrace(false)
@Enabled(false)
@DontObfuscate
public class StructureGenerationEvent extends Event
{
    public static final String EVENT_NAME = "minecraft.StructureGeneration";
    public static final EventType TYPE;
    @Name("chunkPosX")
    @Label("Chunk X Position")
    public final int chunkPosX;
    @Name("chunkPosZ")
    @Label("Chunk Z Position")
    public final int chunkPosZ;
    @Name("structure")
    @Label("Structure")
    public final String structure;
    @Name("level")
    @Label("Level")
    public final String level;
    @Name("success")
    @Label("Success")
    public boolean success;
    
    public StructureGenerationEvent(final ChunkPos chunkPos, final Holder<Structure> structure, final ResourceKey<Level> level) {
        this.chunkPosX = chunkPos.x;
        this.chunkPosZ = chunkPos.z;
        this.structure = structure.getRegisteredName();
        this.level = level.identifier().toString();
    }
    
    static {
        TYPE = EventType.getEventType(StructureGenerationEvent.class);
    }
    
    public interface Fields
    {
        public static final String CHUNK_POS_X = "chunkPosX";
        public static final String CHUNK_POS_Z = "chunkPosZ";
        public static final String STRUCTURE = "structure";
        public static final String LEVEL = "level";
        public static final String SUCCESS = "success";
    }
}
