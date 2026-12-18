// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world;

import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.player.Player;
import org.bukkit.Location;
import javax.annotation.Nullable;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import java.util.ArrayList;
import net.minecraft.world.item.ItemStack;
import org.bukkit.entity.HumanEntity;
import java.util.List;

public class CompoundContainer implements Container
{
    public final Container container1;
    public final Container container2;
    public List<HumanEntity> transaction;
    
    @Override
    public List<ItemStack> getContents() {
        final List<ItemStack> result = new ArrayList<ItemStack>(this.getContainerSize());
        for (int i = 0; i < this.getContainerSize(); ++i) {
            result.add(this.getItem(i));
        }
        return result;
    }
    
    @Override
    public void onOpen(final CraftHumanEntity player) {
        this.container1.onOpen(player);
        this.container2.onOpen(player);
        this.transaction.add(player);
    }
    
    @Override
    public void onClose(final CraftHumanEntity player) {
        this.container1.onClose(player);
        this.container2.onClose(player);
        this.transaction.remove(player);
    }
    
    @Override
    public List<HumanEntity> getViewers() {
        return this.transaction;
    }
    
    @Nullable
    @Override
    public InventoryHolder getOwner() {
        return null;
    }
    
    @Override
    public void setMaxStackSize(final int size) {
        this.container1.setMaxStackSize(size);
        this.container2.setMaxStackSize(size);
    }
    
    @Override
    public Location getLocation() {
        return this.container1.getLocation();
    }
    
    public CompoundContainer(final Container container1, final Container container2) {
        this.transaction = new ArrayList<HumanEntity>();
        this.container1 = container1;
        this.container2 = container2;
    }
    
    @Override
    public boolean stillValid() {
        return this.container1.stillValid() && this.container2.stillValid();
    }
    
    @Override
    public int getContainerSize() {
        return this.container1.getContainerSize() + this.container2.getContainerSize();
    }
    
    @Override
    public boolean isEmpty() {
        return this.container1.isEmpty() && this.container2.isEmpty();
    }
    
    public boolean contains(final Container inventory) {
        return this.container1 == inventory || this.container2 == inventory;
    }
    
    @Override
    public ItemStack getItem(final int index) {
        return (index >= this.container1.getContainerSize()) ? this.container2.getItem(index - this.container1.getContainerSize()) : this.container1.getItem(index);
    }
    
    @Override
    public ItemStack removeItem(final int index, final int count) {
        return (index >= this.container1.getContainerSize()) ? this.container2.removeItem(index - this.container1.getContainerSize(), count) : this.container1.removeItem(index, count);
    }
    
    @Override
    public ItemStack removeItemNoUpdate(final int index) {
        return (index >= this.container1.getContainerSize()) ? this.container2.removeItemNoUpdate(index - this.container1.getContainerSize()) : this.container1.removeItemNoUpdate(index);
    }
    
    @Override
    public void setItem(final int index, final ItemStack stack) {
        if (index >= this.container1.getContainerSize()) {
            this.container2.setItem(index - this.container1.getContainerSize(), stack);
        }
        else {
            this.container1.setItem(index, stack);
        }
    }
    
    @Override
    public int getMaxStackSize() {
        return Math.min(this.container1.getMaxStackSize(), this.container2.getMaxStackSize());
    }
    
    @Override
    public void setChanged() {
        this.container1.setChanged();
        this.container2.setChanged();
    }
    
    @Override
    public boolean stillValid(final Player player) {
        return this.container1.stillValid(player) && this.container2.stillValid(player);
    }
    
    @Override
    public void startOpen(final ContainerUser user) {
        this.container1.startOpen(user);
        this.container2.startOpen(user);
    }
    
    @Override
    public void stopOpen(final ContainerUser user) {
        this.container1.stopOpen(user);
        this.container2.stopOpen(user);
    }
    
    @Override
    public boolean canPlaceItem(final int index, final ItemStack stack) {
        return (index >= this.container1.getContainerSize()) ? this.container2.canPlaceItem(index - this.container1.getContainerSize(), stack) : this.container1.canPlaceItem(index, stack);
    }
    
    @Override
    public void clearContent() {
        this.container1.clearContent();
        this.container2.clearContent();
    }
}
