// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world;

import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.Item;
import java.util.Iterator;
import com.google.common.collect.Lists;
import com.universeprojects.util.collection.lists.ArrayBackedNonNullList;
import com.universeprojects.util.collection.lists.InternalBackedNonNullList;
import java.util.ArrayList;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.BlockInventoryHolder;
import org.bukkit.Location;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import java.util.function.Supplier;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.entity.HumanEntity;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;
import net.minecraft.world.inventory.StackedContentsCompatible;

public class SimpleContainer implements Container, StackedContentsCompatible
{
    private final int size;
    public final NonNullList<ItemStack> items;
    private List<ContainerListener> listeners;
    public List<HumanEntity> transaction;
    private int maxStack;
    protected InventoryHolder bukkitOwner;
    private Supplier<? extends InventoryHolder> bukkitOwnerCreator;
    
    @Override
    public boolean stillValid() {
        return true;
    }
    
    @Override
    public List<ItemStack> getContents() {
        return this.items;
    }
    
    @Override
    public void onOpen(final CraftHumanEntity player) {
        this.transaction.add(player);
    }
    
    @Override
    public void onClose(final CraftHumanEntity player) {
        this.transaction.remove(player);
    }
    
    @Override
    public List<HumanEntity> getViewers() {
        return this.transaction;
    }
    
    @Override
    public int getMaxStackSize() {
        return this.maxStack;
    }
    
    @Override
    public void setMaxStackSize(final int size) {
        this.maxStack = size;
    }
    
    @Override
    public InventoryHolder getOwner() {
        if (this.bukkitOwner == null && this.bukkitOwnerCreator != null) {
            this.bukkitOwner = (InventoryHolder)this.bukkitOwnerCreator.get();
        }
        return this.bukkitOwner;
    }
    
    @Override
    public Location getLocation() {
        final InventoryHolder bukkitOwner = this.bukkitOwner;
        if (bukkitOwner instanceof final BlockInventoryHolder blockInventoryHolder) {
            return blockInventoryHolder.getBlock().getLocation();
        }
        final InventoryHolder bukkitOwner2 = this.bukkitOwner;
        if (bukkitOwner2 instanceof final Entity entity) {
            return entity.getLocation();
        }
        return null;
    }
    
    public SimpleContainer(final SimpleContainer original) {
        this(original.size);
        for (int slot = 0; slot < original.size; ++slot) {
            this.items.set(slot, original.items.get(slot).copy());
        }
    }
    
    public SimpleContainer(final int size) {
        this(size, null);
    }
    
    public SimpleContainer(final Supplier<? extends InventoryHolder> bukkitOwnerCreator, final int size) {
        this(size);
        this.bukkitOwnerCreator = bukkitOwnerCreator;
    }
    
    public SimpleContainer(final int size, final InventoryHolder owner) {
        this.transaction = new ArrayList<HumanEntity>();
        this.maxStack = 99;
        this.bukkitOwner = owner;
        this.size = size;
        this.items = new InternalBackedNonNullList(size);
    }
    
    public SimpleContainer(final ItemStack... items) {
        this.transaction = new ArrayList<HumanEntity>();
        this.maxStack = 99;
        this.size = items.length;
        this.items = new ArrayBackedNonNullList(items, items.length);
    }
    
    public void addListener(final ContainerListener listener) {
        if (this.listeners == null) {
            this.listeners = (List<ContainerListener>)Lists.newArrayList();
        }
        this.listeners.add(listener);
    }
    
    public void removeListener(final ContainerListener listener) {
        if (this.listeners != null) {
            this.listeners.remove(listener);
        }
    }
    
    @Override
    public ItemStack getItem(final int index) {
        return (index >= 0 && index < this.items.size()) ? this.items.get(index) : ItemStack.EMPTY;
    }
    
    public List<ItemStack> removeAllItems() {
        final List<ItemStack> list = new ArrayList<ItemStack>();
        for (final ItemStack itemstack : this.items) {
            if (!itemstack.isEmpty()) {
                list.add(itemstack);
            }
        }
        this.clearContent();
        return list;
    }
    
    @Override
    public ItemStack removeItem(final int index, final int count) {
        final ItemStack itemStack = ContainerHelper.removeItem(this.items, index, count);
        if (!itemStack.isEmpty()) {
            this.setChanged();
        }
        return itemStack;
    }
    
