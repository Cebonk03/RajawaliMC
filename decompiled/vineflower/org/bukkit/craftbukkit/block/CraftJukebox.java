package org.bukkit.craftbukkit.block;

import net.minecraft.world.level.block.JukeboxBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Jukebox;
import org.bukkit.craftbukkit.inventory.CraftInventoryJukebox;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.craftbukkit.inventory.CraftItemType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.JukeboxInventory;

public class CraftJukebox extends CraftBlockEntityState<JukeboxBlockEntity> implements Jukebox {
   public CraftJukebox(World world, JukeboxBlockEntity blockEntity) {
      super(world, blockEntity);
   }

   protected CraftJukebox(CraftJukebox state, Location location) {
      super(state, location);
   }

   @Override
   public JukeboxInventory getSnapshotInventory() {
      return new CraftInventoryJukebox(this.getSnapshot());
   }

   @Override
   public JukeboxInventory getInventory() {
      return !this.isPlaced() ? this.getSnapshotInventory() : new CraftInventoryJukebox(this.getBlockEntity());
   }

   @Override
   public boolean update(boolean force, boolean applyPhysics) {
      boolean result = super.update(force, applyPhysics);
      if (result && this.isPlaced() && this.getType() == Material.JUKEBOX) {
         this.getWorldHandle().setBlock(this.getPosition(), super.data, 3);
         if (this.getBlockEntityFromWorld() instanceof JukeboxBlockEntity jukebox) {
            jukebox.setTheItem(jukebox.getTheItem());
         }
      }

      return result;
   }

   @Override
   public Material getPlaying() {
      return this.getRecord().getType();
   }

   @Override
   public void setPlaying(Material record) {
      if (record == null || CraftItemType.bukkitToMinecraft(record) == null) {
         record = Material.AIR;
      }

      this.setRecord(new ItemStack(record));
   }

   @Override
   public boolean hasRecord() {
      return super.data.getValueOrElse(JukeboxBlock.HAS_RECORD, false) && !this.getPlaying().isAir();
   }

   @Override
   public ItemStack getRecord() {
      net.minecraft.world.item.ItemStack record = this.getSnapshot().getTheItem();
      return CraftItemStack.asBukkitCopy(record);
   }

   @Override
   public void setRecord(ItemStack record) {
      net.minecraft.world.item.ItemStack nms = CraftItemStack.asNMSCopy(record);
      JukeboxBlockEntity snapshot = this.getSnapshot();
      snapshot.setSongItemWithoutPlaying(nms, snapshot.getSongPlayer().getTicksSinceSongStarted());
      super.data = super.data.trySetValue(JukeboxBlock.HAS_RECORD, !nms.isEmpty());
   }

   @Override
   public boolean isPlaying() {
      this.requirePlaced();
      return this.getBlockEntityFromWorld() instanceof JukeboxBlockEntity jukebox && jukebox.getSongPlayer().isPlaying();
   }

   @Override
   public boolean startPlaying() {
      this.requirePlaced();
      if (this.getBlockEntityFromWorld() instanceof JukeboxBlockEntity jukebox) {
         net.minecraft.world.item.ItemStack record = jukebox.getTheItem();
         if (!record.isEmpty() && !this.isPlaying()) {
            jukebox.tryForcePlaySong();
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   @Override
   public void stopPlaying() {
      this.requirePlaced();
      BlockEntity blockEntity = this.getBlockEntityFromWorld();
      if (blockEntity instanceof JukeboxBlockEntity jukebox) {
         jukebox.getSongPlayer().stop(blockEntity.getLevel(), blockEntity.getBlockState());
      }
   }

   @Override
   public boolean eject() {
      this.ensureNoWorldGeneration();
      if (!(this.getBlockEntityFromWorld() instanceof JukeboxBlockEntity jukebox)) {
         return false;
      } else {
         boolean result = !jukebox.getTheItem().isEmpty();
         jukebox.popOutTheItem();
         return result;
      }
   }

   public CraftJukebox copy() {
      return new CraftJukebox(this, null);
   }

   public CraftJukebox copy(Location location) {
      return new CraftJukebox(this, location);
   }
}
