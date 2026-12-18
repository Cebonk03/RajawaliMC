// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.debug;

import net.minecraft.network.protocol.game.ClientboundDebugEventPacket;
import net.minecraft.network.protocol.game.ClientboundDebugEntityValuePacket;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundDebugBlockValuePacket;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.ChunkPos;
import java.util.function.Consumer;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.world.entity.Entity;
import java.util.Iterator;
import java.util.Collection;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.Set;
import java.util.Map;
import java.util.List;
import net.minecraft.server.level.ServerLevel;

public class LevelDebugSynchronizers
{
    private final ServerLevel level;
    private final List<TrackingDebugSynchronizer<?>> allSynchronizers;
    private final Map<DebugSubscription<?>, TrackingDebugSynchronizer.SourceSynchronizer<?>> sourceSynchronizers;
    private final TrackingDebugSynchronizer.PoiSynchronizer poiSynchronizer;
    private final TrackingDebugSynchronizer.VillageSectionSynchronizer villageSectionSynchronizer;
    private boolean sleeping;
    private Set<DebugSubscription<?>> enabledSubscriptions;
    
    public LevelDebugSynchronizers(final ServerLevel level) {
        this.allSynchronizers = new ArrayList<TrackingDebugSynchronizer<?>>();
        this.sourceSynchronizers = new HashMap<DebugSubscription<?>, TrackingDebugSynchronizer.SourceSynchronizer<?>>();
        this.poiSynchronizer = new TrackingDebugSynchronizer.PoiSynchronizer();
        this.villageSectionSynchronizer = new TrackingDebugSynchronizer.VillageSectionSynchronizer();
        this.sleeping = true;
        this.enabledSubscriptions = Set.of();
        this.level = level;
        for (final DebugSubscription<?> debugSubscription : BuiltInRegistries.DEBUG_SUBSCRIPTION) {
            if (debugSubscription.valueStreamCodec() != null) {
                this.sourceSynchronizers.put(debugSubscription, new TrackingDebugSynchronizer.SourceSynchronizer<Object>((DebugSubscription<Object>)debugSubscription));
            }
        }
        this.allSynchronizers.addAll(this.sourceSynchronizers.values());
        this.allSynchronizers.add(this.poiSynchronizer);
        this.allSynchronizers.add(this.villageSectionSynchronizer);
    }
    
    public void tick(final ServerDebugSubscribers subscribers) {
        this.enabledSubscriptions = subscribers.enabledSubscriptions();
        final boolean isEmpty = this.enabledSubscriptions.isEmpty();
        if (this.sleeping != isEmpty) {
            this.sleeping = isEmpty;
            if (isEmpty) {
                for (final TrackingDebugSynchronizer<?> trackingDebugSynchronizer : this.allSynchronizers) {
                    trackingDebugSynchronizer.clear();
                }
            }
            else {
                this.wakeUp();
            }
        }
        if (!this.sleeping) {
            for (final TrackingDebugSynchronizer<?> trackingDebugSynchronizer : this.allSynchronizers) {
                trackingDebugSynchronizer.tick(this.level);
            }
        }
    }
    
    private void wakeUp() {
        final ChunkMap chunkMap = this.level.getChunkSource().chunkMap;
        chunkMap.forEachReadyToSendChunk(this::registerChunk);
        for (final Entity entity : this.level.getAllEntities()) {
            if (chunkMap.isTrackedByAnyPlayer(entity)) {
                this.registerEntity(entity);
            }
        }
    }
    
     <T> TrackingDebugSynchronizer.SourceSynchronizer<T> getSourceSynchronizer(final DebugSubscription<T> subscription) {
        return (TrackingDebugSynchronizer.SourceSynchronizer)this.sourceSynchronizers.get(subscription);
    }
    
    public void registerChunk(final LevelChunk chunk) {
        if (!this.sleeping) {
            chunk.registerDebugValues(this.level, new DebugValueSource.Registration() {
                @Override
                public <T> void register(final DebugSubscription<T> subscription, final DebugValueSource.ValueGetter<T> getter) {
                    LevelDebugSynchronizers.this.getSourceSynchronizer(subscription).registerChunk(chunk.getPos(), getter);
                }
            });
            chunk.getBlockEntities().values().forEach(this::registerBlockEntity);
        }
    }
    
    public void dropChunk(final ChunkPos chunkPos) {
        if (!this.sleeping) {
            for (final TrackingDebugSynchronizer.SourceSynchronizer<?> sourceSynchronizer : this.sourceSynchronizers.values()) {
                sourceSynchronizer.dropChunk(chunkPos);
            }
        }
    }
    
    public void registerBlockEntity(final BlockEntity blockEntity) {
        if (!this.sleeping) {
            blockEntity.registerDebugValues(this.level, new DebugValueSource.Registration() {
                @Override
                public <T> void register(final DebugSubscription<T> subscription, final DebugValueSource.ValueGetter<T> getter) {
                    LevelDebugSynchronizers.this.getSourceSynchronizer(subscription).registerBlockEntity(blockEntity.getBlockPos(), getter);
                }
            });
        }
    }
    
