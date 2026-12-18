// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.debug;

import java.util.function.BiConsumer;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Unit;
import java.util.function.Predicate;
import net.minecraft.network.protocol.game.ClientboundDebugEntityValuePacket;
import java.util.Objects;
import net.minecraft.network.protocol.game.ClientboundDebugChunkValuePacket;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.network.protocol.game.ClientboundDebugBlockValuePacket;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.level.ChunkPos;
import java.util.Iterator;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.UUID;
import java.util.Set;

public abstract class TrackingDebugSynchronizer<T>
{
    protected final DebugSubscription<T> subscription;
    private final Set<UUID> subscribedPlayers;
    
    public TrackingDebugSynchronizer(final DebugSubscription<T> subscription) {
        this.subscribedPlayers = new ObjectOpenHashSet<UUID>();
        this.subscription = subscription;
    }
    
    public final void tick(final ServerLevel level) {
        for (final ServerPlayer serverPlayer : level.players()) {
            final boolean flag = this.subscribedPlayers.contains(serverPlayer.getUUID());
            final boolean flag2 = serverPlayer.debugSubscriptions().contains(this.subscription);
            if (flag2 != flag) {
                if (flag2) {
                    this.addSubscriber(serverPlayer);
                }
                else {
                    this.subscribedPlayers.remove(serverPlayer.getUUID());
                }
            }
        }
        this.subscribedPlayers.removeIf(uuid -> level.getPlayerByUUID(uuid) == null);
        if (!this.subscribedPlayers.isEmpty()) {
            this.pollAndSendUpdates(level);
        }
    }
    
    private void addSubscriber(final ServerPlayer player) {
        this.subscribedPlayers.add(player.getUUID());
        player.getChunkTrackingView().forEach(chunkPos -> {
            if (!player.connection.chunkSender.isPending(chunkPos.toLong())) {
                this.startTrackingChunk(player, chunkPos);
            }
            return;
        });
        player.level().getChunkSource().chunkMap.forEachEntityTrackedBy(player, entity -> this.startTrackingEntity(player, entity));
    }
    
    protected final void sendToPlayersTrackingChunk(final ServerLevel level, final ChunkPos chunkPos, final Packet<? super ClientGamePacketListener> packet) {
        final ChunkMap chunkMap = level.getChunkSource().chunkMap;
        for (final UUID uuid : this.subscribedPlayers) {
            final Player playerByUUID = level.getPlayerByUUID(uuid);
            if (playerByUUID instanceof final ServerPlayer serverPlayer) {
                if (!chunkMap.isChunkTracked(serverPlayer, chunkPos.x, chunkPos.z)) {
                    continue;
                }
                serverPlayer.connection.send(packet);
            }
        }
    }
    
    protected final void sendToPlayersTrackingEntity(final ServerLevel level, final Entity entity, final Packet<? super ClientGamePacketListener> packet) {
        final ChunkMap chunkMap = level.getChunkSource().chunkMap;
        chunkMap.sendToTrackingPlayersFiltered(entity, packet, serverPlayer -> this.subscribedPlayers.contains(serverPlayer.getUUID()));
    }
    
    public final void startTrackingChunk(final ServerPlayer player, final ChunkPos chunkPos) {
        if (this.subscribedPlayers.contains(player.getUUID())) {
            this.sendInitialChunk(player, chunkPos);
        }
    }
    
    public final void startTrackingEntity(final ServerPlayer player, final Entity entity) {
        if (this.subscribedPlayers.contains(player.getUUID())) {
            this.sendInitialEntity(player, entity);
        }
    }
    
    protected void clear() {
    }
    
    protected void pollAndSendUpdates(final ServerLevel level) {
    }
    
    protected void sendInitialChunk(final ServerPlayer player, final ChunkPos chunkPos) {
    }
    
    protected void sendInitialEntity(final ServerPlayer player, final Entity entity) {
    }
    
    public static class PoiSynchronizer extends TrackingDebugSynchronizer<DebugPoiInfo>
    {
        public PoiSynchronizer() {
            super(DebugSubscriptions.POIS);
        }
        
        @Override
        protected void sendInitialChunk(final ServerPlayer player, final ChunkPos chunkPos) {
            final ServerLevel serverLevel = player.level();
            final PoiManager poiManager = serverLevel.getPoiManager();
            poiManager.getInChunk(holder -> true, chunkPos, PoiManager.Occupancy.ANY).forEach(poiRecord -> {
                final ServerGamePacketListenerImpl connection = player.connection;
                new ClientboundDebugBlockValuePacket(poiRecord.getPos(), super.subscription.packUpdate(new DebugPoiInfo(poiRecord)));
                final ClientboundDebugBlockValuePacket packet;
                connection.send(packet);
            });
        }
        
