// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.chunk;

import com.destroystokyo.paper.exception.ServerException;
import com.destroystokyo.paper.event.server.ServerExceptionEvent;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.block.Blocks;
import com.mojang.logging.LogUtils;
import net.minecraft.CrashReportCategory;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import java.util.List;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.util.debug.DebugStructureInfo;
import java.util.ArrayList;
import net.minecraft.util.debug.DebugSubscriptions;
import com.google.common.collect.UnmodifiableIterator;
import it.unimi.dsi.fastutil.shorts.ShortListIterator;
import it.unimi.dsi.fastutil.shorts.ShortList;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.util.ProblemReporter;
import java.util.function.BiConsumer;
import net.minecraft.network.protocol.game.ClientboundLevelChunkPacketData;
import java.util.function.Consumer;
import net.minecraft.network.FriendlyByteBuf;
import org.bukkit.event.world.ChunkUnloadEvent;
import org.bukkit.World;
import org.bukkit.Chunk;
import org.bukkit.Server;
import org.bukkit.event.world.ChunkPopulateEvent;
import org.bukkit.generator.BlockPopulator;
import java.util.Random;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.event.Event;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.craftbukkit.CraftChunk;
import net.minecraft.world.level.gameevent.GameEventListener;
import net.minecraft.core.HolderLookup;
import com.destroystokyo.paper.exception.ServerInternalException;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.lighting.LightEngine;
import net.minecraft.core.SectionPos;
import com.universeprojects.util.CombinedHeightmapUpdate;
import ca.spottedleaf.moonrise.common.util.TickThread;
import net.minecraft.world.level.gameevent.EuclideanGameEventListenerRegistry;
import net.minecraft.world.ticks.TickContainerAccess;
import java.util.Iterator;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import java.util.Collection;
import java.util.Collections;
import ca.spottedleaf.moonrise.common.util.WorldUtil;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.levelgen.blending.BlendingData;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.block.state.BlockState;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.ticks.LevelChunkTicks;
import net.minecraft.world.level.gameevent.GameEventListenerRegistry;
import net.minecraft.server.level.FullChunkStatus;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import java.util.Map;
import net.minecraft.world.level.block.entity.TickingBlockEntity;
import org.slf4j.Logger;
import ca.spottedleaf.moonrise.patches.getblock.GetBlockChunk;
import ca.spottedleaf.moonrise.patches.starlight.chunk.StarlightChunk;
import ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkSystemLevelChunk;
import net.minecraft.util.debug.DebugValueSource;

public class LevelChunk extends ChunkAccess implements DebugValueSource, ChunkSystemLevelChunk, StarlightChunk, GetBlockChunk
{
    static final Logger LOGGER;
    private static final TickingBlockEntity NULL_TICKER;
    private final Map<BlockPos, RebindableTickingBlockEntityWrapper> tickersInLevel;
    public boolean loaded;
    public final ServerLevel level;
    private Supplier<FullChunkStatus> fullStatus;
    private PostLoadProcessor postLoad;
    private final GameEventListenerRegistry[] gameEventListenerRegistrySections;
    private static final int GAME_EVENT_DISPATCHER_RADIUS = 2;
    private final LevelChunkTicks<Block> blockTicks;
    private final LevelChunkTicks<Fluid> fluidTicks;
    private UnsavedListener unsavedListener;
    public boolean mustNotSave;
    public boolean needsDecoration;
    boolean loadedTicketLevel;
    private boolean postProcessingDone;
    private NewChunkHolder chunkAndHolder;
    private static final BlockState AIR_BLOCKSTATE;
    private static final FluidState AIR_FLUIDSTATE;
    private static final BlockState VOID_AIR_BLOCKSTATE;
    private final int minSection;
    private final int maxSection;
    private final boolean debug;
    private final BlockState defaultBlockState;
    private int lightningTick;
    private static final BlockState DEFAULT_BLOCK_STATE;
    public FullChunkStatus chunkFullStatus;
    
    private static int getGameEventSectionIndex(final int sectionIndex) {
        return sectionIndex + 2;
    }
    
    private static int getGameEventSectionLength(final int sectionCount) {
        return sectionCount + 4;
    }
    
    @Override
    public final boolean moonrise$isPostProcessingDone() {
        return this.postProcessingDone;
    }
    
    @Override
    public final NewChunkHolder moonrise$getChunkHolder() {
        return this.chunkAndHolder;
    }
    
    @Override
    public final void moonrise$setChunkHolder(final NewChunkHolder holder) {
        this.chunkAndHolder = holder;
    }
    
    @Override
    public final BlockState moonrise$getBlock(final int x, final int y, final int z) {
        return this.getBlockStateFinal(x, y, z);
    }
    
    public final boolean shouldDoLightning(final RandomSource random) {
        if (this.lightningTick-- <= 0) {
            this.lightningTick = random.nextInt(this.level.spigotConfig.thunderChance) << 1;
            return true;
        }
        return false;
    }
    
    public LevelChunk(final Level level, final ChunkPos pos) {
        this(level, pos, UpgradeData.EMPTY, new LevelChunkTicks<Block>(), new LevelChunkTicks<Fluid>(), 0L, null, null, null);
    }
    
