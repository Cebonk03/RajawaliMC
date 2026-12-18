// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import org.bukkit.inventory.InventoryHolder;
import org.bukkit.block.Furnace;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.server.level.ServerLevel;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.inventory.ItemStack;
import net.minecraft.world.Container;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.bukkit.inventory.FurnaceInventory;

public class CraftInventoryFurnace extends CraftInventory implements FurnaceInventory
{
    public CraftInventoryFurnace(final AbstractFurnaceBlockEntity inventory) {
        super(inventory);
    }
    
    @Override
    public ItemStack getResult() {
        return this.getItem(2);
    }
    
    @Override
    public ItemStack getFuel() {
        return this.getItem(1);
    }
    
    @Override
    public ItemStack getSmelting() {
        return this.getItem(0);
    }
    
    @Override
    public void setFuel(final ItemStack stack) {
        this.setItem(1, stack);
    }
    
    @Override
    public void setResult(final ItemStack stack) {
        this.setItem(2, stack);
    }
    
    @Override
    public void setSmelting(final ItemStack stack) {
        this.setItem(0, stack);
    }
    
    @Override
    public boolean isFuel(final ItemStack stack) {
        final ServerLevel world = Bukkit.getWorlds().get(0).getHandle();
        return stack != null && !stack.getType().isEmpty() && world.fuelValues().isFuel(CraftItemStack.asNMSCopy(stack));
    }
    
    @Override
    public boolean canSmelt(final ItemStack stack) {
        final ServerLevel world = Bukkit.getWorlds().get(0).getHandle();
        return stack != null && !stack.getType().isEmpty() && world.recipeAccess().getRecipeFor((RecipeType<Recipe>)((AbstractFurnaceBlockEntity)super.inventory).recipeType, new SingleRecipeInput(CraftItemStack.asNMSCopy(stack)), world).isPresent();
    }
    
    @Override
    public Furnace getHolder() {
        return (Furnace)super.inventory.getOwner();
    }
}
