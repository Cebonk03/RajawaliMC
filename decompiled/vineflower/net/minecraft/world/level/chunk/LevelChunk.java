package net.minecraft.world.level.chunk;

import ca.spottedleaf.moonrise.common.util.TickThread;
import ca.spottedleaf.moonrise.common.util.WorldUtil;
import ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkSystemLevelChunk;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder;
import ca.spottedleaf.moonrise.patches.getblock.GetBlockChunk;
import ca.spottedleaf.moonrise.patches.starlight.chunk.StarlightChunk;
import com.destroystokyo.paper.event.server.ServerExceptionEvent;
import com.destroystokyo.paper.exception.ServerInternalException;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Maps;
import com.mojang.logging.LogUtils;
import com.universeprojects.config.UniverseConfig;
import com.universeprojects.util.CombinedHeightmapUpdate;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.shorts.ShortList;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundLevelChunkPacketData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.RandomSource;
import net.minecraft.util.debug.DebugStructureInfo;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.util.debug.DebugValueSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.TickingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.gameevent.EuclideanGameEventListenerRegistry;
import net.minecraft.world.level.gameevent.GameEventListener;
import net.minecraft.world.level.gameevent.GameEventListenerRegistry;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.blending.BlendingData;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.lighting.LightEngine;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.ticks.LevelChunkTicks;
import net.minecraft.world.ticks.TickContainerAccess;
import org.bukkit.Chunk;
import org.bukkit.Server;
import org.bukkit.World;
import org.bukkit.craftbukkit.CraftChunk;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.event.world.ChunkPopulateEvent;
import org.bukkit.event.world.ChunkUnloadEvent;
import org.bukkit.generator.BlockPopulator;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