    public LevelChunk(final Level level, final ChunkPos pos, final UpgradeData data, final LevelChunkTicks<Block> blockTicks, final LevelChunkTicks<Fluid> fluidTicks, final long inhabitedTime, final LevelChunkSection[] sections, final PostLoadProcessor postLoad, final BlendingData blendingData) {
        super(pos, data, level, PalettedContainerFactory.create(MinecraftServer.getServer().registryAccess()), inhabitedTime, sections, blendingData);
        this.tickersInLevel = (Map<BlockPos, RebindableTickingBlockEntityWrapper>)(UniverseConfig.optimiseBlockEntities ? new Object2ObjectOpenHashMap<Object, Object>() : Maps.newHashMap());
        this.unsavedListener = (chunkPos -> {});
        this.chunkFullStatus = FullChunkStatus.FULL;
        this.level = (ServerLevel)level;
        this.gameEventListenerRegistrySections = new GameEventListenerRegistry[getGameEventSectionLength(this.getSectionsCount())];
        for (final Heightmap.Types types : Heightmap.Types.values()) {
            if (ChunkStatus.FULL.heightmapsAfter().contains(types)) {
                super.heightmaps.put(types, new Heightmap(this, types));
            }
        }
        this.postLoad = postLoad;
        this.blockTicks = blockTicks;
        this.fluidTicks = fluidTicks;
        this.minSection = WorldUtil.getMinSection(level);
        this.maxSection = WorldUtil.getMaxSection(level);
        final boolean empty = this instanceof EmptyLevelChunk;
        this.debug = (!empty && this.level.isDebug());
        this.defaultBlockState = (empty ? LevelChunk.VOID_AIR_BLOCKSTATE : LevelChunk.AIR_BLOCKSTATE);
        this.lightningTick = level.simpleRandom.nextInt(100000) << 1;
    }
    
    public LevelChunk(final ServerLevel level, final ProtoChunk chunk, final PostLoadProcessor postLoad) {
        this(level, chunk.getPos(), chunk.getUpgradeData(), chunk.unpackBlockTicks(), chunk.unpackFluidTicks(), chunk.getInhabitedTime(), chunk.getSections(), postLoad, chunk.getBlendingData());
        if (!Collections.disjoint(chunk.pendingBlockEntities.keySet(), chunk.blockEntities.keySet())) {
            LevelChunk.LOGGER.error("Chunk at {} contains duplicated block entities", chunk.getPos());
        }
        for (final BlockEntity blockEntity : chunk.getBlockEntities().values()) {
            this.setBlockEntity(blockEntity);
        }
        super.pendingBlockEntities.putAll(chunk.getBlockEntityNbts());
        for (int i = 0; i < chunk.getPostProcessing().length; ++i) {
            super.postProcessing[i] = chunk.getPostProcessing()[i];
        }
        this.setAllStarts(chunk.getAllStarts());
        this.setAllReferences(chunk.getAllReferences());
        for (final Map.Entry<Heightmap.Types, Heightmap> entry : chunk.getHeightmaps()) {
            if (ChunkStatus.FULL.heightmapsAfter().contains(entry.getKey())) {
                this.setHeightmap(entry.getKey(), entry.getValue().getRawData());
            }
        }
        this.setLightCorrect(chunk.isLightCorrect());
        this.markUnsaved();
        this.needsDecoration = true;
        super.persistentDataContainer = chunk.persistentDataContainer;
        this.starlight$setBlockNibbles(chunk.starlight$getBlockNibbles());
        this.starlight$setSkyNibbles(chunk.starlight$getSkyNibbles());
        this.starlight$setSkyEmptinessMap(chunk.starlight$getSkyEmptinessMap());
        this.starlight$setBlockEmptinessMap(chunk.starlight$getBlockEmptinessMap());
    }
    
    public void setUnsavedListener(final UnsavedListener unsavedListener) {
        this.unsavedListener = unsavedListener;
        if (this.isUnsaved()) {
            unsavedListener.setUnsaved(super.chunkPos);
        }
    }
    
    @Override
    public long getInhabitedTime() {
        return (this.level.fixedChunkInhabitedTime < 0L) ? super.getInhabitedTime() : this.level.fixedChunkInhabitedTime;
    }
    
    @Override
    public void markUnsaved() {
        final boolean isUnsaved = this.isUnsaved();
        super.markUnsaved();
        if (!isUnsaved) {
            this.unsavedListener.setUnsaved(super.chunkPos);
        }
    }
    
    @Override
    public TickContainerAccess<Block> getBlockTicks() {
        return this.blockTicks;
    }
    
    @Override
    public TickContainerAccess<Fluid> getFluidTicks() {
        return this.fluidTicks;
    }
    
    @Override
    public PackedTicks getTicksForSerialization(final long gameTime) {
        return new PackedTicks(this.blockTicks.pack(gameTime), this.fluidTicks.pack(gameTime));
    }
    
