// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.server.MinecraftServer;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ItemStack;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.FurnaceRecipe;

public class CraftFurnaceRecipe extends FurnaceRecipe implements CraftRecipe
{
    public CraftFurnaceRecipe(final NamespacedKey key, final ItemStack result, final RecipeChoice source, final float experience, final int cookingTime) {
        super(key, result, source, experience, cookingTime);
    }
    
    public static CraftFurnaceRecipe fromBukkitRecipe(final FurnaceRecipe recipe) {
        if (recipe instanceof final CraftFurnaceRecipe craftFurnaceRecipe) {
            return craftFurnaceRecipe;
        }
        final CraftFurnaceRecipe ret = new CraftFurnaceRecipe(recipe.getKey(), recipe.getResult(), recipe.getInputChoice(), recipe.getExperience(), recipe.getCookingTime());
        ret.setGroup(recipe.getGroup());
        ret.setCategory(recipe.getCategory());
        return ret;
    }
    
    @Override
    public void addToCraftingManager() {
        final ItemStack result = this.getResult();
        MinecraftServer.getServer().getRecipeManager().addRecipe(new RecipeHolder<Object>(CraftRecipe.toMinecraft(this.getKey()), new SmeltingRecipe(this.getGroup(), CraftRecipe.getCategory(this.getCategory()), this.toNMS(this.getInputChoice(), true), CraftItemStack.asNMSCopy(result), this.getExperience(), this.getCookingTime())));
    }
}