        public void onPoiAdded(final ServerLevel level, final PoiRecord _record) {
            this.sendToPlayersTrackingChunk(level, new ChunkPos(_record.getPos()), new ClientboundDebugBlockValuePacket(_record.getPos(), super.subscription.packUpdate(new DebugPoiInfo(_record))));
        }
        
        public void onPoiRemoved(final ServerLevel level, final BlockPos pos) {
            this.sendToPlayersTrackingChunk(level, new ChunkPos(pos), new ClientboundDebugBlockValuePacket(pos, super.subscription.emptyUpdate()));
        }
        
        public void onPoiTicketCountChanged(final ServerLevel level, final BlockPos pos) {
            this.sendToPlayersTrackingChunk(level, new ChunkPos(pos), new ClientboundDebugBlockValuePacket(pos, super.subscription.packUpdate(level.getPoiManager().getDebugPoiInfo(pos))));
        }
    }
    
    public static class SourceSynchronizer<T> extends TrackingDebugSynchronizer<T>
    {
        private final Map<ChunkPos, ValueSource<T>> chunkSources;
        private final Map<BlockPos, ValueSource<T>> blockEntitySources;
        private final Map<UUID, ValueSource<T>> entitySources;
        
        public SourceSynchronizer(final DebugSubscription<T> subscription) {
            super(subscription);
            this.chunkSources = new HashMap<ChunkPos, ValueSource<T>>();
            this.blockEntitySources = new HashMap<BlockPos, ValueSource<T>>();
            this.entitySources = new HashMap<UUID, ValueSource<T>>();
        }
        
        @Override
        protected void clear() {
            this.chunkSources.clear();
            this.blockEntitySources.clear();
            this.entitySources.clear();
        }
        
        @Override
        protected void pollAndSendUpdates(final ServerLevel level) {
            for (final Map.Entry<ChunkPos, ValueSource<T>> entry : this.chunkSources.entrySet()) {
                final DebugSubscription.Update<T> update = entry.getValue().pollUpdate(super.subscription);
                if (update != null) {
                    final ChunkPos chunkPos = entry.getKey();
                    this.sendToPlayersTrackingChunk(level, chunkPos, new ClientboundDebugChunkValuePacket(chunkPos, update));
                }
            }
            for (final Map.Entry<BlockPos, ValueSource<T>> entryx : this.blockEntitySources.entrySet()) {
                final DebugSubscription.Update<T> update = entryx.getValue().pollUpdate(super.subscription);
                if (update != null) {
                    final BlockPos blockPos = entryx.getKey();
                    final ChunkPos chunkPos2 = new ChunkPos(blockPos);
                    this.sendToPlayersTrackingChunk(level, chunkPos2, new ClientboundDebugBlockValuePacket(blockPos, update));
                }
            }
            for (final Map.Entry<UUID, ValueSource<T>> entryxx : this.entitySources.entrySet()) {
                final DebugSubscription.Update<T> update = entryxx.getValue().pollUpdate(super.subscription);
                if (update != null) {
                    final Entity entity = Objects.requireNonNull(level.getEntity(entryxx.getKey()));
                    this.sendToPlayersTrackingEntity(level, entity, new ClientboundDebugEntityValuePacket(entity.getId(), update));
                }
            }
        }
        
        public void registerChunk(final ChunkPos chunkPos, final DebugValueSource.ValueGetter<T> getter) {
            this.chunkSources.put(chunkPos, new ValueSource<T>(getter));
        }
        
        public void registerBlockEntity(final BlockPos pos, final DebugValueSource.ValueGetter<T> getter) {
            this.blockEntitySources.put(pos, new ValueSource<T>(getter));
        }
        
        public void registerEntity(final UUID id, final DebugValueSource.ValueGetter<T> getter) {
            this.entitySources.put(id, new ValueSource<T>(getter));
        }
        
        public void dropChunk(final ChunkPos chunkPos) {
            this.chunkSources.remove(chunkPos);
            final Set<BlockPos> keySet = this.blockEntitySources.keySet();
            Objects.requireNonNull(chunkPos);
            keySet.removeIf(chunkPos::contains);
        }
        
        public void dropBlockEntity(final ServerLevel level, final BlockPos pos) {
            final ValueSource<T> valueSource = this.blockEntitySources.remove(pos);
            if (valueSource != null) {
                final ChunkPos chunkPos = new ChunkPos(pos);
                this.sendToPlayersTrackingChunk(level, chunkPos, new ClientboundDebugBlockValuePacket(pos, super.subscription.emptyUpdate()));
            }
        }
        
        public void dropEntity(final Entity entity) {
            this.entitySources.remove(entity.getUUID());
        }
        