    @Override
    public GameEventListenerRegistry getListenerRegistry(final int sectionY) {
        final ServerLevel level = this.level;
        if (!(level instanceof ServerLevel)) {
            return super.getListenerRegistry(sectionY);
        }
        final ServerLevel serverLevel = level;
        final int sectionIndex = getGameEventSectionIndex(this.getSectionIndexFromSectionY(sectionY));
        if (sectionIndex < 0 || sectionIndex >= this.gameEventListenerRegistrySections.length) {
            return GameEventListenerRegistry.NOOP;
        }
        GameEventListenerRegistry dispatcher = this.gameEventListenerRegistrySections[sectionIndex];
        if (dispatcher == null) {
            final GameEventListenerRegistry[] gameEventListenerRegistrySections = this.gameEventListenerRegistrySections;
            final int n = sectionIndex;
            final GameEventListenerRegistry gameEventListenerRegistry = new EuclideanGameEventListenerRegistry(serverLevel, sectionY, this::removeGameEventListenerRegistry);
            gameEventListenerRegistrySections[n] = gameEventListenerRegistry;
            dispatcher = gameEventListenerRegistry;
        }
        return dispatcher;
    }
    
    @Override
    public BlockState getBlockState(final int x, final int y, final int z) {
        return this.getBlockStateFinal(x, y, z);
    }
    
    public final BlockState getBlockStateFinal(final int x, final int y, final int z) {
        final int sectionIndex = (y >> 4) - this.minSection;
        if ((sectionIndex | super.sectionsLen - sectionIndex - 1) >= 0) {
            final LevelChunkSection section = super.sections[sectionIndex];
            if (section.nonEmptyBlockCount != 0) {
                return section.states.get((y & 0xF) << 8 | (z & 0xF) << 4 | (x & 0xF));
            }
        }
        return LevelChunk.DEFAULT_BLOCK_STATE;
    }
    
    @Override
    public BlockState getBlockState(final BlockPos pos) {
        return this.getBlockStateFinal(pos.getX(), pos.getY(), pos.getZ());
    }
    
    @Override
    public final FluidState getFluidIfLoaded(final BlockPos pos) {
        return this.getFluidState(pos);
    }
    
    @Override
    public final BlockState getBlockStateIfLoaded(final BlockPos pos) {
        return this.getBlockState(pos);
    }
    
    @Override
    public FluidState getFluidState(final BlockPos pos) {
        return this.getFluidState(pos.getX(), pos.getY(), pos.getZ());
    }
    
    @Override
    public FluidState getFluidState(final int x, final int y, final int z) {
        final int sectionIndex = (y >> 4) - this.minSection;
        if ((sectionIndex | super.sectionsLen - sectionIndex - 1) >= 0) {
            final LevelChunkSection section = super.sections[sectionIndex];
            if (section.nonEmptyBlockCount != 0) {
                return section.states.get((y & 0xF) << 8 | (z & 0xF) << 4 | (x & 0xF)).getFluidState();
            }
        }
        return LevelChunk.AIR_FLUIDSTATE;
    }
    
    @Override
    public BlockState setBlockState(final BlockPos pos, final BlockState state, @Block.UpdateFlags final int flags) {
        if (UniverseConfig.enableParallelWorldTicking) {
            TickThread.ensureTickThread(this.level, pos, "Updating block asynchronously");
        }
        final int y = pos.getY();
        final LevelChunkSection section = this.getSection(this.getSectionIndex(y));
        final boolean hasOnlyAir = section.hasOnlyAir();
        if (hasOnlyAir && state.isAir()) {
            return null;
        }
        final int i = pos.getX() & 0xF;
        final int i2 = y & 0xF;
        final int i3 = pos.getZ() & 0xF;
        final BlockState blockState = section.setBlockState(i, i2, i3, state);
        if (blockState == state) {
            return null;
        }
        final Block block = state.getBlock();
        CombinedHeightmapUpdate.updateHeightmaps(super.heightmaps.get(Heightmap.Types.MOTION_BLOCKING), super.heightmaps.get(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES), super.heightmaps.get(Heightmap.Types.OCEAN_FLOOR), super.heightmaps.get(Heightmap.Types.WORLD_SURFACE), this, i, y, i3, state);
        final boolean hasOnlyAir2 = section.hasOnlyAir();
        if (hasOnlyAir != hasOnlyAir2) {
            this.level.getChunkSource().getLightEngine().updateSectionStatus(pos, hasOnlyAir2);
            this.level.getChunkSource().onSectionEmptinessChanged(super.chunkPos.x, SectionPos.blockToSectionCoord(y), super.chunkPos.z, hasOnlyAir2);
        }
        if (!UniverseConfig.disableBlockLightUpdates && LightEngine.hasDifferentLightProperties(blockState, state)) {
            this.level.getChunkSource().getLightEngine().checkBlock(pos);
        }
        final boolean flag = !blockState.is(block);
        final boolean flag2 = (flags & 0x40) != 0x0;
        final boolean flag3 = (flags & 0x100) == 0x0;
        if (flag && blockState.hasBlockEntity() && !state.shouldChangedStateKeepBlockEntity(blockState)) {
            if (!this.level.isClientSide() && flag3) {
                final BlockEntity blockEntity = this.level.getBlockEntity(pos);
                if (blockEntity != null) {
                    blockEntity.preRemoveSideEffects(pos, blockState);
                }
            }
            this.removeBlockEntity(pos);
        }
        if (flag || block instanceof BaseRailBlock) {
            final ServerLevel level = this.level;
            if (level instanceof ServerLevel) {
                final ServerLevel serverLevel = level;
                if ((flags & 0x1) != 0x0 || flag2) {
                    blockState.affectNeighborsAfterRemoval(serverLevel, pos, flag2);
                }
            }
        }
        if (!section.getBlockState(i, i2, i3).is(block)) {
            return null;
        }
        if (!this.level.isClientSide() && (flags & 0x200) == 0x0 && (!this.level.captureBlockStates || block instanceof BaseEntityBlock)) {
            state.onPlace(this.level, pos, blockState, flag2);
        }
        if (state.hasBlockEntity()) {
            BlockEntity blockEntity = this.getBlockEntity(pos, EntityCreationType.CHECK);
            if (blockEntity != null && !blockEntity.isValidBlockState(state)) {
                LevelChunk.LOGGER.warn("Found mismatched block entity @ {}: type = {}, state = {}", pos, blockEntity.getType().builtInRegistryHolder().key().identifier(), state);
                this.removeBlockEntity(pos);
                blockEntity = null;
            }
            if (blockEntity == null) {
                blockEntity = ((EntityBlock)block).newBlockEntity(pos, state);
                if (blockEntity != null) {
                    this.addAndRegisterBlockEntity(blockEntity);
                }
            }
            else {
                blockEntity.setBlockState(state);
                this.updateBlockEntityTicker(blockEntity);
            }
        }
        this.markUnsaved();
        return blockState;
    }
    
