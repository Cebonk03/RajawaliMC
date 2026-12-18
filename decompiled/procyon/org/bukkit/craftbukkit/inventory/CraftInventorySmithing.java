// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import net.minecraft.world.item.crafting.RecipeHolder;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.ItemStack;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.Container;
import org.bukkit.Location;
import org.bukkit.inventory.SmithingInventory;

public class CraftInventorySmithing extends CraftResultInventory implements SmithingInventory
{
    private final Location location;
    
    public CraftInventorySmithing(final Location location, final Container inventory, final ResultContainer resultInventory) {
        super(inventory, resultInventory);
        this.location = location;
    }
    
    @Override
    public ResultContainer getResultInventory() {
        return (ResultContainer)super.getResultInventory();
    }
    
    @Override
    public Location getLocation() {
        return this.location;
    }
    
    @Override
    public ItemStack getResult() {
        return this.getItem(3);
    }
    
    @Override
    public void setResult(final ItemStack item) {
        this.setItem(3, item);
    }
    
    @Override
    public Recipe getRecipe() {
        final RecipeHolder<?> recipe = this.getResultInventory().getRecipeUsed();
        return (recipe == null) ? null : recipe.toBukkitRecipe();
    }
}