        @Override
        protected void sendInitialChunk(final ServerPlayer player, final ChunkPos chunkPos) {
            final ValueSource<T> valueSource = this.chunkSources.get(chunkPos);
            if (valueSource != null && valueSource.lastSyncedValue != null) {
                player.connection.send(new ClientboundDebugChunkValuePacket(chunkPos, super.subscription.packUpdate(valueSource.lastSyncedValue)));
            }
            for (final Map.Entry<BlockPos, ValueSource<T>> entry : this.blockEntitySources.entrySet()) {
                final T object = (T)entry.getValue().lastSyncedValue;
                if (object != null) {
                    final BlockPos blockPos = entry.getKey();
                    if (!chunkPos.contains(blockPos)) {
                        continue;
                    }
                    player.connection.send(new ClientboundDebugBlockValuePacket(blockPos, super.subscription.packUpdate(object)));
                }
            }
        }
        
        @Override
        protected void sendInitialEntity(final ServerPlayer player, final Entity entity) {
            final ValueSource<T> valueSource = this.entitySources.get(entity.getUUID());
            if (valueSource != null && valueSource.lastSyncedValue != null) {
                player.connection.send(new ClientboundDebugEntityValuePacket(entity.getId(), super.subscription.packUpdate(valueSource.lastSyncedValue)));
            }
        }
    }
    
    static class ValueSource<T>
    {
        private final DebugValueSource.ValueGetter<T> getter;
        T lastSyncedValue;
        
        ValueSource(final DebugValueSource.ValueGetter<T> getter) {
            this.getter = getter;
        }
        
        public DebugSubscription.Update<T> pollUpdate(final DebugSubscription<T> subscription) {
            final T object = this.getter.get();
            if (!Objects.equals(object, this.lastSyncedValue)) {
                this.lastSyncedValue = object;
                return subscription.packUpdate(object);
            }
            return null;
        }
    }
    
    public static class VillageSectionSynchronizer extends TrackingDebugSynchronizer<Unit>
    {
        public VillageSectionSynchronizer() {
            super(DebugSubscriptions.VILLAGE_SECTIONS);
        }
        
        @Override
        protected void sendInitialChunk(final ServerPlayer player, final ChunkPos chunkPos) {
            final ServerLevel serverLevel = player.level();
            final PoiManager poiManager = serverLevel.getPoiManager();
            poiManager.getInChunk(holder -> true, chunkPos, PoiManager.Occupancy.ANY).forEach(poiRecord -> {
                final SectionPos sectionPos = SectionPos.of(poiRecord.getPos());
                forEachVillageSectionUpdate(serverLevel, sectionPos, (sectionPos1, _boolean) -> {
                    final BlockPos blockPos = sectionPos1.center();
                    final ServerGamePacketListenerImpl connection = player.connection;
                    new ClientboundDebugBlockValuePacket(blockPos, super.subscription.packUpdate(_boolean ? Unit.INSTANCE : null));
                    final ClientboundDebugBlockValuePacket packet;
                    connection.send(packet);
                });
            });
        }
        
        public void onPoiAdded(final ServerLevel level, final PoiRecord _record) {
            this.sendVillageSectionsPacket(level, _record.getPos());
        }
        
        public void onPoiRemoved(final ServerLevel level, final BlockPos pos) {
            this.sendVillageSectionsPacket(level, pos);
        }
        
        private void sendVillageSectionsPacket(final ServerLevel level, final BlockPos pos) {
            forEachVillageSectionUpdate(level, SectionPos.of(pos), (sectionPos, _boolean) -> {
                final BlockPos blockPos = sectionPos.center();
                if (_boolean) {
                    this.sendToPlayersTrackingChunk(level, new ChunkPos(blockPos), new ClientboundDebugBlockValuePacket(blockPos, super.subscription.packUpdate(Unit.INSTANCE)));
                }
                else {
                    this.sendToPlayersTrackingChunk(level, new ChunkPos(blockPos), new ClientboundDebugBlockValuePacket(blockPos, super.subscription.emptyUpdate()));
                }
            });
        }
        
        private static void forEachVillageSectionUpdate(final ServerLevel level, final SectionPos pos, final BiConsumer<SectionPos, Boolean> action) {
            for (int i = -1; i <= 1; ++i) {
                for (int i2 = -1; i2 <= 1; ++i2) {
                    for (int i3 = -1; i3 <= 1; ++i3) {
                        final SectionPos sectionPos = pos.offset(i2, i3, i);
                        if (level.isVillage(sectionPos.center())) {
                            action.accept(sectionPos, true);
                        }
                        else {
                            action.accept(sectionPos, false);
                        }
                    }
                }
            }
        }
    }
}
