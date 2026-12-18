// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.chunk_system;

import net.minecraft.util.datafix.fixes.References;
import ca.spottedleaf.moonrise.common.PlatformHooks;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.SharedConstants;

public final class ChunkSystemConverters
{
    private static final int DEFAULT_POI_DATA_VERSION = 1945;
    private static final int DEFAULT_ENTITY_CHUNK_DATA_VERSION = -1;
    
    private static int getCurrentVersion() {
        return SharedConstants.getCurrentVersion().dataVersion().version();
    }
    
    private static int getDataVersion(final CompoundTag data, final int dfl) {
        return data.getIntOr("DataVersion", dfl);
    }
    
    public static CompoundTag convertPoiCompoundTag(final CompoundTag data, final ServerLevel world) {
        final int dataVersion = getDataVersion(data, 1945);
        return PlatformHooks.get().convertNBT(References.POI_CHUNK, world.getServer().getFixerUpper(), data, dataVersion, getCurrentVersion());
    }
    
    public static CompoundTag convertEntityChunkCompoundTag(final CompoundTag data, final ServerLevel world) {
        final int dataVersion = getDataVersion(data, -1);
        return PlatformHooks.get().convertNBT(References.ENTITY_CHUNK, world.getServer().getFixerUpper(), data, dataVersion, getCurrentVersion());
    }
    
    private ChunkSystemConverters() {
    }
}