    @Deprecated
    @Override
    public void addEntity(final Entity entity) {
    }
    
    private BlockEntity createBlockEntity(final BlockPos pos) {
        final BlockState blockState = this.getBlockState(pos);
        return blockState.hasBlockEntity() ? ((EntityBlock)blockState.getBlock()).newBlockEntity(pos, blockState) : null;
    }
    
    @Override
    public BlockEntity getBlockEntity(final BlockPos pos) {
        return this.getBlockEntity(pos, EntityCreationType.CHECK);
    }
    
    public BlockEntity getBlockEntity(final BlockPos pos, final EntityCreationType creationType) {
        BlockEntity blockEntity = this.level.capturedTileEntities.isEmpty() ? null : this.level.capturedTileEntities.get(pos);
        if (blockEntity == null) {
            blockEntity = super.blockEntities.get(pos);
        }
        if (blockEntity == null) {
            final CompoundTag compoundTag = super.pendingBlockEntities.remove(pos);
            if (compoundTag != null) {
                final BlockEntity blockEntity2 = this.promotePendingBlockEntity(pos, compoundTag);
                if (blockEntity2 != null) {
                    return blockEntity2;
                }
            }
        }
        if (blockEntity == null) {
            if (creationType == EntityCreationType.IMMEDIATE) {
                blockEntity = this.createBlockEntity(pos);
                if (blockEntity != null) {
                    this.addAndRegisterBlockEntity(blockEntity);
                }
            }
        }
        else if (blockEntity.isRemoved()) {
            super.blockEntities.remove(pos);
            return null;
        }
        return blockEntity;
    }
    
    public void addAndRegisterBlockEntity(final BlockEntity blockEntity) {
        this.setBlockEntity(blockEntity);
        if (this.isInLevel()) {
            final ServerLevel level = this.level;
            if (level instanceof ServerLevel) {
                final ServerLevel serverLevel = level;
                this.addGameEventListener(blockEntity, serverLevel);
            }
            this.level.onBlockEntityAdded(blockEntity);
            this.updateBlockEntityTicker(blockEntity);
        }
    }
    
    private boolean isInLevel() {
        return this.loaded || this.level.isClientSide();
    }
    
    boolean isTicking(final BlockPos pos) {
        if (this.level.getWorldBorder().isWithinBounds(pos)) {
            final ServerLevel level = this.level;
            if (level instanceof ServerLevel) {
                final ServerLevel serverLevel = level;
                if (!this.getFullStatus().isOrAfter(FullChunkStatus.BLOCK_TICKING) || !serverLevel.areEntitiesLoaded(ChunkPos.asLong(pos))) {
                    return false;
                }
            }
            return true;
        }
        return false;
    }
    
    @Override
    public void setBlockEntity(final BlockEntity blockEntity) {
        final BlockPos blockPos = blockEntity.getBlockPos();
        final BlockState blockState = this.getBlockState(blockPos);
        if (!blockState.hasBlockEntity()) {
            final ServerInternalException e = new ServerInternalException("Trying to set block entity %s at position %s, but state %s does not allow it".formatted(blockEntity, blockPos, blockState));
            e.printStackTrace();
            ServerInternalException.reportInternalException(e);
        }
        else {
            final BlockState blockState2 = blockEntity.getBlockState();
            if (blockState != blockState2) {
                if (!blockEntity.getType().isValid(blockState)) {
                    LevelChunk.LOGGER.warn("Trying to set block entity {} at position {}, but state {} does not allow it", blockEntity, blockPos, blockState);
                    return;
                }
                if (blockState.getBlock() != blockState2.getBlock()) {
                    LevelChunk.LOGGER.warn("Block state mismatch on block entity {} in position {}, {} != {}, updating", blockEntity, blockPos, blockState, blockState2);
                }
                blockEntity.setBlockState(blockState);
            }
            blockEntity.setLevel(this.level);
            blockEntity.clearRemoved();
            final BlockEntity blockEntity2 = super.blockEntities.put(blockPos.immutable(), blockEntity);
            if (blockEntity2 != null && blockEntity2 != blockEntity) {
                blockEntity2.setRemoved();
            }
        }
    }
    
