// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.level;

import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.concurrent.Executor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundLightUpdatePacket;
import net.minecraft.world.level.LightLayer;
import net.minecraft.core.SectionPos;
import it.unimi.dsi.fastutil.shorts.ShortOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.ChunkPos;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkHolderManager;
import net.minecraft.world.level.chunk.ChunkAccess;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.level.Level;
import ca.spottedleaf.moonrise.common.util.WorldUtil;
import ca.spottedleaf.moonrise.common.list.ReferenceList;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder;
import net.minecraft.world.level.lighting.LevelLightEngine;
import java.util.BitSet;
import it.unimi.dsi.fastutil.shorts.ShortSet;
import net.minecraft.world.level.LevelHeightAccessor;
import java.util.concurrent.CompletableFuture;
import net.minecraft.world.level.chunk.LevelChunk;
import ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkSystemChunkHolder;

public class ChunkHolder extends GenerationChunkHolder implements ChunkSystemChunkHolder
{
    public static final ChunkResult<LevelChunk> UNLOADED_LEVEL_CHUNK;
    private static final CompletableFuture<ChunkResult<LevelChunk>> UNLOADED_LEVEL_CHUNK_FUTURE;
    private final LevelHeightAccessor levelHeightAccessor;
    private boolean hasChangedSections;
    private final ShortSet[] changedBlocksPerSection;
    private final BitSet blockChangedLightSectionFilter;
    private final BitSet skyChangedLightSectionFilter;
    private final LevelLightEngine lightEngine;
    public final PlayerProvider playerProvider;
    private NewChunkHolder newChunkHolder;
    private static final ServerPlayer[] EMPTY_PLAYER_ARRAY;
    private final ReferenceList<ServerPlayer> playersSentChunkTo;
    
    private ChunkMap getChunkMap() {
        return (ChunkMap)this.playerProvider;
    }
    
    @Override
    public final NewChunkHolder moonrise$getRealChunkHolder() {
        return this.newChunkHolder;
    }
    
    @Override
    public final void moonrise$setRealChunkHolder(final NewChunkHolder newChunkHolder) {
        this.newChunkHolder = newChunkHolder;
    }
    
    @Override
    public final void moonrise$addReceivedChunk(final ServerPlayer player) {
        if (!this.playersSentChunkTo.add(player)) {
            throw new IllegalStateException("Already sent chunk " + String.valueOf(super.pos) + " in world '" + WorldUtil.getWorldName(this.getChunkMap().level) + "' to player " + String.valueOf(player));
        }
    }
    
    @Override
    public final void moonrise$removeReceivedChunk(final ServerPlayer player) {
        if (!this.playersSentChunkTo.remove(player)) {
            throw new IllegalStateException("Already sent chunk " + String.valueOf(super.pos) + " in world '" + WorldUtil.getWorldName(this.getChunkMap().level) + "' to player " + String.valueOf(player));
        }
    }
    
    @Override
    public final boolean moonrise$hasChunkBeenSent() {
        return this.playersSentChunkTo.size() != 0;
    }
    
    @Override
    public final boolean moonrise$hasChunkBeenSent(final ServerPlayer to) {
        return this.playersSentChunkTo.contains(to);
    }
    
    @Override
    public final List<ServerPlayer> moonrise$getPlayers(final boolean onlyOnWatchDistanceEdge) {
        final List<ServerPlayer> ret = new ArrayList<ServerPlayer>();
        final ServerPlayer[] raw = this.playersSentChunkTo.getRawDataUnchecked();
        for (int i = 0, len = this.playersSentChunkTo.size(); i < len; ++i) {
            final ServerPlayer player = raw[i];
            if (!onlyOnWatchDistanceEdge || this.getChunkMap().level.moonrise$getPlayerChunkLoader().isChunkSent(player, super.pos.x, super.pos.z, onlyOnWatchDistanceEdge)) {
                ret.add(player);
            }
        }
        return ret;
    }
    
    @Override
    public final LevelChunk moonrise$getFullChunk() {
        if (this.newChunkHolder.isFullChunkReady()) {
            final ChunkAccess currentChunk = this.newChunkHolder.getCurrentChunk();
            if (currentChunk instanceof final LevelChunk levelChunk) {
                return levelChunk;
            }
        }
        return null;
    }
    
    private boolean isRadiusLoaded(final int radius) {
        final ChunkHolderManager manager = this.getChunkMap().level.moonrise$getChunkTaskScheduler().chunkHolderManager;
        final ChunkPos pos = super.pos;
        final int chunkX = pos.x;
        final int chunkZ = pos.z;
        for (int dz = -radius; dz <= radius; ++dz) {
            for (int dx = -radius; dx <= radius; ++dx) {
                if ((dx | dz) != 0x0) {
                    final NewChunkHolder holder = manager.getChunkHolder(dx + chunkX, dz + chunkZ);
                    if (holder == null || !holder.isFullChunkReady()) {
                        return false;
                    }
                }
            }
        }
        return true;
    }
    
