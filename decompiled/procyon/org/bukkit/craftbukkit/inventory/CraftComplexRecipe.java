// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.server.MinecraftServer;
import org.bukkit.inventory.ItemStack;
import org.bukkit.NamespacedKey;
import net.minecraft.world.item.crafting.CustomRecipe;
import org.bukkit.inventory.ComplexRecipe;
import org.bukkit.inventory.CraftingRecipe;

public class CraftComplexRecipe extends CraftingRecipe implements CraftRecipe, ComplexRecipe
{
    private final CustomRecipe recipe;
    
    public CraftComplexRecipe(final NamespacedKey key, final ItemStack result, final CustomRecipe recipe) {
        super(key, result);
        this.recipe = recipe;
    }
    
    @Override
    public void addToCraftingManager() {
        MinecraftServer.getServer().getRecipeManager().addRecipe(new RecipeHolder<Object>(CraftRecipe.toMinecraft(this.getKey()), this.recipe));
    }
}
