// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.TransmuteResult;
import net.minecraft.server.MinecraftServer;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.TransmuteRecipe;

public class CraftTransmuteRecipe extends TransmuteRecipe implements CraftRecipe
{
    public CraftTransmuteRecipe(final NamespacedKey key, final Material result, final RecipeChoice input, final RecipeChoice material) {
        super(key, result, input, material);
    }
    
    public static CraftTransmuteRecipe fromBukkitRecipe(final TransmuteRecipe recipe) {
        if (recipe instanceof final CraftTransmuteRecipe craftTransmuteRecipe) {
            return craftTransmuteRecipe;
        }
        final CraftTransmuteRecipe ret = new CraftTransmuteRecipe(recipe.getKey(), recipe.getResult().getType(), recipe.getInput(), recipe.getMaterial());
        ret.setGroup(recipe.getGroup());
        ret.setCategory(recipe.getCategory());
        return ret;
    }
    
    @Override
    public void addToCraftingManager() {
        final ItemStack unwrappedInternalStack = CraftItemStack.unwrap(this.getResult());
        MinecraftServer.getServer().getRecipeManager().addRecipe(new RecipeHolder<Object>(CraftRecipe.toMinecraft(this.getKey()), new net.minecraft.world.item.crafting.TransmuteRecipe(this.getGroup(), CraftRecipe.getCategory(this.getCategory()), this.toNMS(this.getInput(), true), this.toNMS(this.getMaterial(), true), new TransmuteResult(unwrappedInternalStack.getItemHolder(), unwrappedInternalStack.getCount(), unwrappedInternalStack.getComponentsPatch()))));
    }
}
