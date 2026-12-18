// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import net.minecraft.world.entity.player.StackedItemContents;
import java.util.Collection;
import net.minecraft.world.ContainerHelper;
import java.util.Iterator;
import java.util.ArrayList;
import com.universeprojects.util.collection.lists.InternalBackedNonNullList;
import org.bukkit.Location;
import javax.annotation.Nullable;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.Container;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.bukkit.entity.HumanEntity;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;

public class TransientCraftingContainer implements CraftingContainer
{
    private final NonNullList<ItemStack> items;
    private final int width;
    private final int height;
    private final AbstractContainerMenu menu;
    public List<HumanEntity> transaction;
    private RecipeHolder<CraftingRecipe> currentRecipe;
    public Container resultInventory;
    private Player owner;
    private int maxStack;
    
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
    
    @Nullable
    @Override
    public InventoryHolder getOwner() {
        return (this.owner == null) ? null : this.owner.getBukkitEntity();
    }
    
    @Override
    public int getMaxStackSize() {
        return this.maxStack;
    }
    
    @Override
    public void setMaxStackSize(final int size) {
        this.maxStack = size;
        this.resultInventory.setMaxStackSize(size);
    }
    
    @Override
    public Location getLocation() {
        return (this.menu instanceof CraftingMenu) ? ((CraftingMenu)this.menu).access.getLocation() : this.owner.getBukkitEntity().getLocation();
    }
    
    @Override
    public RecipeHolder<CraftingRecipe> getCurrentRecipe() {
        return this.currentRecipe;
    }
    
    @Override
    public void setCurrentRecipe(final RecipeHolder<CraftingRecipe> currentRecipe) {
        this.currentRecipe = currentRecipe;
    }
    
    public TransientCraftingContainer(final AbstractContainerMenu menu, final int width, final int height, final Player player) {
        this(menu, width, height);
        this.owner = player;
    }
    
    public TransientCraftingContainer(final AbstractContainerMenu menu, final int width, final int height) {
        this(menu, width, height, new InternalBackedNonNullList(width * height));
    }
    
    private TransientCraftingContainer(final AbstractContainerMenu menu, final int width, final int height, final NonNullList<ItemStack> items) {
        this.transaction = new ArrayList<HumanEntity>();
        this.maxStack = 99;
        this.items = items;
        this.menu = menu;
        this.width = width;
        this.height = height;
    }
    
    @Override
    public int getContainerSize() {
        return this.items.size();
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
    public ItemStack getItem(final int slot) {
        return (slot >= this.getContainerSize()) ? ItemStack.EMPTY : this.items.get(slot);
    }
    
    @Override
    public ItemStack removeItemNoUpdate(final int slot) {
        return ContainerHelper.takeItem(this.items, slot);
    }
    
    @Override
    public ItemStack removeItem(final int slot, final int amount) {
        final ItemStack itemStack = ContainerHelper.removeItem(this.items, slot, amount);
        if (!itemStack.isEmpty()) {
            this.menu.slotsChanged(this);
        }
        return itemStack;
    }
    
    @Override
    public void setItem(final int slot, final ItemStack stack) {
        this.items.set(slot, stack);
        this.menu.slotsChanged(this);
    }
    
    @Override
    public void setChanged() {
    }
    
    @Override
    public boolean stillValid(final Player player) {
        return true;
    }
    
    @Override
    public void clearContent() {
        this.items.clear();
    }
    
    @Override
    public int getHeight() {
        return this.height;
    }
    
    @Override
    public int getWidth() {
        return this.width;
    }
    
    @Override
    public List<ItemStack> getItems() {
        return List.copyOf((Collection<? extends ItemStack>)this.items);
    }
    
    @Override
    public void fillStackedContents(final StackedItemContents stackedContents) {
        for (final ItemStack itemStack : this.items) {
            stackedContents.accountSimpleStack(itemStack);
        }
    }
}