    @Override
    public CompoundTag getBlockEntityNbtForSaving(final BlockPos pos, final HolderLookup.Provider registries) {
        final BlockEntity blockEntity = this.getBlockEntity(pos);
        if (blockEntity != null && !blockEntity.isRemoved()) {
            final CompoundTag compoundTag = blockEntity.saveWithFullMetadata(this.level.registryAccess());
            compoundTag.putBoolean("keepPacked", false);
            return compoundTag;
        }
        CompoundTag compoundTag = super.pendingBlockEntities.get(pos);
        if (compoundTag != null) {
            compoundTag = compoundTag.copy();
            compoundTag.putBoolean("keepPacked", true);
        }
        return compoundTag;
    }
    
    @Override
    public void removeBlockEntity(final BlockPos pos) {
        if (this.isInLevel()) {
            final BlockEntity blockEntity = super.blockEntities.remove(pos);
            if (!super.pendingBlockEntities.isEmpty()) {
                super.pendingBlockEntities.remove(pos);
            }
            if (blockEntity != null) {
                final ServerLevel level = this.level;
                if (level instanceof ServerLevel) {
                    final ServerLevel serverLevel = level;
                    this.removeGameEventListener(blockEntity, serverLevel);
                    serverLevel.debugSynchronizers().dropBlockEntity(pos);
                }
                blockEntity.setRemoved();
            }
        }
        this.removeBlockEntityTicker(pos);
    }
    
    private <T extends BlockEntity> void removeGameEventListener(final T blockEntity, final ServerLevel level) {
        final Block block = blockEntity.getBlockState().getBlock();
        if (block instanceof final EntityBlock entityBlock) {
            final GameEventListener listener = entityBlock.getListener(level, blockEntity);
            if (listener != null) {
                final int sectionPosY = SectionPos.blockToSectionCoord(blockEntity.getBlockPos().getY());
                final GameEventListenerRegistry listenerRegistry = this.getListenerRegistry(sectionPosY);
                listenerRegistry.unregister(listener);
            }
        }
    }
    
    private void removeGameEventListenerRegistry(final int sectionY) {
        this.gameEventListenerRegistrySections[getGameEventSectionIndex(this.getSectionIndexFromSectionY(sectionY))] = null;
    }
    
    private void removeBlockEntityTicker(final BlockPos pos) {
        final RebindableTickingBlockEntityWrapper rebindableTickingBlockEntityWrapper = this.tickersInLevel.remove(pos);
        if (rebindableTickingBlockEntityWrapper != null) {
            rebindableTickingBlockEntityWrapper.rebind(LevelChunk.NULL_TICKER);
        }
    }
    
    public void runPostLoad() {
        if (this.postLoad != null) {
            this.postLoad.run(this);
            this.postLoad = null;
        }
    }
    
    public void loadCallback() {
        if (this.loadedTicketLevel) {
            LevelChunk.LOGGER.error("Double calling chunk load!", new Throwable());
        }
        this.loadedTicketLevel = true;
        final Server server = this.level.getCraftServer();
        if (server != null) {
            final Chunk bukkitChunk = new CraftChunk(this);
            server.getPluginManager().callEvent(new ChunkLoadEvent(bukkitChunk, this.needsDecoration));
            CraftEventFactory.callEntitiesLoadEvent(this.level, super.chunkPos, this.level.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(super.locX, super.locZ).getEntityChunk().getAllEntities());
            if (this.needsDecoration) {
                this.needsDecoration = false;
                final Random random = new Random();
                random.setSeed(this.level.getSeed());
                final long xRand = random.nextLong() / 2L * 2L + 1L;
                final long zRand = random.nextLong() / 2L * 2L + 1L;
                random.setSeed(super.chunkPos.x * xRand + super.chunkPos.z * zRand ^ this.level.getSeed());
                final World world = this.level.getWorld();
                if (world != null) {
                    this.level.populating = true;
                    try {
                        for (final BlockPopulator populator : world.getPopulators()) {
                            populator.populate(world, random, bukkitChunk);
                        }
                    }
                    finally {
                        this.level.populating = false;
                    }
                }
                server.getPluginManager().callEvent(new ChunkPopulateEvent(bukkitChunk));
            }
        }
    }
    
    public void unloadCallback() {
        if (!this.loadedTicketLevel) {
            LevelChunk.LOGGER.error("Double calling chunk unload!", new Throwable());
        }
        final Server server = this.level.getCraftServer();
        CraftEventFactory.callEntitiesUnloadEvent(this.level, super.chunkPos, this.level.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(super.locX, super.locZ).getEntityChunk().getAllEntities());
        final Chunk bukkitChunk = new CraftChunk(this);
        final ChunkUnloadEvent unloadEvent = new ChunkUnloadEvent(bukkitChunk, true);
        server.getPluginManager().callEvent(unloadEvent);
        this.mustNotSave = !unloadEvent.isSaveChunk();
        this.loadedTicketLevel = false;
    }
    
    @Override
    public boolean isUnsaved() {
        final long gameTime = this.level.getGameTime();
        return this.blockTicks.moonrise$isDirty(gameTime) || this.fluidTicks.moonrise$isDirty(gameTime) || super.isUnsaved();
    }
    
