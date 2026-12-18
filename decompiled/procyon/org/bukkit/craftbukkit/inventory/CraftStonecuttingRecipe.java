// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.StonecutterRecipe;
import net.minecraft.server.MinecraftServer;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ItemStack;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.StonecuttingRecipe;

public class CraftStonecuttingRecipe extends StonecuttingRecipe implements CraftRecipe
{
    public CraftStonecuttingRecipe(final NamespacedKey key, final ItemStack result, final RecipeChoice source) {
        super(key, result, source);
    }
    
    public static CraftStonecuttingRecipe fromBukkitRecipe(final StonecuttingRecipe recipe) {
        if (recipe instanceof final CraftStonecuttingRecipe craftStonecuttingRecipe) {
            return craftStonecuttingRecipe;
        }
        final CraftStonecuttingRecipe ret = new CraftStonecuttingRecipe(recipe.getKey(), recipe.getResult(), recipe.getInputChoice());
        ret.setGroup(recipe.getGroup());
        return ret;
    }
    
    @Override
    public void addToCraftingManager() {
        final ItemStack result = this.getResult();
        MinecraftServer.getServer().getRecipeManager().addRecipe(new RecipeHolder<Object>(CraftRecipe.toMinecraft(this.getKey()), new StonecutterRecipe(this.getGroup(), this.toNMS(this.getInputChoice(), true), CraftItemStack.asNMSCopy(result))));
    }
}
