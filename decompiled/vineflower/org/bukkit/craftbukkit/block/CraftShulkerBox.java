package org.bukkit.craftbukkit.block;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import org.bukkit.DyeColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.ShulkerBox;
import org.bukkit.craftbukkit.inventory.CraftInventory;
import org.bukkit.inventory.Inventory;

public class CraftShulkerBox extends CraftLootable<ShulkerBoxBlockEntity> implements ShulkerBox {
   public CraftShulkerBox(World world, ShulkerBoxBlockEntity blockEntity) {
      super(world, blockEntity);
   }

   protected CraftShulkerBox(CraftShulkerBox state, Location location) {
      super(state, location);
   }

   @Override
   public Inventory getSnapshotInventory() {
      return new CraftInventory(this.getSnapshot());
   }

   @Override
   public Inventory getInventory() {
      return !this.isPlaced() ? this.getSnapshotInventory() : new CraftInventory(this.getBlockEntity());
   }

   @Override
   public DyeColor getColor() {
      net.minecraft.world.item.DyeColor color = ((ShulkerBoxBlock)CraftBlockType.bukkitToMinecraft(this.getType())).color;
      return color == null ? null : DyeColor.getByWoolData((byte)color.getId());
   }

   @Override
   public void open() {
      this.requirePlaced();
      if (!this.getBlockEntity().opened && this.getWorldHandle() instanceof Level) {
         Level world = this.getBlockEntity().getLevel();
         world.blockEvent(this.getPosition(), this.getBlockEntity().getBlockState().getBlock(), 1, 1);
         world.playSound(null, this.getPosition(), SoundEvents.SHULKER_BOX_OPEN, SoundSource.BLOCKS, 0.5F, world.random.nextFloat() * 0.1F + 0.9F);
      }

      this.getBlockEntity().opened = true;
   }

   @Override
   public void close() {
      this.requirePlaced();
      if (this.getBlockEntity().opened && this.getWorldHandle() instanceof Level) {
         Level world = this.getBlockEntity().getLevel();
         world.blockEvent(this.getPosition(), this.getBlockEntity().getBlockState().getBlock(), 1, 0);
         world.playSound(null, this.getPosition(), SoundEvents.SHULKER_BOX_CLOSE, SoundSource.BLOCKS, 0.5F, world.random.nextFloat() * 0.1F + 0.9F);
      }

      this.getBlockEntity().opened = false;
   }

   public CraftShulkerBox copy() {
      return new CraftShulkerBox(this, null);
   }

   public CraftShulkerBox copy(Location location) {
      return new CraftShulkerBox(this, location);
   }

   @Override
   public boolean isOpen() {
      return this.getBlockEntity().opened;
   }
}