    @Override
    public boolean tryMarkSaved() {
        if (!this.isUnsaved()) {
            return false;
        }
        this.blockTicks.moonrise$clearDirty();
        this.fluidTicks.moonrise$clearDirty();
        super.tryMarkSaved();
        return true;
    }
    
    public boolean isEmpty() {
        return false;
    }
    
    public void replaceWithPacketData(final FriendlyByteBuf buffer, final Map<Heightmap.Types, long[]> heightmaps, final Consumer<ClientboundLevelChunkPacketData.BlockEntityTagOutput> outputTagConsumer) {
        this.clearAllBlockEntities();
        for (final LevelChunkSection levelChunkSection : super.sections) {
            levelChunkSection.read(buffer);
        }
        heightmaps.forEach(this::setHeightmap);
        this.initializeLightSources();
        try (final ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(this.problemPath(), LevelChunk.LOGGER)) {
            outputTagConsumer.accept((pos, type, tag) -> {
                final BlockEntity blockEntity = this.getBlockEntity(pos, EntityCreationType.IMMEDIATE);
                if (blockEntity != null && tag != null && blockEntity.getType() == type) {
                    blockEntity.loadWithComponents(TagValueInput.create(scopedCollector.forChild(blockEntity.problemPath()), this.level.registryAccess(), tag));
                }
                return;
            });
        }
    }
    
    public void replaceBiomes(final FriendlyByteBuf buffer) {
        for (final LevelChunkSection levelChunkSection : super.sections) {
            levelChunkSection.readBiomes(buffer);
        }
    }
    
    public void setLoaded(final boolean loaded) {
        this.loaded = loaded;
    }
    
    public Level getLevel() {
        return this.level;
    }
    
    public Map<BlockPos, BlockEntity> getBlockEntities() {
        return super.blockEntities;
    }
    
    public void postProcessGeneration(final ServerLevel level) {
        final ChunkPos pos = this.getPos();
        for (int i = 0; i < super.postProcessing.length; ++i) {
            final ShortList list = super.postProcessing[i];
            if (list != null) {
                for (final Short _short : list) {
                    final BlockPos blockPos = ProtoChunk.unpackOffsetCoordinates(_short, this.getSectionYFromSectionIndex(i), pos);
                    final BlockState blockState = this.getBlockState(blockPos);
                    final FluidState fluidState = blockState.getFluidState();
                    if (!fluidState.isEmpty()) {
                        fluidState.tick(level, blockPos, blockState);
                    }
                    if (!(blockState.getBlock() instanceof LiquidBlock)) {
                        final BlockState blockState2 = Block.updateFromNeighbourShapes(blockState, level, blockPos);
                        if (blockState2 == blockState) {
                            continue;
                        }
                        level.setBlock(blockPos, blockState2, 276);
                    }
                }
                list.clear();
            }
        }
        try {
            for (final BlockPos blockPos2 : ImmutableList.copyOf((Collection<?>)super.pendingBlockEntities.keySet())) {
                this.getBlockEntity(blockPos2);
            }
        }
        catch (final Throwable t) {}
        super.pendingBlockEntities.clear();
        super.upgradeData.upgrade(this);
        this.postProcessingDone = true;
    }
    
    private BlockEntity promotePendingBlockEntity(final BlockPos pos, final CompoundTag tag) {
        final BlockState blockState = this.getBlockState(pos);
        BlockEntity blockEntity;
        if ("DUMMY".equals(tag.getStringOr("id", ""))) {
            if (blockState.hasBlockEntity()) {
                blockEntity = ((EntityBlock)blockState.getBlock()).newBlockEntity(pos, blockState);
            }
            else {
                blockEntity = null;
                LevelChunk.LOGGER.warn("Tried to load a DUMMY block entity @ {} but found not block entity block {} at location", pos, blockState);
            }
        }
        else {
            blockEntity = BlockEntity.loadStatic(pos, blockState, tag, this.level.registryAccess());
        }
        if (blockEntity != null) {
            blockEntity.setLevel(this.level);
            this.addAndRegisterBlockEntity(blockEntity);
        }
        else {
            LevelChunk.LOGGER.warn("Tried to load a block entity for block {} but failed at location {}", blockState, pos);
        }
        return blockEntity;
    }
    
    public void unpackTicks(final long pos) {
        this.blockTicks.unpack(pos);
        this.fluidTicks.unpack(pos);
    }
    
    public void registerTickContainerInLevel(final ServerLevel level) {
        level.getBlockTicks().addContainer(super.chunkPos, this.blockTicks);
        level.getFluidTicks().addContainer(super.chunkPos, this.fluidTicks);
    }
    
    public void unregisterTickContainerFromLevel(final ServerLevel level) {
        level.getBlockTicks().removeContainer(super.chunkPos);
        level.getFluidTicks().removeContainer(super.chunkPos);
    }
    
