// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.paper;

import com.mojang.logging.LogUtils;
import org.spigotmc.TrackingRange;
import net.minecraft.world.level.chunk.status.ChunkStatusTasks;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.util.ProblemReporter;
import org.bukkit.event.entity.EntityRemoveEvent;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Dynamic;
import net.minecraft.nbt.NbtOps;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCDataType;
import ca.spottedleaf.dataconverter.minecraft.MCDataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.nbt.CompoundTag;
import com.mojang.datafixers.DataFixer;
import com.mojang.datafixers.DSL;
import io.papermc.paper.configuration.GlobalConfiguration;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.entity.EntityTypeTest;
import java.util.Iterator;
import java.util.Collection;
import net.minecraft.world.entity.boss.enderdragon.EnderDragonPart;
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
import org.slf4j.Logger;
import ca.spottedleaf.moonrise.common.PlatformHooks;
import ca.spottedleaf.moonrise.paper.util.BaseChunkSystemHooks;

public final class PaperHooks extends BaseChunkSystemHooks implements PlatformHooks
{
    private static final Logger LOGGER;
    
    @Override
    public String getBrand() {
        return "Paper";
    }
    
    @Override
    public int getLightEmission(final BlockState blockState, final BlockGetter world, final BlockPos pos) {
        return blockState.getLightEmission();
    }
    
    @Override
    public Predicate<BlockState> maybeHasLightEmission() {
        return state -> state.getLightEmission() != 0;
    }
    
    @Override
    public boolean hasCurrentlyLoadingChunk() {
        return false;
    }
    
    @Override
    public LevelChunk getCurrentlyLoadingChunk(final GenerationChunkHolder holder) {
        return null;
    }
    
    @Override
    public void setCurrentlyLoading(final GenerationChunkHolder holder, final LevelChunk levelChunk) {
    }
    
    @Override
    public void chunkFullStatusComplete(final LevelChunk newChunk, final ProtoChunk original) {
    }
    
    @Override
    public boolean allowAsyncTicketUpdates() {
        return true;
    }
    
    @Override
    public void onChunkHolderTicketChange(final ServerLevel world, final ChunkHolder holder, final int oldLevel, final int newLevel) {
    }
    
    @Override
    public void chunkUnloadFromWorld(final LevelChunk chunk) {
    }
    
    @Override
    public void chunkSyncSave(final ServerLevel world, final ChunkAccess chunk, final SerializableChunkData data) {
    }
    
    @Override
    public void onChunkWatch(final ServerLevel world, final LevelChunk chunk, final ServerPlayer player) {
    }
    
    @Override
    public void onChunkUnWatch(final ServerLevel world, final ChunkPos chunk, final ServerPlayer player) {
    }
    
    @Override
    public void addToGetEntities(final Level world, final Entity entity, final AABB boundingBox, final Predicate<? super Entity> predicate, final List<Entity> into) {
        final Collection<EnderDragonPart> parts = world.dragonParts();
        if (parts.isEmpty()) {
            return;
        }
        for (final EnderDragonPart part : parts) {
            if (part != entity && part.getBoundingBox().intersects(boundingBox) && (predicate == null || predicate.test(part))) {
                into.add(part);
            }
        }
    }
    
    @Override
    public <T extends Entity> void addToGetEntities(final Level world, final EntityTypeTest<Entity, T> entityTypeTest, final AABB boundingBox, final Predicate<? super T> predicate, final List<? super T> into, final int maxCount) {
        if (into.size() >= maxCount) {
            return;
        }
        final Collection<EnderDragonPart> parts = world.dragonParts();
        if (parts.isEmpty()) {
            return;
        }
        for (final EnderDragonPart part : parts) {
            if (!part.getBoundingBox().intersects(boundingBox)) {
                continue;
            }
            final T casted = entityTypeTest.tryCast(part);
            if (casted == null || (predicate != null && !predicate.test(casted))) {
                continue;
            }
            into.add(casted);
            if (into.size() >= maxCount) {
                break;
            }
        }
    }
    
    @Override
    public void entityMove(final Entity entity, final long oldSection, final long newSection) {
    }
    
    @Override
    public boolean screenEntity(final ServerLevel world, final Entity entity, final boolean fromDisk, final boolean event) {
        return true;
    }
    
    @Override
    public long[] getCounterTypesUncached(final TicketType type) {
        final LongArrayList ret = new LongArrayList();
        if (type == TicketType.FORCED) {
            ret.add(0L);
        }
        if (type.shouldKeepDimensionActive()) {
            ret.add(1L);
        }
        return ret.toLongArray();
    }
    
