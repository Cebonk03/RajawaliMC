// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import net.minecraft.world.level.block.state.StateHolder;
import org.bukkit.inventory.Inventory;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.JukeboxBlock;
import org.bukkit.inventory.ItemStack;
import org.bukkit.craftbukkit.inventory.CraftItemType;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.bukkit.Material;
import org.bukkit.craftbukkit.inventory.CraftInventoryJukebox;
import net.minecraft.world.Container;
import org.bukkit.inventory.JukeboxInventory;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Jukebox;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;

public class CraftJukebox extends CraftBlockEntityState<JukeboxBlockEntity> implements Jukebox
{
    public CraftJukebox(final World world, final JukeboxBlockEntity blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftJukebox(final CraftJukebox state, final Location location) {
        super(state, location);
    }
    
    @Override
    public JukeboxInventory getSnapshotInventory() {
        return new CraftInventoryJukebox(((CraftBlockEntityState<Container>)this).getSnapshot());
    }
    
    @Override
    public JukeboxInventory getInventory() {
        if (!this.isPlaced()) {
            return this.getSnapshotInventory();
        }
        return new CraftInventoryJukebox(((CraftBlockEntityState<Container>)this).getBlockEntity());
    }
    
    @Override
    public boolean update(final boolean force, final boolean applyPhysics) {
        final boolean result = super.update(force, applyPhysics);
        if (result && this.isPlaced() && this.getType() == Material.JUKEBOX) {
            this.getWorldHandle().setBlock(this.getPosition(), super.data, 3);
            final BlockEntity blockEntity = this.getBlockEntityFromWorld();
            if (blockEntity instanceof final JukeboxBlockEntity jukebox) {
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
        final net.minecraft.world.item.ItemStack record = this.getSnapshot().getTheItem();
        return CraftItemStack.asBukkitCopy(record);
    }
    
    @Override
    public void setRecord(final ItemStack record) {
        final net.minecraft.world.item.ItemStack nms = CraftItemStack.asNMSCopy(record);
        final JukeboxBlockEntity snapshot = this.getSnapshot();
        snapshot.setSongItemWithoutPlaying(nms, snapshot.getSongPlayer().getTicksSinceSongStarted());
        super.data = ((StateHolder<O, net.minecraft.world.level.block.state.BlockState>)super.data).trySetValue((Property<Comparable>)JukeboxBlock.HAS_RECORD, !nms.isEmpty());
    }
    
    @Override
    public boolean isPlaying() {
        this.requirePlaced();
        final BlockEntity blockEntity = this.getBlockEntityFromWorld();
        if (blockEntity instanceof final JukeboxBlockEntity jukebox) {
            if (jukebox.getSongPlayer().isPlaying()) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public boolean startPlaying() {
        this.requirePlaced();
        final BlockEntity blockEntity = this.getBlockEntityFromWorld();
        if (!(blockEntity instanceof JukeboxBlockEntity)) {
            return false;
        }
        final JukeboxBlockEntity jukebox = (JukeboxBlockEntity)blockEntity;
        final net.minecraft.world.item.ItemStack record = jukebox.getTheItem();
        if (record.isEmpty() || this.isPlaying()) {
            return false;
        }
        jukebox.tryForcePlaySong();
        return true;
    }
    
    @Override
    public void stopPlaying() {
        this.requirePlaced();
        final BlockEntity blockEntity = this.getBlockEntityFromWorld();
        if (blockEntity instanceof final JukeboxBlockEntity jukebox) {
            jukebox.getSongPlayer().stop(blockEntity.getLevel(), blockEntity.getBlockState());
        }
    }
    
    @Override
    public boolean eject() {
        this.ensureNoWorldGeneration();
        final BlockEntity blockEntity = this.getBlockEntityFromWorld();
        if (!(blockEntity instanceof JukeboxBlockEntity)) {
            return false;
        }
        final JukeboxBlockEntity jukebox = (JukeboxBlockEntity)blockEntity;
        final boolean result = !jukebox.getTheItem().isEmpty();
        jukebox.popOutTheItem();
        return result;
    }
    
    @Override
    public CraftJukebox copy() {
        return new CraftJukebox(this, null);
    }
    
    @Override
    public CraftJukebox copy(final Location location) {
        return new CraftJukebox(this, location);
    }
}
