// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.chunk_system.level.entity.server;

import java.util.Comparator;
import ca.spottedleaf.moonrise.patches.chunk_system.ticket.ChunkSystemTicketType;
import ca.spottedleaf.moonrise.common.util.CoordinateUtils;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.server.level.ServerPlayer;
import ca.spottedleaf.moonrise.patches.chunk_system.level.entity.ChunkEntitySlices;
import ca.spottedleaf.moonrise.common.util.TickThread;
import ca.spottedleaf.moonrise.common.PlatformHooks;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.LevelCallback;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import net.minecraft.server.level.TicketType;
import ca.spottedleaf.moonrise.common.list.ReferenceList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import ca.spottedleaf.moonrise.patches.chunk_system.level.entity.EntityLookup;

public final class ServerEntityLookup extends EntityLookup
{
    private static final Entity[] EMPTY_ENTITY_ARRAY;
    private final ServerLevel serverWorld;
    public final ReferenceList<Entity> trackerEntities;
    private static final TicketType ENDER_PEARL_TICKER;
    private final Long2IntOpenHashMap enderPearlChunkCount;
    private final boolean keepEnderPearlsTicking;
    
    public ServerEntityLookup(final ServerLevel world, final LevelCallback<Entity> worldCallback) {
        super(world, worldCallback);
        this.trackerEntities = new ReferenceList<Entity>(ServerEntityLookup.EMPTY_ENTITY_ARRAY);
        this.enderPearlChunkCount = new Long2IntOpenHashMap();
        this.serverWorld = world;
        this.keepEnderPearlsTicking = PlatformHooks.get().addTicketForEnderPearls(world);
    }
    
    @Override
    protected Boolean blockTicketUpdates() {
        return false;
    }
    
    @Override
    protected void setBlockTicketUpdates(final Boolean value) {
    }
    
    @Override
    protected void checkThread(final int chunkX, final int chunkZ, final String reason) {
        TickThread.ensureTickThread(this.serverWorld, chunkX, chunkZ, reason);
    }
    
    @Override
    protected void checkThread(final Entity entity, final String reason) {
        TickThread.ensureTickThread(entity, reason);
    }
    
    @Override
    protected ChunkEntitySlices createEntityChunk(final int chunkX, final int chunkZ, final boolean transientChunk) {
        return this.serverWorld.moonrise$getChunkTaskScheduler().chunkHolderManager.getOrCreateEntityChunk(chunkX, chunkZ, transientChunk);
    }
    
    @Override
    protected void onEmptySlices(final int chunkX, final int chunkZ) {
    }
    
    @Override
    protected void entitySectionChangeCallback(final Entity entity, final int oldSectionX, final int oldSectionY, final int oldSectionZ, final int newSectionX, final int newSectionY, final int newSectionZ) {
        if (entity instanceof final ServerPlayer player) {
            this.serverWorld.moonrise$getNearbyPlayers().tickPlayer(player);
        }
        if (entity instanceof final ThrownEnderpearl enderpearl) {
            if (oldSectionX != newSectionX || oldSectionZ != newSectionZ) {
                this.removeEnderPearl(CoordinateUtils.getChunkKey(oldSectionX, oldSectionZ));
                this.addEnderPearl(CoordinateUtils.getChunkKey(newSectionX, newSectionZ));
            }
        }
        PlatformHooks.get().entityMove(entity, CoordinateUtils.getChunkSectionKey(oldSectionX, oldSectionY, oldSectionZ), CoordinateUtils.getChunkSectionKey(newSectionX, newSectionY, newSectionZ));
    }
    
    @Override
    protected void addEntityCallback(final Entity entity) {
        if (entity instanceof final ServerPlayer player) {
            this.serverWorld.moonrise$getNearbyPlayers().addPlayer(player);
        }
        if (entity instanceof final ThrownEnderpearl enderpearl) {
            this.addEnderPearl(CoordinateUtils.getChunkKey(enderpearl.chunkPosition()));
        }
        entity.registerScheduler();
    }
    
    @Override
    protected void removeEntityCallback(final Entity entity) {
        if (entity instanceof final ServerPlayer player) {
            this.serverWorld.moonrise$getNearbyPlayers().removePlayer(player);
        }
        if (entity instanceof final ThrownEnderpearl enderpearl) {
            this.removeEnderPearl(CoordinateUtils.getChunkKey(enderpearl.chunkPosition()));
        }
    }
    
    @Override
    protected void entityStartLoaded(final Entity entity) {
        this.trackerEntities.add(entity);
    }
    
    @Override
    protected void entityEndLoaded(final Entity entity) {
        this.trackerEntities.remove(entity);
    }
    
    @Override
    protected void entityStartTicking(final Entity entity) {
    }
    
    @Override
    protected void entityEndTicking(final Entity entity) {
    }
    
    @Override
    protected boolean screenEntity(final Entity entity, final boolean fromDisk, final boolean event) {
        return PlatformHooks.get().screenEntity(this.serverWorld, entity, fromDisk, event);
    }
    
    private void addEnderPearl(final long coordinate) {
        if (!this.keepEnderPearlsTicking) {
            return;
        }
        final int oldCount = this.enderPearlChunkCount.addTo(coordinate, 1);
        if (oldCount != 0) {
            return;
        }
        this.serverWorld.moonrise$getChunkTaskScheduler().chunkHolderManager.addTicketAtLevel(ServerEntityLookup.ENDER_PEARL_TICKER, coordinate, 31, (Object)null);
    }
    
    private void removeEnderPearl(final long coordinate) {
        if (!this.keepEnderPearlsTicking) {
            return;
        }
        final int oldCount = this.enderPearlChunkCount.addTo(coordinate, -1);
        if (oldCount != 1) {
            return;
        }
        this.enderPearlChunkCount.remove(coordinate);
        this.serverWorld.moonrise$getChunkTaskScheduler().chunkHolderManager.removeTicketAtLevel(ServerEntityLookup.ENDER_PEARL_TICKER, coordinate, 31, (Object)null);
    }
    
    static {
        EMPTY_ENTITY_ARRAY = new Entity[0];
        ENDER_PEARL_TICKER = ChunkSystemTicketType.create("chunk_system:ender_pearl_ticker", (Comparator<Object>)null, 0L, 14);
    }
}