    @Override
    public boolean configFixMC224294() {
        return true;
    }
    
    @Override
    public boolean configAutoConfigSendDistance() {
        return GlobalConfiguration.get().chunkLoadingAdvanced.autoConfigSendDistance;
    }
    
    @Override
    public double configPlayerMaxLoadRate() {
        return GlobalConfiguration.get().chunkLoadingBasic.playerMaxChunkLoadRate;
    }
    
    @Override
    public double configPlayerMaxGenRate() {
        return GlobalConfiguration.get().chunkLoadingBasic.playerMaxChunkGenerateRate;
    }
    
    @Override
    public double configPlayerMaxSendRate() {
        return GlobalConfiguration.get().chunkLoadingBasic.playerMaxChunkSendRate;
    }
    
    @Override
    public int configPlayerMaxConcurrentLoads() {
        return GlobalConfiguration.get().chunkLoadingAdvanced.playerMaxConcurrentChunkLoads;
    }
    
    @Override
    public int configPlayerMaxConcurrentGens() {
        return GlobalConfiguration.get().chunkLoadingAdvanced.playerMaxConcurrentChunkGenerates;
    }
    
    @Override
    public long configAutoSaveInterval(final ServerLevel world) {
        return world.autoSaveInterval;
    }
    
    @Override
    public int configMaxAutoSavePerTick(final ServerLevel world) {
        return world.maxAutoSaveChunksPerTick;
    }
    
    @Override
    public boolean configFixMC159283() {
        return true;
    }
    
    @Override
    public boolean forceNoSave(final ChunkAccess chunk) {
        if (chunk instanceof final LevelChunk levelChunk) {
            if (levelChunk.mustNotSave) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public CompoundTag convertNBT(final DSL.TypeReference type, final DataFixer dataFixer, final CompoundTag nbt, final int fromVersion, final int toVersion) {
        if (type == References.PLAYER) {
            return MCDataConverter.convertTag(MCTypeRegistry.PLAYER, nbt, fromVersion, toVersion);
        }
        if (type == References.CHUNK) {
            return MCDataConverter.convertTag(MCTypeRegistry.CHUNK, nbt, fromVersion, toVersion);
        }
        if (type == References.STRUCTURE) {
            return MCDataConverter.convertTag(MCTypeRegistry.STRUCTURE, nbt, fromVersion, toVersion);
        }
        if (type == References.POI_CHUNK) {
            return MCDataConverter.convertTag(MCTypeRegistry.POI_CHUNK, nbt, fromVersion, toVersion);
        }
        if (type == References.ENTITY_CHUNK) {
            return MCDataConverter.convertTag(MCTypeRegistry.ENTITY_CHUNK, nbt, fromVersion, toVersion);
        }
        if (type == References.ITEM_STACK) {
            return MCDataConverter.convertTag(MCTypeRegistry.ITEM_STACK, nbt, fromVersion, toVersion);
        }
        if (type == References.ENTITY || type == References.ENTITY_TREE) {
            return MCDataConverter.convertTag(MCTypeRegistry.ENTITY, nbt, fromVersion, toVersion);
        }
        return dataFixer.update(type, new Dynamic<CompoundTag>((DynamicOps<CompoundTag>)NbtOps.INSTANCE, nbt), fromVersion, toVersion).getValue();
    }
    
    @Override
    public boolean hasMainChunkLoadHook() {
        return false;
    }
    
    @Override
    public void mainChunkLoad(final ChunkAccess chunk, final SerializableChunkData chunkData) {
    }
    
    @Override
    public List<Entity> modifySavedEntities(final ServerLevel world, final int chunkX, final int chunkZ, final List<Entity> entities) {
        return entities;
    }
    
    @Override
    public void unloadEntity(final Entity entity) {
        entity.setRemoved(Entity.RemovalReason.UNLOADED_TO_CHUNK, EntityRemoveEvent.Cause.UNLOAD);
    }
    
    @Override
    public void postLoadProtoChunk(final ServerLevel world, final ProtoChunk chunk) {
        try (final ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(chunk.problemPath(), PaperHooks.LOGGER)) {
            ChunkStatusTasks.postLoadProtoChunk(world, TagValueInput.create(scopedCollector, world.registryAccess(), chunk.getEntities()), chunk.getPos());
        }
    }
    
    @Override
    public int modifyEntityTrackingRange(final Entity entity, final int currentRange) {
        return TrackingRange.getEntityTrackingRange(entity, currentRange);
    }
    
    @Override
    public boolean addTicketForEnderPearls(final ServerLevel world) {
        return !world.paperConfig().misc.legacyEnderPearlBehavior;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