    @Override
    public void registerDebugValues(final ServerLevel level, final Registration registrar) {
        if (!this.getAllStarts().isEmpty()) {
            registrar.register(DebugSubscriptions.STRUCTURES, () -> {
                final ArrayList<DebugStructureInfo> list = new ArrayList<DebugStructureInfo>();
                this.getAllStarts().values().iterator();
                final Iterator iterator;
                while (iterator.hasNext()) {
                    final StructureStart structureStart = iterator.next();
                    final BoundingBox boundingBox = structureStart.getBoundingBox();
                    final List<StructurePiece> pieces = structureStart.getPieces();
                    final ArrayList list2 = new ArrayList<DebugStructureInfo.Piece>(pieces.size());
                    for (int i = 0; i < pieces.size(); ++i) {
                        final boolean flag = i == 0;
                        list2.add(new DebugStructureInfo.Piece(pieces.get(i).getBoundingBox(), flag));
                    }
                    list.add(new DebugStructureInfo(boundingBox, (List<DebugStructureInfo.Piece>)list2));
                }
                return list;
            });
        }
        registrar.register(DebugSubscriptions.RAIDS, () -> level.getRaids().getRaidCentersInChunk(super.chunkPos));
    }
    
    @Override
    public ChunkStatus getPersistedStatus() {
        return ChunkStatus.FULL;
    }
    
    public FullChunkStatus getFullStatus() {
        return this.chunkFullStatus;
    }
    
    public void setFullStatus(final Supplier<FullChunkStatus> fullStatus) {
        this.fullStatus = fullStatus;
    }
    
    public void clearAllBlockEntities() {
        super.blockEntities.values().forEach(BlockEntity::setRemoved);
        super.blockEntities.clear();
        this.tickersInLevel.values().forEach(ticker -> ticker.rebind(LevelChunk.NULL_TICKER));
        this.tickersInLevel.clear();
    }
    
    public void registerAllBlockEntitiesAfterLevelLoad() {
        super.blockEntities.values().forEach(blockEntity -> {
            final ServerLevel patt0$temp = this.level;
            if (patt0$temp instanceof ServerLevel) {
                final ServerLevel serverLevel = patt0$temp;
                this.addGameEventListener(blockEntity, serverLevel);
            }
            this.level.onBlockEntityAdded(blockEntity);
            this.updateBlockEntityTicker(blockEntity);
        });
    }
    
    private <T extends BlockEntity> void addGameEventListener(final T blockEntity, final ServerLevel level) {
        final Block block = blockEntity.getBlockState().getBlock();
        if (block instanceof final EntityBlock entityBlock) {
            final GameEventListener listener = entityBlock.getListener(level, blockEntity);
            if (listener != null) {
                this.getListenerRegistry(SectionPos.blockToSectionCoord(blockEntity.getBlockPos().getY())).register(listener);
            }
        }
    }
    
    private <T extends BlockEntity> void updateBlockEntityTicker(final T blockEntity) {
        final BlockState blockState = blockEntity.getBlockState();
        final BlockEntityTicker<T> ticker = blockState.getTicker(this.level, blockEntity.getType());
        if (ticker == null) {
            this.removeBlockEntityTicker(blockEntity.getBlockPos());
        }
        else {
            this.tickersInLevel.compute(blockEntity.getBlockPos(), (pos, ticker1) -> {
                final TickingBlockEntity tickingBlockEntity = this.createTicker(blockEntity, ticker);
                if (ticker1 != null) {
                    ticker1.rebind(tickingBlockEntity);
                    return ticker1;
                }
                else if (this.isInLevel()) {
                    final RebindableTickingBlockEntityWrapper rebindableTickingBlockEntityWrapper = new RebindableTickingBlockEntityWrapper(tickingBlockEntity);
                    this.level.addBlockEntityTicker(rebindableTickingBlockEntityWrapper);
                    return rebindableTickingBlockEntityWrapper;
                }
                else {
                    return null;
                }
            });
        }
    }
    
    private <T extends BlockEntity> TickingBlockEntity createTicker(final T blockEntity, final BlockEntityTicker<T> ticker) {
        return new BoundTickingBlockEntity<Object>(blockEntity, ticker);
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        NULL_TICKER = new TickingBlockEntity() {
            @Override
            public void tick() {
            }
            
            @Override
            public boolean isRemoved() {
                return true;
            }
            
            @Override
            public BlockPos getPos() {
                return BlockPos.ZERO;
            }
            
            @Override
            public String getType() {
                return "<null>";
            }
        };
        AIR_BLOCKSTATE = Blocks.AIR.defaultBlockState();
        AIR_FLUIDSTATE = Fluids.EMPTY.defaultFluidState();
        VOID_AIR_BLOCKSTATE = Blocks.VOID_AIR.defaultBlockState();
        DEFAULT_BLOCK_STATE = Blocks.AIR.defaultBlockState();
    }
    
    class BoundTickingBlockEntity<T extends BlockEntity> implements TickingBlockEntity
    {
        private final T blockEntity;
        private final BlockEntityTicker<T> ticker;
        private boolean loggedInvalidBlockState;
        private final BlockPos cachedPos;
        private final int posX;
        private final int posZ;
        private static final byte STATE_INITIALIZED = 1;
        private static final byte STATE_OUTSIDE = 2;
        private static final byte STATE_INSIDE = 4;
        private byte worldBorderState;
        private long lastBorderIdentifier;
        