public class LevelChunk extends ChunkAccess implements DebugValueSource, ChunkSystemLevelChunk, StarlightChunk, GetBlockChunk {
   static final Logger LOGGER = LogUtils.getLogger();
   private static final TickingBlockEntity NULL_TICKER = new TickingBlockEntity() {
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
   private final Map<BlockPos, LevelChunk.RebindableTickingBlockEntityWrapper> tickersInLevel = UniverseConfig.optimiseBlockEntities
      ? new Object2ObjectOpenHashMap<>()
      : Maps.newHashMap();
   public boolean loaded;
   public final ServerLevel level;
   private @Nullable Supplier<FullChunkStatus> fullStatus;
   private LevelChunk.@Nullable PostLoadProcessor postLoad;
   private final GameEventListenerRegistry[] gameEventListenerRegistrySections;
   private static final int GAME_EVENT_DISPATCHER_RADIUS = 2;
   private final LevelChunkTicks<Block> blockTicks;
   private final LevelChunkTicks<Fluid> fluidTicks;
   private LevelChunk.UnsavedListener unsavedListener = chunkPos -> {};
   public boolean mustNotSave;
   public boolean needsDecoration;
   boolean loadedTicketLevel;
   private boolean postProcessingDone;
   private NewChunkHolder chunkAndHolder;
   private static final BlockState AIR_BLOCKSTATE = Blocks.AIR.defaultBlockState();
   private static final FluidState AIR_FLUIDSTATE = Fluids.EMPTY.defaultFluidState();
   private static final BlockState VOID_AIR_BLOCKSTATE = Blocks.VOID_AIR.defaultBlockState();
   private final int minSection;
   private final int maxSection;
   private final boolean debug;
   private final BlockState defaultBlockState;
   private int lightningTick;
   private static final BlockState DEFAULT_BLOCK_STATE = Blocks.AIR.defaultBlockState();
   public FullChunkStatus chunkFullStatus = FullChunkStatus.FULL;

   private static int getGameEventSectionIndex(int sectionIndex) {
      return sectionIndex + 2;
   }

   private static int getGameEventSectionLength(int sectionCount) {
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
   public final void moonrise$setChunkHolder(NewChunkHolder holder) {
      this.chunkAndHolder = holder;
   }

   @Override
   public final BlockState moonrise$getBlock(int x, int y, int z) {
      return this.getBlockStateFinal(x, y, z);
   }

   public final boolean shouldDoLightning(RandomSource random) {
      if (this.lightningTick-- <= 0) {
         this.lightningTick = random.nextInt(this.level.spigotConfig.thunderChance) << 1;
         return true;
      } else {
         return false;
      }
   }

   public LevelChunk(Level level, ChunkPos pos) {
      this(level, pos, UpgradeData.EMPTY, new LevelChunkTicks<>(), new LevelChunkTicks<>(), 0L, null, null, null);
   }

   public LevelChunk(
      Level level,
      ChunkPos pos,
      UpgradeData data,
      LevelChunkTicks<Block> blockTicks,
      LevelChunkTicks<Fluid> fluidTicks,
      long inhabitedTime,
      LevelChunkSection @Nullable [] sections,
      LevelChunk.@Nullable PostLoadProcessor postLoad,
      @Nullable BlendingData blendingData
   ) {
      super(pos, data, level, PalettedContainerFactory.create(MinecraftServer.getServer().registryAccess()), inhabitedTime, sections, blendingData);
      this.level = (ServerLevel)level;
      this.gameEventListenerRegistrySections = new GameEventListenerRegistry[getGameEventSectionLength(this.getSectionsCount())];

      for (Heightmap.Types types : Heightmap.Types.values()) {
         if (ChunkStatus.FULL.heightmapsAfter().contains(types)) {
            super.heightmaps.put(types, new Heightmap(this, types));
         }
      }

      this.postLoad = postLoad;
      this.blockTicks = blockTicks;
      this.fluidTicks = fluidTicks;
      this.minSection = WorldUtil.getMinSection(level);
      this.maxSection = WorldUtil.getMaxSection(level);
      boolean empty = this instanceof EmptyLevelChunk;
      this.debug = !empty && this.level.isDebug();
      this.defaultBlockState = empty ? VOID_AIR_BLOCKSTATE : AIR_BLOCKSTATE;
      this.lightningTick = level.simpleRandom.nextInt(100000) << 1;
   }

   public LevelChunk(ServerLevel level, ProtoChunk chunk, LevelChunk.@Nullable PostLoadProcessor postLoad) {
      this(
         level,
         chunk.getPos(),
         chunk.getUpgradeData(),
         chunk.unpackBlockTicks(),
         chunk.unpackFluidTicks(),
         chunk.getInhabitedTime(),
         chunk.getSections(),
         postLoad,
         chunk.getBlendingData()
      );
      if (!Collections.disjoint(chunk.pendingBlockEntities.keySet(), chunk.blockEntities.keySet())) {
         LOGGER.error("Chunk at {} contains duplicated block entities", chunk.getPos());
      }

      for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
         this.setBlockEntity(blockEntity);
      }

      super.pendingBlockEntities.putAll(chunk.getBlockEntityNbts());

      for (int i = 0; i < chunk.getPostProcessing().length; i++) {
         super.postProcessing[i] = chunk.getPostProcessing()[i];
      }

      this.setAllStarts(chunk.getAllStarts());
      this.setAllReferences(chunk.getAllReferences());

      for (Entry<Heightmap.Types, Heightmap> entry : chunk.getHeightmaps()) {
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

   public void setUnsavedListener(LevelChunk.UnsavedListener unsavedListener) {
      this.unsavedListener = unsavedListener;
      if (this.isUnsaved()) {
         unsavedListener.setUnsaved(super.chunkPos);
      }
   }

   @Override
   public long getInhabitedTime() {
      return this.level.fixedChunkInhabitedTime < 0L ? super.getInhabitedTime() : this.level.fixedChunkInhabitedTime;
   }

   @Override
   public void markUnsaved() {
      boolean isUnsaved = this.isUnsaved();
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
   public ChunkAccess.PackedTicks getTicksForSerialization(long gameTime) {
      return new ChunkAccess.PackedTicks(this.blockTicks.pack(gameTime), this.fluidTicks.pack(gameTime));
   }

   @Override
   public GameEventListenerRegistry getListenerRegistry(int sectionY) {
      if (this.level instanceof ServerLevel serverLevel) {
         int sectionIndex = getGameEventSectionIndex(this.getSectionIndexFromSectionY(sectionY));
         if (sectionIndex >= 0 && sectionIndex < this.gameEventListenerRegistrySections.length) {
            GameEventListenerRegistry dispatcher = this.gameEventListenerRegistrySections[sectionIndex];
            if (dispatcher == null) {
               dispatcher = this.gameEventListenerRegistrySections[sectionIndex] = new EuclideanGameEventListenerRegistry(
                  serverLevel, sectionY, this::removeGameEventListenerRegistry
               );
            }

            return dispatcher;
         } else {
            return GameEventListenerRegistry.NOOP;
         }
      } else {
         return super.getListenerRegistry(sectionY);
      }
   }

   @Override
   public BlockState getBlockState(int x, int y, int z) {
      return this.getBlockStateFinal(x, y, z);
   }

   public final BlockState getBlockStateFinal(int x, int y, int z) {
      int sectionIndex = (y >> 4) - this.minSection;
      if ((sectionIndex | super.sectionsLen - sectionIndex - 1) >= 0) {
         LevelChunkSection section = super.sections[sectionIndex];
         if (section.nonEmptyBlockCount != 0) {
            return section.states.get((y & 15) << 8 | (z & 15) << 4 | x & 15);
         }
      }

      return DEFAULT_BLOCK_STATE;
   }

   @Override
   public BlockState getBlockState(BlockPos pos) {
      return this.getBlockStateFinal(pos.getX(), pos.getY(), pos.getZ());
   }

   @Override
   public final FluidState getFluidIfLoaded(BlockPos pos) {
      return this.getFluidState(pos);
   }

   @Override
   public final BlockState getBlockStateIfLoaded(BlockPos pos) {
      return this.getBlockState(pos);
   }

   @Override
   public FluidState getFluidState(BlockPos pos) {
      return this.getFluidState(pos.getX(), pos.getY(), pos.getZ());
   }

   @Override
   public FluidState getFluidState(int x, int y, int z) {
      int sectionIndex = (y >> 4) - this.minSection;
      if ((sectionIndex | super.sectionsLen - sectionIndex - 1) >= 0) {
         LevelChunkSection section = super.sections[sectionIndex];
         if (section.nonEmptyBlockCount != 0) {
            return section.states.get((y & 15) << 8 | (z & 15) << 4 | x & 15).getFluidState();
         }
      }

      return AIR_FLUIDSTATE;
   }

   @Override
   public @Nullable BlockState setBlockState(BlockPos pos, BlockState state, @Block.UpdateFlags int flags) {
      if (UniverseConfig.enableParallelWorldTicking) {
         TickThread.ensureTickThread(this.level, pos, "Updating block asynchronously");
      }

      int y = pos.getY();
      LevelChunkSection section = this.getSection(this.getSectionIndex(y));
      boolean hasOnlyAir = section.hasOnlyAir();
      if (hasOnlyAir && state.isAir()) {
         return null;
      }

      int i = pos.getX() & 15;
      int i1 = y & 15;
      int i2 = pos.getZ() & 15;
      BlockState blockState = section.setBlockState(i, i1, i2, state);
      if (blockState == state) {
         return null;
      }

      Block block = state.getBlock();
      CombinedHeightmapUpdate.updateHeightmaps(
         super.heightmaps.get(Heightmap.Types.MOTION_BLOCKING),
         super.heightmaps.get(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES),
         super.heightmaps.get(Heightmap.Types.OCEAN_FLOOR),
         super.heightmaps.get(Heightmap.Types.WORLD_SURFACE),
         this,
         i,
         y,
         i2,
         state
      );
      boolean hasOnlyAir1 = section.hasOnlyAir();
      if (hasOnlyAir != hasOnlyAir1) {
         this.level.getChunkSource().getLightEngine().updateSectionStatus(pos, hasOnlyAir1);
         this.level.getChunkSource().onSectionEmptinessChanged(super.chunkPos.x, SectionPos.blockToSectionCoord(y), super.chunkPos.z, hasOnlyAir1);
      }

      if (!UniverseConfig.disableBlockLightUpdates && LightEngine.hasDifferentLightProperties(blockState, state)) {
         this.level.getChunkSource().getLightEngine().checkBlock(pos);
      }

      boolean flag = !blockState.is(block);
      boolean flag1 = (flags & 64) != 0;
      boolean flag2 = (flags & 256) == 0;
      if (flag && blockState.hasBlockEntity() && !state.shouldChangedStateKeepBlockEntity(blockState)) {
         if (!this.level.isClientSide() && flag2) {
            BlockEntity blockEntity = this.level.getBlockEntity(pos);
            if (blockEntity != null) {
               blockEntity.preRemoveSideEffects(pos, blockState);
            }
         }

         this.removeBlockEntity(pos);
      }

      if ((flag || block instanceof BaseRailBlock) && this.level instanceof ServerLevel serverLevel && ((flags & 1) != 0 || flag1)) {
         blockState.affectNeighborsAfterRemoval(serverLevel, pos, flag1);
      }

      if (!section.getBlockState(i, i1, i2).is(block)) {
         return null;
      }

      if (!this.level.isClientSide() && (flags & 512) == 0 && (!this.level.captureBlockStates || block instanceof BaseEntityBlock)) {
         state.onPlace(this.level, pos, blockState, flag1);
      }

      if (state.hasBlockEntity()) {
         BlockEntity blockEntity = this.getBlockEntity(pos, LevelChunk.EntityCreationType.CHECK);
         if (blockEntity != null && !blockEntity.isValidBlockState(state)) {
            LOGGER.warn(
               "Found mismatched block entity @ {}: type = {}, state = {}", pos, blockEntity.getType().builtInRegistryHolder().key().identifier(), state
            );
            this.removeBlockEntity(pos);
            blockEntity = null;
         }

         if (blockEntity == null) {
            blockEntity = ((EntityBlock)block).newBlockEntity(pos, state);
            if (blockEntity != null) {
               this.addAndRegisterBlockEntity(blockEntity);
            }
         } else {
            blockEntity.setBlockState(state);
            this.updateBlockEntityTicker(blockEntity);
         }
      }

      this.markUnsaved();
      return blockState;
   }

   @Deprecated
   @Override
   public void addEntity(Entity entity) {
   }

   private @Nullable BlockEntity createBlockEntity(BlockPos pos) {
      BlockState blockState = this.getBlockState(pos);
      return !blockState.hasBlockEntity() ? null : ((EntityBlock)blockState.getBlock()).newBlockEntity(pos, blockState);
   }

   @Override
   public @Nullable BlockEntity getBlockEntity(BlockPos pos) {
      return this.getBlockEntity(pos, LevelChunk.EntityCreationType.CHECK);
   }

   public @Nullable BlockEntity getBlockEntity(BlockPos pos, LevelChunk.EntityCreationType creationType) {
      BlockEntity blockEntity = this.level.capturedTileEntities.isEmpty() ? null : this.level.capturedTileEntities.get(pos);
      if (blockEntity == null) {
         blockEntity = super.blockEntities.get(pos);
      }

      if (blockEntity == null) {
         CompoundTag compoundTag = super.pendingBlockEntities.remove(pos);
         if (compoundTag != null) {
            BlockEntity blockEntity1 = this.promotePendingBlockEntity(pos, compoundTag);
            if (blockEntity1 != null) {
               return blockEntity1;
            }
         }
      }

      if (blockEntity == null) {
         if (creationType == LevelChunk.EntityCreationType.IMMEDIATE) {
            blockEntity = this.createBlockEntity(pos);
            if (blockEntity != null) {
               this.addAndRegisterBlockEntity(blockEntity);
            }
         }
      } else if (blockEntity.isRemoved()) {
         super.blockEntities.remove(pos);
         return null;
      }

      return blockEntity;
   }

   public void addAndRegisterBlockEntity(BlockEntity blockEntity) {
      this.setBlockEntity(blockEntity);
      if (this.isInLevel()) {
         if (this.level instanceof ServerLevel serverLevel) {
            this.addGameEventListener(blockEntity, serverLevel);
         }

         this.level.onBlockEntityAdded(blockEntity);
         this.updateBlockEntityTicker(blockEntity);
      }
   }

   private boolean isInLevel() {
      return this.loaded || this.level.isClientSide();
   }

   boolean isTicking(BlockPos pos) {
      return this.level.getWorldBorder().isWithinBounds(pos)
         && !(
            this.level instanceof ServerLevel serverLevel
               && (!this.getFullStatus().isOrAfter(FullChunkStatus.BLOCK_TICKING) || !serverLevel.areEntitiesLoaded(ChunkPos.asLong(pos)))
         );
   }

   @Override
   public void setBlockEntity(BlockEntity blockEntity) {
      BlockPos blockPos = blockEntity.getBlockPos();
      BlockState blockState = this.getBlockState(blockPos);
      if (!blockState.hasBlockEntity()) {
         ServerInternalException e = new ServerInternalException(
            "Trying to set block entity %s at position %s, but state %s does not allow it".formatted(blockEntity, blockPos, blockState)
         );
         e.printStackTrace();
         ServerInternalException.reportInternalException(e);
      } else {
         BlockState blockState1 = blockEntity.getBlockState();
         if (blockState != blockState1) {
            if (!blockEntity.getType().isValid(blockState)) {
               LOGGER.warn("Trying to set block entity {} at position {}, but state {} does not allow it", blockEntity, blockPos, blockState);
               return;
            }

            if (blockState.getBlock() != blockState1.getBlock()) {
               LOGGER.warn("Block state mismatch on block entity {} in position {}, {} != {}, updating", blockEntity, blockPos, blockState, blockState1);
            }

            blockEntity.setBlockState(blockState);
         }

         blockEntity.setLevel(this.level);
         blockEntity.clearRemoved();
         BlockEntity blockEntity1 = super.blockEntities.put(blockPos.immutable(), blockEntity);
         if (blockEntity1 != null && blockEntity1 != blockEntity) {
            blockEntity1.setRemoved();
         }
      }
   }

   @Override
   public @Nullable CompoundTag getBlockEntityNbtForSaving(BlockPos pos, HolderLookup.Provider registries) {
      BlockEntity blockEntity = this.getBlockEntity(pos);
      if (blockEntity != null && !blockEntity.isRemoved()) {
         CompoundTag compoundTag = blockEntity.saveWithFullMetadata(this.level.registryAccess());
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
   public void removeBlockEntity(BlockPos pos) {
      if (this.isInLevel()) {
         BlockEntity blockEntity = super.blockEntities.remove(pos);
         if (!super.pendingBlockEntities.isEmpty()) {
            super.pendingBlockEntities.remove(pos);
         }

         if (blockEntity != null) {
            if (this.level instanceof ServerLevel serverLevel) {
               this.removeGameEventListener(blockEntity, serverLevel);
               serverLevel.debugSynchronizers().dropBlockEntity(pos);
            }

            blockEntity.setRemoved();
         }
      }

      this.removeBlockEntityTicker(pos);
   }

   private <T extends BlockEntity> void removeGameEventListener(T blockEntity, ServerLevel level) {
      Block block = blockEntity.getBlockState().getBlock();
      if (block instanceof EntityBlock) {
         GameEventListener listener = ((EntityBlock)block).getListener(level, blockEntity);
         if (listener != null) {
            int sectionPosY = SectionPos.blockToSectionCoord(blockEntity.getBlockPos().getY());
            GameEventListenerRegistry listenerRegistry = this.getListenerRegistry(sectionPosY);
            listenerRegistry.unregister(listener);
         }
      }
   }

   private void removeGameEventListenerRegistry(int sectionY) {
      this.gameEventListenerRegistrySections[getGameEventSectionIndex(this.getSectionIndexFromSectionY(sectionY))] = null;
   }

   private void removeBlockEntityTicker(BlockPos pos) {
      LevelChunk.RebindableTickingBlockEntityWrapper rebindableTickingBlockEntityWrapper = this.tickersInLevel.remove(pos);
      if (rebindableTickingBlockEntityWrapper != null) {
         rebindableTickingBlockEntityWrapper.rebind(NULL_TICKER);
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
         LOGGER.error("Double calling chunk load!", new Throwable());
      }

      this.loadedTicketLevel = true;
      Server server = this.level.getCraftServer();
      if (server != null) {
         Chunk bukkitChunk = new CraftChunk(this);
         server.getPluginManager().callEvent(new ChunkLoadEvent(bukkitChunk, this.needsDecoration));
         CraftEventFactory.callEntitiesLoadEvent(
            this.level,
            super.chunkPos,
            this.level.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(super.locX, super.locZ).getEntityChunk().getAllEntities()
         );
         if (this.needsDecoration) {
            this.needsDecoration = false;
            Random random = new Random();
            random.setSeed(this.level.getSeed());
            long xRand = random.nextLong() / 2L * 2L + 1L;
            long zRand = random.nextLong() / 2L * 2L + 1L;
            random.setSeed(super.chunkPos.x * xRand + super.chunkPos.z * zRand ^ this.level.getSeed());
            World world = this.level.getWorld();
            if (world != null) {
               this.level.populating = true;

               try {
                  for (BlockPopulator populator : world.getPopulators()) {
                     populator.populate(world, random, bukkitChunk);
                  }
               } finally {
                  this.level.populating = false;
               }
            }

            server.getPluginManager().callEvent(new ChunkPopulateEvent(bukkitChunk));
         }
      }
   }

   public void unloadCallback() {
      if (!this.loadedTicketLevel) {
         LOGGER.error("Double calling chunk unload!", new Throwable());
      }

      Server server = this.level.getCraftServer();
      CraftEventFactory.callEntitiesUnloadEvent(
         this.level,
         super.chunkPos,
         this.level.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(super.locX, super.locZ).getEntityChunk().getAllEntities()
      );
      Chunk bukkitChunk = new CraftChunk(this);
      ChunkUnloadEvent unloadEvent = new ChunkUnloadEvent(bukkitChunk, true);
      server.getPluginManager().callEvent(unloadEvent);
      this.mustNotSave = !unloadEvent.isSaveChunk();
      this.loadedTicketLevel = false;
   }

   @Override
   public boolean isUnsaved() {
      long gameTime = this.level.getGameTime();
      return !this.blockTicks.moonrise$isDirty(gameTime) && !this.fluidTicks.moonrise$isDirty(gameTime) ? super.isUnsaved() : true;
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

   public void replaceWithPacketData(
      FriendlyByteBuf buffer, Map<Heightmap.Types, long[]> heightmaps, Consumer<ClientboundLevelChunkPacketData.BlockEntityTagOutput> outputTagConsumer
   ) {
      this.clearAllBlockEntities();

      for (LevelChunkSection levelChunkSection : super.sections) {
         levelChunkSection.read(buffer);
      }

      heightmaps.forEach(this::setHeightmap);
      this.initializeLightSources();

      try (ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(this.problemPath(), LOGGER)) {
         outputTagConsumer.accept((pos, type, tag) -> {
            BlockEntity blockEntity = this.getBlockEntity(pos, LevelChunk.EntityCreationType.IMMEDIATE);
            if (blockEntity != null && tag != null && blockEntity.getType() == type) {
               blockEntity.loadWithComponents(TagValueInput.create(scopedCollector.forChild(blockEntity.problemPath()), this.level.registryAccess(), tag));
            }
         });
      }
   }

   public void replaceBiomes(FriendlyByteBuf buffer) {
      for (LevelChunkSection levelChunkSection : super.sections) {
         levelChunkSection.readBiomes(buffer);
      }
   }

   public void setLoaded(boolean loaded) {
      this.loaded = loaded;
   }

   public Level getLevel() {
      return this.level;
   }

   public Map<BlockPos, BlockEntity> getBlockEntities() {
      return super.blockEntities;
   }

   public void postProcessGeneration(ServerLevel level) {
      ChunkPos pos = this.getPos();

      for (int i = 0; i < super.postProcessing.length; i++) {
         ShortList list = super.postProcessing[i];
         if (list != null) {
            for (Short _short : list) {
               BlockPos blockPos = ProtoChunk.unpackOffsetCoordinates(_short, this.getSectionYFromSectionIndex(i), pos);
               BlockState blockState = this.getBlockState(blockPos);
               FluidState fluidState = blockState.getFluidState();
               if (!fluidState.isEmpty()) {
                  fluidState.tick(level, blockPos, blockState);
               }

               if (!(blockState.getBlock() instanceof LiquidBlock)) {
                  BlockState blockState1 = Block.updateFromNeighbourShapes(blockState, level, blockPos);
                  if (blockState1 != blockState) {
                     level.setBlock(blockPos, blockState1, 276);
                  }
               }
            }

            list.clear();
         }
      }

      try {
         for (BlockPos blockPos1 : ImmutableList.copyOf(super.pendingBlockEntities.keySet())) {
            this.getBlockEntity(blockPos1);
         }
      } catch (Throwable var11) {
      }

      super.pendingBlockEntities.clear();
      super.upgradeData.upgrade(this);
      this.postProcessingDone = true;
   }

   private @Nullable BlockEntity promotePendingBlockEntity(BlockPos pos, CompoundTag tag) {
      BlockState blockState = this.getBlockState(pos);
      BlockEntity blockEntity;
      if ("DUMMY".equals(tag.getStringOr("id", ""))) {
         if (blockState.hasBlockEntity()) {
            blockEntity = ((EntityBlock)blockState.getBlock()).newBlockEntity(pos, blockState);
         } else {
            blockEntity = null;
            LOGGER.warn("Tried to load a DUMMY block entity @ {} but found not block entity block {} at location", pos, blockState);
         }
      } else {
         blockEntity = BlockEntity.loadStatic(pos, blockState, tag, this.level.registryAccess());
      }

      if (blockEntity != null) {
         blockEntity.setLevel(this.level);
         this.addAndRegisterBlockEntity(blockEntity);
      } else {
         LOGGER.warn("Tried to load a block entity for block {} but failed at location {}", blockState, pos);
      }

      return blockEntity;
   }

   public void unpackTicks(long pos) {
      this.blockTicks.unpack(pos);
      this.fluidTicks.unpack(pos);
   }

   public void registerTickContainerInLevel(ServerLevel level) {
      level.getBlockTicks().addContainer(super.chunkPos, this.blockTicks);
      level.getFluidTicks().addContainer(super.chunkPos, this.fluidTicks);
   }

   public void unregisterTickContainerFromLevel(ServerLevel level) {
      level.getBlockTicks().removeContainer(super.chunkPos);
      level.getFluidTicks().removeContainer(super.chunkPos);
   }

   @Override
   public void registerDebugValues(ServerLevel level, DebugValueSource.Registration registrar) {
      if (!this.getAllStarts().isEmpty()) {
         registrar.register(DebugSubscriptions.STRUCTURES, () -> {
            List<DebugStructureInfo> list = new ArrayList<>();

            for (StructureStart structureStart : this.getAllStarts().values()) {
               BoundingBox boundingBox = structureStart.getBoundingBox();
               List<StructurePiece> pieces = structureStart.getPieces();
               List<DebugStructureInfo.Piece> list1 = new ArrayList<>(pieces.size());

               for (int i = 0; i < pieces.size(); i++) {
                  boolean flag = i == 0;
                  list1.add(new DebugStructureInfo.Piece(pieces.get(i).getBoundingBox(), flag));
               }

               list.add(new DebugStructureInfo(boundingBox, list1));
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

   public void setFullStatus(Supplier<FullChunkStatus> fullStatus) {
      this.fullStatus = fullStatus;
   }

   public void clearAllBlockEntities() {
      super.blockEntities.values().forEach(BlockEntity::setRemoved);
      super.blockEntities.clear();
      this.tickersInLevel.values().forEach(ticker -> ticker.rebind(NULL_TICKER));
      this.tickersInLevel.clear();
   }

   public void registerAllBlockEntitiesAfterLevelLoad() {
      super.blockEntities.values().forEach(blockEntity -> {
         if (this.level instanceof ServerLevel serverLevel) {
            this.addGameEventListener(blockEntity, serverLevel);
         }

         this.level.onBlockEntityAdded(blockEntity);
         this.updateBlockEntityTicker(blockEntity);
      });
   }

   private <T extends BlockEntity> void addGameEventListener(T blockEntity, ServerLevel level) {
      Block block = blockEntity.getBlockState().getBlock();
      if (block instanceof EntityBlock) {
         GameEventListener listener = ((EntityBlock)block).getListener(level, blockEntity);
         if (listener != null) {
            this.getListenerRegistry(SectionPos.blockToSectionCoord(blockEntity.getBlockPos().getY())).register(listener);
         }
      }
   }

   private <T extends BlockEntity> void updateBlockEntityTicker(T blockEntity) {
      BlockState blockState = blockEntity.getBlockState();
      BlockEntityTicker<T> ticker = blockState.getTicker(this.level, (BlockEntityType<T>)blockEntity.getType());
      if (ticker == null) {
         this.removeBlockEntityTicker(blockEntity.getBlockPos());
      } else {
         this.tickersInLevel
            .compute(
               blockEntity.getBlockPos(),
               (pos, ticker1) -> {
                  TickingBlockEntity tickingBlockEntity = this.createTicker(blockEntity, ticker);
                  if (ticker1 != null) {
                     ticker1.rebind(tickingBlockEntity);
                     return (LevelChunk.RebindableTickingBlockEntityWrapper)ticker1;
                  } else if (this.isInLevel()) {
                     LevelChunk.RebindableTickingBlockEntityWrapper rebindableTickingBlockEntityWrapper = new LevelChunk.RebindableTickingBlockEntityWrapper(
                        tickingBlockEntity
                     );
                     this.level.addBlockEntityTicker(rebindableTickingBlockEntityWrapper);
                     return rebindableTickingBlockEntityWrapper;
                  } else {
                     return null;
                  }
               }
            );
      }
   }

   private <T extends BlockEntity> TickingBlockEntity createTicker(T blockEntity, BlockEntityTicker<T> ticker) {
      return new LevelChunk.BoundTickingBlockEntity<>(blockEntity, ticker);
   }

   class BoundTickingBlockEntity<T extends BlockEntity> implements TickingBlockEntity {
      private final T blockEntity;
      private final BlockEntityTicker<T> ticker;
      private boolean loggedInvalidBlockState;
      private final BlockPos cachedPos;
      private final int posX;
      private final int posZ;
      private static final byte STATE_INITIALIZED = 1;
      private static final byte STATE_OUTSIDE = 2;
      private static final byte STATE_INSIDE = 4;
      private byte worldBorderState = 0;
      private long lastBorderIdentifier = Long.MIN_VALUE;

      private boolean isInsideWorldBorder() {
         WorldBorder worldBorder = LevelChunk.this.level.getWorldBorder();
         if (worldBorder.extent.isMoving()) {
            return worldBorder.isWithinBounds(this.posX, this.posZ);
         }

         long currentId = worldBorder.extent.getIdentifier();
         if (currentId != this.lastBorderIdentifier) {
            this.lastBorderIdentifier = currentId;
            this.recomputeWorldBorderCache(worldBorder);
         }

         int worldBorderState = this.worldBorderState;
         return (worldBorderState & 3) != 3 && (worldBorderState & 5) != 5 ? worldBorder.isWithinBounds(this.posX, this.posZ) : (worldBorderState & 4) != 0;
      }

      private void recomputeWorldBorderCache(WorldBorder worldBorder) {
         this.worldBorderState = 1;
         if (worldBorder.isWithinBounds(this.posX, this.posZ)) {
            this.worldBorderState = (byte)(this.worldBorderState | 4);
         } else {
            this.worldBorderState = (byte)(this.worldBorderState | 2);
         }
      }

      BoundTickingBlockEntity(final T blockEntity, final BlockEntityTicker<T> ticker) {
         this.blockEntity = blockEntity;
         this.ticker = ticker;
         this.cachedPos = blockEntity.getBlockPos();
         this.posX = this.cachedPos.getX();
         this.posZ = this.cachedPos.getZ();
      }

      @Override
      public void tick() {
         T entity = this.blockEntity;
         if (entity.hasLevel && LevelChunk.this.chunkFullStatus.isOrAfterBlockTicking && this.isInsideWorldBorder()) {
            try {
               if (entity.isValid) {
                  this.ticker.tick(LevelChunk.this.level, this.cachedPos, LevelChunk.this.getBlockState(this.cachedPos), entity);
                  this.loggedInvalidBlockState = false;
               } else {
                  LevelChunk.this.removeBlockEntity(this.cachedPos);
                  if (!this.loggedInvalidBlockState) {
                     this.loggedInvalidBlockState = true;
                     LevelChunk.LOGGER
                        .warn(
                           "Block entity {} @ {} state {} invalid for ticking:",
                           LogUtils.defer(this::getType),
                           LogUtils.defer(this::getPos),
                           entity.getBlockState()
                        );
                  }
               }
            } catch (Throwable var5) {
               String msg = String.format(
                  "BlockEntity threw exception at %s:%s,%s,%s",
                  LevelChunk.this.getLevel().getWorld().getName(),
                  this.getPos().getX(),
                  this.getPos().getY(),
                  this.getPos().getZ()
               );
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
         return "Level ticker for " + this.getType() + "@" + this.getPos();
      }
   }

   public enum EntityCreationType {
      IMMEDIATE,
      QUEUED,
      CHECK;
   }

   @FunctionalInterface
   public interface PostLoadProcessor {
      void run(LevelChunk var1);
   }

   static class RebindableTickingBlockEntityWrapper implements TickingBlockEntity {
      private TickingBlockEntity ticker;
      private BlockPos cachedPos;
      private @Nullable BlockEntity tickerReference = null;

      RebindableTickingBlockEntityWrapper(TickingBlockEntity ticker) {
         this.ticker = ticker;
         this.cachedPos = ticker.getPos();
         if (ticker instanceof LevelChunk.BoundTickingBlockEntity<?> boundTicker) {
            this.tickerReference = boundTicker.blockEntity;
         }
      }

      void rebind(TickingBlockEntity ticker) {
         this.ticker = ticker;
         this.cachedPos = ticker.getPos();
         this.tickerReference = ticker instanceof LevelChunk.BoundTickingBlockEntity<?> boundTicker ? boundTicker.blockEntity : null;
      }

      @Override
      public void tick() {
         this.ticker.tick();
      }

      @Override
      public boolean isRemoved() {
         return this.tickerReference != null ? this.tickerReference.isRemoved() : this.ticker.isRemoved();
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
         return this.ticker + " <wrapped>";
      }
   }

   @FunctionalInterface
   public interface UnsavedListener {
      void setUnsaved(ChunkPos var1);
   }
}
