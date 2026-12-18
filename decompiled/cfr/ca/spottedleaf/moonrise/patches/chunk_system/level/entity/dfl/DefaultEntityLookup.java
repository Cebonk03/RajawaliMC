/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.moonrise.patches.chunk_system.level.entity.dfl;

import ca.spottedleaf.moonrise.common.util.WorldUtil;
import ca.spottedleaf.moonrise.patches.chunk_system.level.entity.ChunkEntitySlices;
import ca.spottedleaf.moonrise.patches.chunk_system.level.entity.EntityLookup;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.LevelCallback;

public final class DefaultEntityLookup
extends EntityLookup {
    private static transient /* synthetic */ String FPTsbbjsPG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public DefaultEntityLookup(Level world) {
        super(world, new DefaultLevelCallback());
    }

    @Override
    protected Boolean blockTicketUpdates() {
        return null;
    }

    @Override
    protected void setBlockTicketUpdates(Boolean value) {
    }

    @Override
    protected void checkThread(int chunkX, int chunkZ, String reason) {
    }

    @Override
    protected void checkThread(Entity entity, String reason) {
    }

    @Override
    protected ChunkEntitySlices createEntityChunk(int chunkX, int chunkZ, boolean transientChunk) {
        ChunkEntitySlices ret = new ChunkEntitySlices(this.world, chunkX, chunkZ, FullChunkStatus.FULL, null, WorldUtil.getMinSection(this.world), WorldUtil.getMaxSection(this.world));
        this.addChunk(chunkX, chunkZ, ret);
        return ret;
    }

    @Override
    protected void onEmptySlices(int chunkX, int chunkZ) {
        this.removeChunk(chunkX, chunkZ);
    }

    @Override
    protected void entitySectionChangeCallback(Entity entity, int oldSectionX, int oldSectionY, int oldSectionZ, int newSectionX, int newSectionY, int newSectionZ) {
    }

    @Override
    protected void addEntityCallback(Entity entity) {
    }

    @Override
    protected void removeEntityCallback(Entity entity) {
    }

    @Override
    protected void entityStartLoaded(Entity entity) {
    }

    @Override
    protected void entityEndLoaded(Entity entity) {
    }

    @Override
    protected void entityStartTicking(Entity entity) {
    }

    @Override
    protected void entityEndTicking(Entity entity) {
    }

    @Override
    protected boolean screenEntity(Entity entity, boolean fromDisk, boolean event) {
        return true;
    }

    protected static final class DefaultLevelCallback
    implements LevelCallback<Entity> {
        private static transient /* synthetic */ String jJGoWghoWU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        protected DefaultLevelCallback() {
        }

        @Override
        public void onCreated(Entity entity) {
        }

        @Override
        public void onDestroyed(Entity entity) {
        }

        @Override
        public void onTickingStart(Entity entity) {
        }

        @Override
        public void onTickingEnd(Entity entity) {
        }

        @Override
        public void onTrackingStart(Entity entity) {
        }

        @Override
        public void onTrackingEnd(Entity entity) {
        }

        @Override
        public void onSectionChange(Entity entity) {
        }
    }
}