    public ChunkHolder(final ChunkPos pos, final int ticketLevel, final LevelHeightAccessor levelHeightAccessor, final LevelLightEngine lightEngine, final LevelChangeListener onLevelChange, final PlayerProvider playerProvider) {
        super(pos);
        this.blockChangedLightSectionFilter = new BitSet();
        this.skyChangedLightSectionFilter = new BitSet();
        this.playersSentChunkTo = new ReferenceList<ServerPlayer>(ChunkHolder.EMPTY_PLAYER_ARRAY);
        this.levelHeightAccessor = levelHeightAccessor;
        this.lightEngine = lightEngine;
        this.playerProvider = playerProvider;
        this.setTicketLevel(ticketLevel);
        this.changedBlocksPerSection = new ShortSet[levelHeightAccessor.getSectionsCount()];
    }
    
    public LevelChunk getFullChunkNow() {
        if (!this.newChunkHolder.isFullChunkReady()) {
            return null;
        }
        return this.getFullChunkNowUnchecked();
    }
    
    public LevelChunk getFullChunkNowUnchecked() {
        return (LevelChunk)this.getChunkIfPresentUnchecked(ChunkStatus.FULL);
    }
    
    public CompletableFuture<ChunkResult<LevelChunk>> getTickingChunkFuture() {
        throw new UnsupportedOperationException();
    }
    
    public CompletableFuture<ChunkResult<LevelChunk>> getEntityTickingChunkFuture() {
        throw new UnsupportedOperationException();
    }
    
    public CompletableFuture<ChunkResult<LevelChunk>> getFullChunkFuture() {
        throw new UnsupportedOperationException();
    }
    
    public final LevelChunk getTickingChunk() {
        if (this.newChunkHolder.isTickingReady()) {
            final ChunkAccess currentChunk = this.newChunkHolder.getCurrentChunk();
            if (currentChunk instanceof final LevelChunk levelChunk) {
                return levelChunk;
            }
        }
        return null;
    }
    
    public LevelChunk getChunkToSend() {
        final LevelChunk ret = this.moonrise$getFullChunk();
        if (ret != null && this.isRadiusLoaded(1)) {
            return ret;
        }
        return null;
    }
    
    public CompletableFuture<?> getSendSyncFuture() {
        throw new UnsupportedOperationException();
    }
    
    public void addSendDependency(final CompletableFuture<?> dependency) {
        throw new UnsupportedOperationException();
    }
    
    public CompletableFuture<?> getSaveSyncFuture() {
        throw new UnsupportedOperationException();
    }
    
    public boolean isReadyForSaving() {
        throw new UnsupportedOperationException();
    }
    
    @Override
    protected void addSaveDependency(final CompletableFuture<?> dependency) {
        throw new UnsupportedOperationException();
    }
    
    public boolean blockChanged(final BlockPos pos) {
        final LevelChunk tickingChunk = (this.playersSentChunkTo.size() == 0) ? null : this.getChunkToSend();
        if (tickingChunk == null) {
            return false;
        }
        final boolean flag = this.hasChangedSections;
        final int sectionIndex = this.levelHeightAccessor.getSectionIndex(pos.getY());
        if (sectionIndex < 0 || sectionIndex >= this.changedBlocksPerSection.length) {
            return false;
        }
        ShortSet set = this.changedBlocksPerSection[sectionIndex];
        if (set == null) {
            this.hasChangedSections = true;
            set = (ShortSet)new ShortOpenHashSet();
            this.changedBlocksPerSection[sectionIndex] = set;
        }
        set.add(SectionPos.sectionRelativePos(pos));
        return !flag;
    }
    
    public boolean sectionLightChanged(final LightLayer lightLayer, final int y) {
        final ChunkAccess chunkIfPresent = this.getChunkIfPresent(ChunkStatus.INITIALIZE_LIGHT);
        if (chunkIfPresent == null) {
            return false;
        }
        chunkIfPresent.markUnsaved();
        final LevelChunk tickingChunk = (this.playersSentChunkTo.size() == 0) ? null : this.getChunkToSend();
        if (tickingChunk == null) {
            return false;
        }
        final int minLightSection = this.lightEngine.getMinLightSection();
        final int maxLightSection = this.lightEngine.getMaxLightSection();
        if (y < minLightSection || y > maxLightSection) {
            return false;
        }
        final BitSet bitSet = (lightLayer == LightLayer.SKY) ? this.skyChangedLightSectionFilter : this.blockChangedLightSectionFilter;
        final int i = y - minLightSection;
        if (!bitSet.get(i)) {
            bitSet.set(i);
            return true;
        }
        return false;
    }
    
    public boolean hasChangesToBroadcast() {
        return this.hasChangedSections || !this.skyChangedLightSectionFilter.isEmpty() || !this.blockChangedLightSectionFilter.isEmpty();
    }
    
