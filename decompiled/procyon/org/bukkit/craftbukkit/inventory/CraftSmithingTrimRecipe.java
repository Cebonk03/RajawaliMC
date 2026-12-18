// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.server.MinecraftServer;
import org.bukkit.craftbukkit.inventory.trim.CraftTrimPattern;
import org.bukkit.inventory.meta.trim.TrimPattern;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.SmithingTrimRecipe;

public class CraftSmithingTrimRecipe extends SmithingTrimRecipe implements CraftRecipe
{
    public CraftSmithingTrimRecipe(final NamespacedKey key, final RecipeChoice template, final RecipeChoice base, final RecipeChoice addition, final TrimPattern pattern) {
        super(key, template, base, addition, pattern);
    }
    
    public CraftSmithingTrimRecipe(final NamespacedKey key, final RecipeChoice template, final RecipeChoice base, final RecipeChoice addition, final TrimPattern pattern, final boolean copyDataComponents) {
        super(key, template, base, addition, pattern, copyDataComponents);
    }
    
    public static CraftSmithingTrimRecipe fromBukkitRecipe(final SmithingTrimRecipe recipe) {
        if (recipe instanceof final CraftSmithingTrimRecipe craftSmithingTrimRecipe) {
            return craftSmithingTrimRecipe;
        }
        final CraftSmithingTrimRecipe ret = new CraftSmithingTrimRecipe(recipe.getKey(), recipe.getTemplate(), recipe.getBase(), recipe.getAddition(), recipe.getTrimPattern(), recipe.willCopyDataComponents());
        return ret;
    }
    
    @Override
    public void addToCraftingManager() {
        final net.minecraft.world.item.crafting.SmithingTrimRecipe recipe = new net.minecraft.world.item.crafting.SmithingTrimRecipe(this.toNMS(this.getTemplate(), false), this.toNMS(this.getBase(), false), this.toNMS(this.getAddition(), false), CraftTrimPattern.bukkitToMinecraftHolder(this.getTrimPattern()), this.willCopyDataComponents());
        MinecraftServer.getServer().getRecipeManager().addRecipe(new RecipeHolder<Object>(CraftRecipe.toMinecraft(this.getKey()), recipe));
    }
}
