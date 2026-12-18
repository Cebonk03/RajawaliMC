// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.server.MinecraftServer;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ItemStack;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.CampfireRecipe;

public class CraftCampfireRecipe extends CampfireRecipe implements CraftRecipe
{
    public CraftCampfireRecipe(final NamespacedKey key, final ItemStack result, final RecipeChoice source, final float experience, final int cookingTime) {
        super(key, result, source, experience, cookingTime);
    }
    
    public static CraftCampfireRecipe fromBukkitRecipe(final CampfireRecipe recipe) {
        if (recipe instanceof final CraftCampfireRecipe craftCampfireRecipe) {
            return craftCampfireRecipe;
        }
        final CraftCampfireRecipe ret = new CraftCampfireRecipe(recipe.getKey(), recipe.getResult(), recipe.getInputChoice(), recipe.getExperience(), recipe.getCookingTime());
        ret.setGroup(recipe.getGroup());
        ret.setCategory(recipe.getCategory());
        return ret;
    }
    
    @Override
    public void addToCraftingManager() {
        final ItemStack result = this.getResult();
        MinecraftServer.getServer().getRecipeManager().addRecipe(new RecipeHolder<Object>(CraftRecipe.toMinecraft(this.getKey()), new CampfireCookingRecipe(this.getGroup(), CraftRecipe.getCategory(this.getCategory()), this.toNMS(this.getInputChoice(), true), CraftItemStack.asNMSCopy(result), this.getExperience(), this.getCookingTime())));
    }
}
