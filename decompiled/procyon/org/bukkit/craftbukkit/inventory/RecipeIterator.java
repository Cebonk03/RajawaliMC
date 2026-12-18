// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import java.util.Map;
import org.bukkit.inventory.Recipe;
import java.util.Iterator;

public class RecipeIterator implements Iterator<Recipe>
{
    private final Iterator<Map.Entry<RecipeType<?>, RecipeHolder<?>>> recipes;
    private RecipeHolder<?> currentRecipe;
    
    public RecipeIterator() {
        this.recipes = MinecraftServer.getServer().getRecipeManager().recipes.byType.entries().iterator();
    }
    
    @Override
    public boolean hasNext() {
        return this.recipes.hasNext();
    }
    
    @Override
    public Recipe next() {
        this.currentRecipe = (RecipeHolder)this.recipes.next().getValue();
        return this.currentRecipe.toBukkitRecipe();
    }
    
    @Override
    public void remove() {
        MinecraftServer.getServer().getRecipeManager().recipes.byKey.remove(this.currentRecipe.id());
        this.recipes.remove();
        MinecraftServer.getServer().getRecipeManager().finalizeRecipeLoading();
        MinecraftServer.getServer().getPlayerList().reloadRecipes();
    }
}
