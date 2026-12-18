// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.ContainerHelper;
import java.util.Iterator;
import com.universeprojects.util.collection.lists.SingleItemStackNonNullList;
import org.bukkit.Location;
import java.util.ArrayList;
import org.bukkit.entity.HumanEntity;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import java.util.List;
import org.bukkit.inventory.InventoryHolder;
import java.util.function.Supplier;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;

public class ResultContainer implements Container, RecipeCraftingHolder
{
    private final NonNullList<ItemStack> itemStacks;
    private RecipeHolder<?> recipeUsed;
    private int maxStack;
    private Supplier<? extends InventoryHolder> holderCreator;
    private InventoryHolder holder;
    
    @Override
    public boolean stillValid() {
        return true;
    }
    
    @Override
    public List<ItemStack> getContents() {
        return this.itemStacks;
    }
    
    @Override
    public InventoryHolder getOwner() {
        if (this.holder == null && this.holderCreator != null) {
            this.holder = (InventoryHolder)this.holderCreator.get();
        }
        return this.holder;
    }
    
    @Override
    public void onOpen(final CraftHumanEntity player) {
    }
    
    @Override
    public void onClose(final CraftHumanEntity player) {
    }
    
    @Override
    public List<HumanEntity> getViewers() {
        return new ArrayList<HumanEntity>();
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
    public Location getLocation() {
        return null;
    }
    
    public ResultContainer(final Supplier<? extends InventoryHolder> holderCreator) {
        this.itemStacks = new SingleItemStackNonNullList();
        this.maxStack = 99;
        this.holderCreator = holderCreator;
    }
    
    public ResultContainer() {
        this.itemStacks = new SingleItemStackNonNullList();
        this.maxStack = 99;
    }
    
    @Override
    public int getContainerSize() {
        return 1;
    }
    
    @Override
    public boolean isEmpty() {
        for (final ItemStack itemStack : this.itemStacks) {
            if (!itemStack.isEmpty()) {
                return false;
            }
        }
        return true;
    }
    
    @Override
    public ItemStack getItem(final int index) {
        return this.itemStacks.get(0);
    }
    
    @Override
    public ItemStack removeItem(final int index, final int count) {
        return ContainerHelper.takeItem(this.itemStacks, 0);
    }
    
    @Override
    public ItemStack removeItemNoUpdate(final int index) {
        return ContainerHelper.takeItem(this.itemStacks, 0);
    }
    
    @Override
    public void setItem(final int index, final ItemStack stack) {
        this.itemStacks.set(0, stack);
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
        this.itemStacks.clear();
    }
    
    @Override
    public void setRecipeUsed(final RecipeHolder<?> recipe) {
        this.recipeUsed = recipe;
    }
    
    @Override
    public RecipeHolder<?> getRecipeUsed() {
        return this.recipeUsed;
    }
}
