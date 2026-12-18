// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.crafting.TransmuteResult;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ItemStack;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.SmithingTransformRecipe;

public class CraftSmithingTransformRecipe extends SmithingTransformRecipe implements CraftRecipe
{
    public CraftSmithingTransformRecipe(final NamespacedKey key, final ItemStack result, final RecipeChoice template, final RecipeChoice base, final RecipeChoice addition) {
        super(key, result, template, base, addition);
    }
    
    public CraftSmithingTransformRecipe(final NamespacedKey key, final ItemStack result, final RecipeChoice template, final RecipeChoice base, final RecipeChoice addition, final boolean copyDataComponents) {
        super(key, result, template, base, addition, copyDataComponents);
    }
    
    public static CraftSmithingTransformRecipe fromBukkitRecipe(final SmithingTransformRecipe recipe) {
        if (recipe instanceof final CraftSmithingTransformRecipe craftSmithingTransformRecipe) {
            return craftSmithingTransformRecipe;
        }
        final CraftSmithingTransformRecipe ret = new CraftSmithingTransformRecipe(recipe.getKey(), recipe.getResult(), recipe.getTemplate(), recipe.getBase(), recipe.getAddition(), recipe.willCopyDataComponents());
        return ret;
    }
    
    @Override
    public void addToCraftingManager() {
        final ItemStack result = this.getResult();
        final net.minecraft.world.item.ItemStack nmsStack = CraftItemStack.asNMSCopy(result);
        final net.minecraft.world.item.crafting.SmithingTransformRecipe recipe = new net.minecraft.world.item.crafting.SmithingTransformRecipe(this.toNMSOptional(this.getTemplate(), false), this.toNMS(this.getBase(), false), this.toNMSOptional(this.getAddition(), false), new TransmuteResult(nmsStack.getItemHolder(), nmsStack.getCount(), nmsStack.getComponentsPatch()), this.willCopyDataComponents());
        MinecraftServer.getServer().getRecipeManager().addRecipe(new RecipeHolder<Object>(CraftRecipe.toMinecraft(this.getKey()), recipe));
    }
}