    public void dropBlockEntity(final BlockPos pos) {
        if (!this.sleeping) {
            for (final TrackingDebugSynchronizer.SourceSynchronizer<?> sourceSynchronizer : this.sourceSynchronizers.values()) {
                sourceSynchronizer.dropBlockEntity(this.level, pos);
            }
        }
    }
    
    public void registerEntity(final Entity entity) {
        if (!this.sleeping) {
            entity.registerDebugValues(this.level, new DebugValueSource.Registration() {
                @Override
                public <T> void register(final DebugSubscription<T> subscription, final DebugValueSource.ValueGetter<T> getter) {
                    LevelDebugSynchronizers.this.getSourceSynchronizer(subscription).registerEntity(entity.getUUID(), getter);
                }
            });
        }
    }
    
    public void dropEntity(final Entity entity) {
        if (!this.sleeping) {
            for (final TrackingDebugSynchronizer.SourceSynchronizer<?> sourceSynchronizer : this.sourceSynchronizers.values()) {
                sourceSynchronizer.dropEntity(entity);
            }
        }
    }
    
    public void startTrackingChunk(final ServerPlayer player, final ChunkPos chunkPos) {
        if (!this.sleeping) {
            for (final TrackingDebugSynchronizer<?> trackingDebugSynchronizer : this.allSynchronizers) {
                trackingDebugSynchronizer.startTrackingChunk(player, chunkPos);
            }
        }
    }
    
    public void startTrackingEntity(final ServerPlayer player, final Entity entity) {
        if (!this.sleeping) {
            for (final TrackingDebugSynchronizer<?> trackingDebugSynchronizer : this.allSynchronizers) {
                trackingDebugSynchronizer.startTrackingEntity(player, entity);
            }
        }
    }
    
    public void registerPoi(final PoiRecord _record) {
        if (!this.sleeping) {
            this.poiSynchronizer.onPoiAdded(this.level, _record);
            this.villageSectionSynchronizer.onPoiAdded(this.level, _record);
        }
    }
    
    public void updatePoi(final BlockPos pos) {
        if (!this.sleeping) {
            this.poiSynchronizer.onPoiTicketCountChanged(this.level, pos);
        }
    }
    
    public void dropPoi(final BlockPos pos) {
        if (!this.sleeping) {
            this.poiSynchronizer.onPoiRemoved(this.level, pos);
            this.villageSectionSynchronizer.onPoiRemoved(this.level, pos);
        }
    }
    
    public boolean hasAnySubscriberFor(final DebugSubscription<?> subscription) {
        return this.enabledSubscriptions.contains(subscription);
    }
    
    public <T> void sendBlockValue(final BlockPos pos, final DebugSubscription<T> subscription, final T value) {
        if (this.hasAnySubscriberFor(subscription)) {
            this.broadcastToTracking(new ChunkPos(pos), subscription, new ClientboundDebugBlockValuePacket(pos, subscription.packUpdate(value)));
        }
    }
    
    public <T> void clearBlockValue(final BlockPos pos, final DebugSubscription<T> subscription) {
        if (this.hasAnySubscriberFor(subscription)) {
            this.broadcastToTracking(new ChunkPos(pos), subscription, new ClientboundDebugBlockValuePacket(pos, subscription.emptyUpdate()));
        }
    }
    
    public <T> void sendEntityValue(final Entity entity, final DebugSubscription<T> subscription, final T value) {
        if (this.hasAnySubscriberFor(subscription)) {
            this.broadcastToTracking(entity, subscription, new ClientboundDebugEntityValuePacket(entity.getId(), subscription.packUpdate(value)));
        }
    }
    
    public <T> void clearEntityValue(final Entity entity, final DebugSubscription<T> subscription) {
        if (this.hasAnySubscriberFor(subscription)) {
            this.broadcastToTracking(entity, subscription, new ClientboundDebugEntityValuePacket(entity.getId(), subscription.emptyUpdate()));
        }
    }
    
    public <T> void broadcastEventToTracking(final BlockPos pos, final DebugSubscription<T> subscription, final T value) {
        if (this.hasAnySubscriberFor(subscription)) {
            this.broadcastToTracking(new ChunkPos(pos), subscription, new ClientboundDebugEventPacket(subscription.packEvent(value)));
        }
    }
    
    private void broadcastToTracking(final ChunkPos chunkPos, final DebugSubscription<?> subscription, final Packet<? super ClientGamePacketListener> packet) {
        final ChunkMap chunkMap = this.level.getChunkSource().chunkMap;
        for (final ServerPlayer serverPlayer : chunkMap.getPlayers(chunkPos, false)) {
            if (serverPlayer.debugSubscriptions().contains(subscription)) {
                serverPlayer.connection.send(packet);
            }
        }
    }
    
    private void broadcastToTracking(final Entity entity, final DebugSubscription<?> subscription, final Packet<? super ClientGamePacketListener> packet) {
        final ChunkMap chunkMap = this.level.getChunkSource().chunkMap;
        chunkMap.sendToTrackingPlayersFiltered(entity, packet, serverPlayer -> serverPlayer.debugSubscriptions().contains(subscription));
    }
}
