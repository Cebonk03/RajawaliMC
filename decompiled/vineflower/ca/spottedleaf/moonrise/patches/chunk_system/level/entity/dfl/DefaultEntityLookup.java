package ca.spottedleaf.moonrise.patches.chunk_system.level.entity.dfl;

import ca.spottedleaf.moonrise.common.util.WorldUtil;
import ca.spottedleaf.moonrise.patches.chunk_system.level.entity.ChunkEntitySlices;
import ca.spottedleaf.moonrise.patches.chunk_system.level.entity.EntityLookup;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.LevelCallback;

public final class DefaultEntityLookup extends EntityLookup {
   public DefaultEntityLookup(Level world) {
      super(world, new DefaultEntityLookup.DefaultLevelCallback());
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
      ChunkEntitySlices ret = new ChunkEntitySlices(
         super.world, chunkX, chunkZ, FullChunkStatus.FULL, null, WorldUtil.getMinSection(super.world), WorldUtil.getMaxSection(super.world)
      );
      this.addChunk(chunkX, chunkZ, ret);
      return ret;
   }

   @Override
   protected void onEmptySlices(int chunkX, int chunkZ) {
      this.removeChunk(chunkX, chunkZ);
   }

   @Override
   protected void entitySectionChangeCallback(
      Entity entity, int oldSectionX, int oldSectionY, int oldSectionZ, int newSectionX, int newSectionY, int newSectionZ
   ) {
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

   protected static final class DefaultLevelCallback implements LevelCallback<Entity> {
      public void onCreated(Entity entity) {
      }

      public void onDestroyed(Entity entity) {
      }

      public void onTickingStart(Entity entity) {
      }

      public void onTickingEnd(Entity entity) {
      }

      public void onTrackingStart(Entity entity) {
      }

      public void onTrackingEnd(Entity entity) {
      }

      public void onSectionChange(Entity entity) {
      }
   }
}