    public void broadcastChanges(final LevelChunk chunk) {
        if (this.hasChangesToBroadcast()) {
            final Level level = chunk.getLevel();
            if (!this.skyChangedLightSectionFilter.isEmpty() || !this.blockChangedLightSectionFilter.isEmpty()) {
                final List<ServerPlayer> players = this.moonrise$getPlayers(true);
                if (!players.isEmpty()) {
                    final ClientboundLightUpdatePacket clientboundLightUpdatePacket = new ClientboundLightUpdatePacket(chunk.getPos(), this.lightEngine, this.skyChangedLightSectionFilter, this.blockChangedLightSectionFilter);
                    this.broadcast(players, clientboundLightUpdatePacket);
                }
                this.skyChangedLightSectionFilter.clear();
                this.blockChangedLightSectionFilter.clear();
            }
            if (this.hasChangedSections) {
                final List<ServerPlayer> players = this.moonrise$getPlayers(false);
                for (int i = 0; i < this.changedBlocksPerSection.length; ++i) {
                    final ShortSet set = this.changedBlocksPerSection[i];
                    if (set != null) {
                        this.changedBlocksPerSection[i] = null;
                        if (!players.isEmpty()) {
                            final int sectionYFromSectionIndex = this.levelHeightAccessor.getSectionYFromSectionIndex(i);
                            final SectionPos sectionPos = SectionPos.of(chunk.getPos(), sectionYFromSectionIndex);
                            if (set.size() == 1) {
                                final BlockPos blockPos = sectionPos.relativeToBlockPos(set.iterator().nextShort());
                                final BlockState blockState = level.getBlockState(blockPos);
                                this.broadcast(players, new ClientboundBlockUpdatePacket(blockPos, blockState));
                                this.broadcastBlockEntityIfNeeded(players, level, blockPos, blockState);
                            }
                            else {
                                final LevelChunkSection section = chunk.getSection(i);
                                final ClientboundSectionBlocksUpdatePacket clientboundSectionBlocksUpdatePacket = new ClientboundSectionBlocksUpdatePacket(sectionPos, set, section);
                                this.broadcast(players, clientboundSectionBlocksUpdatePacket);
                                clientboundSectionBlocksUpdatePacket.runUpdates((blockPos1, blockState1) -> this.broadcastBlockEntityIfNeeded(players, level, blockPos1, blockState1));
                            }
                        }
                    }
                }
                this.hasChangedSections = false;
            }
        }
    }
    
    private void broadcastBlockEntityIfNeeded(final List<ServerPlayer> players, final Level level, final BlockPos pos, final BlockState state) {
        if (state.hasBlockEntity()) {
            this.broadcastBlockEntity(players, level, pos);
        }
    }
    
    private void broadcastBlockEntity(final List<ServerPlayer> players, final Level level, final BlockPos pos) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity != null) {
            final Packet<?> updatePacket = blockEntity.getUpdatePacket();
            if (updatePacket != null) {
                this.broadcast(players, updatePacket);
            }
        }
    }
    
    private void broadcast(final List<ServerPlayer> players, final Packet<?> packet) {
        players.forEach(player -> player.connection.send(packet));
    }
    
    @Override
    public int getTicketLevel() {
        return this.newChunkHolder.getTicketLevel();
    }
    
    @Override
    public int getQueueLevel() {
        throw new UnsupportedOperationException();
    }
    
    private void setQueueLevel(final int queueLevel) {
        throw new UnsupportedOperationException();
    }
    
    public void setTicketLevel(final int level) {
    }
    
    private void scheduleFullChunkPromotion(final ChunkMap chunkMap, final CompletableFuture<ChunkResult<LevelChunk>> future, final Executor executor, final FullChunkStatus fullChunkStatus) {
        throw new UnsupportedOperationException();
    }
    
    private void demoteFullChunk(final ChunkMap chunkMap, final FullChunkStatus fullChunkStatus) {
        throw new UnsupportedOperationException();
    }
    
    protected void callEventIfUnloading(final ChunkMap chunkMap) {
        throw new UnsupportedOperationException();
    }
    
    protected void updateFutures(final ChunkMap chunkMap, final Executor executor) {
        throw new UnsupportedOperationException();
    }
    
    public boolean wasAccessibleSinceLastSave() {
        throw new UnsupportedOperationException();
    }
    
    public void refreshAccessibility() {
        throw new UnsupportedOperationException();
    }
    
    static {
        UNLOADED_LEVEL_CHUNK = ChunkResult.error("Unloaded level chunk");
        UNLOADED_LEVEL_CHUNK_FUTURE = CompletableFuture.completedFuture(ChunkHolder.UNLOADED_LEVEL_CHUNK);
        EMPTY_PLAYER_ARRAY = new ServerPlayer[0];
    }
    
    @FunctionalInterface
    public interface LevelChangeListener
    {
        void onLevelChange(final ChunkPos p0, final IntSupplier p1, final int p2, final IntConsumer p3);
    }
    
    public interface PlayerProvider
    {
        List<ServerPlayer> getPlayers(final ChunkPos p0, final boolean p1);
    }
}
