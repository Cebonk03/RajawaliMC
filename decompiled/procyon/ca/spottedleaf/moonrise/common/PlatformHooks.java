// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.common;

import java.util.ServiceLoader;
import net.minecraft.nbt.CompoundTag;
import com.mojang.datafixers.DataFixer;
import com.mojang.datafixers.DSL;
import net.minecraft.world.level.entity.EntityTypeTest;
import java.util.List;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.server.level.GenerationChunkHolder;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import ca.spottedleaf.moonrise.common.util.ChunkSystemHooks;

public interface PlatformHooks extends ChunkSystemHooks
{
    default PlatformHooks get() {
        return Holder.INSTANCE;
    }
    
    String getBrand();
    
    int getLightEmission(final BlockState p0, final BlockGetter p1, final BlockPos p2);
    
    Predicate<BlockState> maybeHasLightEmission();
    
    boolean hasCurrentlyLoadingChunk();
    
    LevelChunk getCurrentlyLoadingChunk(final GenerationChunkHolder p0);
    
    void setCurrentlyLoading(final GenerationChunkHolder p0, final LevelChunk p1);
    
    void chunkFullStatusComplete(final LevelChunk p0, final ProtoChunk p1);
    
    boolean allowAsyncTicketUpdates();
    
    void onChunkHolderTicketChange(final ServerLevel p0, final ChunkHolder p1, final int p2, final int p3);
    
    void chunkUnloadFromWorld(final LevelChunk p0);
    
    void chunkSyncSave(final ServerLevel p0, final ChunkAccess p1, final SerializableChunkData p2);
    
    void onChunkWatch(final ServerLevel p0, final LevelChunk p1, final ServerPlayer p2);
    
    void onChunkUnWatch(final ServerLevel p0, final ChunkPos p1, final ServerPlayer p2);
    
    void addToGetEntities(final Level p0, final Entity p1, final AABB p2, final Predicate<? super Entity> p3, final List<Entity> p4);
    
     <T extends Entity> void addToGetEntities(final Level p0, final EntityTypeTest<Entity, T> p1, final AABB p2, final Predicate<? super T> p3, final List<? super T> p4, final int p5);
    
    void entityMove(final Entity p0, final long p1, final long p2);
    
    boolean configFixMC224294();
    
    boolean configAutoConfigSendDistance();
    
    double configPlayerMaxLoadRate();
    
    double configPlayerMaxGenRate();
    
    double configPlayerMaxSendRate();
    
    int configPlayerMaxConcurrentLoads();
    
    int configPlayerMaxConcurrentGens();
    
    long configAutoSaveInterval(final ServerLevel p0);
    
    int configMaxAutoSavePerTick(final ServerLevel p0);
    
    boolean configFixMC159283();
    
    boolean forceNoSave(final ChunkAccess p0);
    
    CompoundTag convertNBT(final DSL.TypeReference p0, final DataFixer p1, final CompoundTag p2, final int p3, final int p4);
    
    boolean hasMainChunkLoadHook();
    
    void mainChunkLoad(final ChunkAccess p0, final SerializableChunkData p1);
    
    List<Entity> modifySavedEntities(final ServerLevel p0, final int p1, final int p2, final List<Entity> p3);
    
    void unloadEntity(final Entity p0);
    
    void postLoadProtoChunk(final ServerLevel p0, final ProtoChunk p1);
    
    int modifyEntityTrackingRange(final Entity p0, final int p1);
    
    boolean addTicketForEnderPearls(final ServerLevel p0);
    
    public static final class Holder
    {
        private static final PlatformHooks INSTANCE;
        
        private Holder() {
        }
        
        static {
            INSTANCE = ServiceLoader.load(PlatformHooks.class, PlatformHooks.class.getClassLoader()).findFirst().orElseThrow(() -> new RuntimeException("Failed to locate PlatformHooks"));
        }
    }
}