    public ItemStack removeItemType(final Item item, final int amount) {
        final ItemStack itemStack = new ItemStack(item, 0);
        for (int i = this.size - 1; i >= 0; --i) {
            final ItemStack item2 = this.getItem(i);
            if (item2.getItem().equals(item)) {
                final int i2 = amount - itemStack.getCount();
                final ItemStack itemStack2 = item2.split(i2);
                itemStack.grow(itemStack2.getCount());
                if (itemStack.getCount() == amount) {
                    break;
                }
            }
        }
        if (!itemStack.isEmpty()) {
            this.setChanged();
        }
        return itemStack;
    }
    
    public ItemStack addItem(final ItemStack stack) {
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        final ItemStack itemStack = stack.copy();
        this.moveItemToOccupiedSlotsWithSameType(itemStack);
        if (itemStack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        this.moveItemToEmptySlots(itemStack);
        return itemStack.isEmpty() ? ItemStack.EMPTY : itemStack;
    }
    
    public boolean canAddItem(final ItemStack stack) {
        boolean flag = false;
        for (final ItemStack itemStack : this.items) {
            if (itemStack.isEmpty() || (ItemStack.isSameItemSameComponents(itemStack, stack) && itemStack.getCount() < itemStack.getMaxStackSize())) {
                flag = true;
                break;
            }
        }
        return flag;
    }
    
    @Override
    public ItemStack removeItemNoUpdate(final int index) {
        final ItemStack itemStack = this.items.get(index);
        if (itemStack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        this.items.set(index, ItemStack.EMPTY);
        return itemStack;
    }
    
    @Override
    public void setItem(final int index, final ItemStack stack) {
        this.items.set(index, stack);
        stack.limitSize(this.getMaxStackSize(stack));
        this.setChanged();
    }
    
    @Override
    public int getContainerSize() {
        return this.size;
    }
    
    @Override
    public boolean isEmpty() {
        for (final ItemStack itemStack : this.items) {
            if (!itemStack.isEmpty()) {
                return false;
            }
        }
        return true;
    }
    
    @Override
    public void setChanged() {
        if (this.listeners != null) {
            for (final ContainerListener containerListener : this.listeners) {
                containerListener.containerChanged(this);
            }
        }
    }
    
    @Override
    public boolean stillValid(final Player player) {
        return true;
    }
    
    @Override
    public void clearContent() {
        this.items.clear();
        this.setChanged();
    }
    
    @Override
    public void fillStackedContents(final StackedItemContents stackedContents) {
        for (final ItemStack itemStack : this.items) {
            stackedContents.accountStack(itemStack);
        }
    }
    
    @Override
    public String toString() {
        final List<ItemStack> list = new ArrayList<ItemStack>();
        for (final ItemStack itemstack : this.items) {
            if (!itemstack.isEmpty()) {
                list.add(itemstack);
            }
        }
        return list.toString();
    }
    
    private void moveItemToEmptySlots(final ItemStack stack) {
        for (int i = 0; i < this.size; ++i) {
            final ItemStack item = this.getItem(i);
            if (item.isEmpty()) {
                this.setItem(i, stack.copyAndClear());
                return;
            }
        }
    }
    
    private void moveItemToOccupiedSlotsWithSameType(final ItemStack stack) {
        for (int i = 0; i < this.size; ++i) {
            final ItemStack item = this.getItem(i);
            if (ItemStack.isSameItemSameComponents(item, stack)) {
                this.moveItemsBetweenStacks(stack, item);
                if (stack.isEmpty()) {
                    return;
                }
            }
        }
    }
    
    private void moveItemsBetweenStacks(final ItemStack stack, final ItemStack other) {
        final int maxStackSize = this.getMaxStackSize(other);
        final int min = Math.min(stack.getCount(), maxStackSize - other.getCount());
        if (min > 0) {
            other.grow(min);
            stack.shrink(min);
            this.setChanged();
        }
    }
    
    public void fromItemList(final ValueInput.TypedInputList<ItemStack> input) {
        this.clearContent();
        for (final ItemStack itemStack : input) {
            this.addItem(itemStack);
        }
    }
    
    public void storeAsItemList(final ValueOutput.TypedOutputList<ItemStack> output) {
        for (int i = 0; i < this.getContainerSize(); ++i) {
            final ItemStack item = this.getItem(i);
            if (!item.isEmpty()) {
                output.add(item);
            }
        }
    }
    
    public NonNullList<ItemStack> getItems() {
        return this.items;
    }
}