        private boolean isInsideWorldBorder() {
            final WorldBorder worldBorder = LevelChunk.this.level.getWorldBorder();
            if (worldBorder.extent.isMoving()) {
                return worldBorder.isWithinBounds(this.posX, this.posZ);
            }
            final long currentId = worldBorder.extent.getIdentifier();
            if (currentId != this.lastBorderIdentifier) {
                this.lastBorderIdentifier = currentId;
                this.recomputeWorldBorderCache(worldBorder);
            }
            final int worldBorderState = this.worldBorderState;
            if ((worldBorderState & 0x3) == 0x3 || (worldBorderState & 0x5) == 0x5) {
                return (worldBorderState & 0x4) != 0x0;
            }
            return worldBorder.isWithinBounds(this.posX, this.posZ);
        }
        
        private void recomputeWorldBorderCache(final WorldBorder worldBorder) {
            this.worldBorderState = 1;
            if (worldBorder.isWithinBounds(this.posX, this.posZ)) {
                this.worldBorderState |= 0x4;
            }
            else {
                this.worldBorderState |= 0x2;
            }
        }
        
        BoundTickingBlockEntity(final T blockEntity, final BlockEntityTicker<T> ticker) {
            this.worldBorderState = 0;
            this.lastBorderIdentifier = Long.MIN_VALUE;
            this.blockEntity = blockEntity;
            this.ticker = ticker;
            this.cachedPos = blockEntity.getBlockPos();
            this.posX = this.cachedPos.getX();
            this.posZ = this.cachedPos.getZ();
        }
        
        @Override
        public void tick() {
            final T entity = this.blockEntity;
            if (entity.hasLevel && LevelChunk.this.chunkFullStatus.isOrAfterBlockTicking && this.isInsideWorldBorder()) {
                try {
                    if (entity.isValid) {
                        this.ticker.tick(LevelChunk.this.level, this.cachedPos, LevelChunk.this.getBlockState(this.cachedPos), entity);
                        this.loggedInvalidBlockState = false;
                    }
                    else {
                        LevelChunk.this.removeBlockEntity(this.cachedPos);
                        if (!this.loggedInvalidBlockState) {
                            this.loggedInvalidBlockState = true;
                            LevelChunk.LOGGER.warn("Block entity {} @ {} state {} invalid for ticking:", LogUtils.defer((Supplier<Object>)this::getType), LogUtils.defer((Supplier<Object>)this::getPos), entity.getBlockState());
                        }
                    }
                }
                catch (final Throwable var5) {
                    final String msg = String.format("BlockEntity threw exception at %s:%s,%s,%s", LevelChunk.this.getLevel().getWorld().getName(), this.getPos().getX(), this.getPos().getY(), this.getPos().getZ());
                    MinecraftServer.LOGGER.error(msg, var5);
                    LevelChunk.this.level.getCraftServer().getPluginManager().callEvent(new ServerExceptionEvent(new ServerInternalException(msg, var5)));
                    LevelChunk.this.removeBlockEntity(this.getPos());
                }
            }
        }
        
        @Override
        public boolean isRemoved() {
            return this.blockEntity.isRemoved();
        }
        
        @Override
        public BlockPos getPos() {
            return this.cachedPos;
        }
        
        @Override
        public String getType() {
            return BlockEntityType.getKey(this.blockEntity.getType()).toString();
        }
        
        @Override
        public String toString() {
            return "Level ticker for " + this.getType() + "@" + String.valueOf(this.getPos());
        }
    }
    
    public enum EntityCreationType
    {
        IMMEDIATE, 
        QUEUED, 
        CHECK;
    }
    
    static class RebindableTickingBlockEntityWrapper implements TickingBlockEntity
    {
        private TickingBlockEntity ticker;
        private BlockPos cachedPos;
        private BlockEntity tickerReference;
        
        RebindableTickingBlockEntityWrapper(final TickingBlockEntity ticker) {
            this.tickerReference = null;
            this.ticker = ticker;
            this.cachedPos = ticker.getPos();
            if (ticker instanceof BoundTickingBlockEntity) {
                final BoundTickingBlockEntity<?> boundTicker = (BoundTickingBlockEntity<?>)ticker;
                this.tickerReference = (BlockEntity)boundTicker.blockEntity;
            }
        }
        
        void rebind(final TickingBlockEntity ticker) {
            this.ticker = ticker;
            this.cachedPos = ticker.getPos();
            Object blockEntity;
            if (ticker instanceof BoundTickingBlockEntity) {
                final BoundTickingBlockEntity<?> boundTicker = (BoundTickingBlockEntity<?>)ticker;
                blockEntity = boundTicker.blockEntity;
            }
            else {
                blockEntity = null;
            }
            this.tickerReference = (BlockEntity)blockEntity;
        }
        
        @Override
        public void tick() {
            this.ticker.tick();
        }
        
        @Override
        public boolean isRemoved() {
            return (this.tickerReference != null) ? this.tickerReference.isRemoved() : this.ticker.isRemoved();
        }
        
        @Override
        public BlockPos getPos() {
            return this.cachedPos;
        }
        
        @Override
        public String getType() {
            return this.ticker.getType();
        }
        
        @Override
        public String toString() {
            return String.valueOf(this.ticker) + " <wrapped>";
        }
    }
    
    @FunctionalInterface
    public interface PostLoadProcessor
    {
        void run(final LevelChunk p0);
    }
    
    @FunctionalInterface
    public interface UnsavedListener
    {
        void setUnsaved(final ChunkPos p0);
    }
}
