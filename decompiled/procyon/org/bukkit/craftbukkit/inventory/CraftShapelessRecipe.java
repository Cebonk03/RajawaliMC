// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import java.util.List;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.crafting.Ingredient;
import java.util.ArrayList;
import java.util.Iterator;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ItemStack;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ShapelessRecipe;

public class CraftShapelessRecipe extends ShapelessRecipe implements CraftRecipe
{
    private net.minecraft.world.item.crafting.ShapelessRecipe recipe;
    
    public CraftShapelessRecipe(final NamespacedKey key, final ItemStack result) {
        super(key, result);
    }
    
    public CraftShapelessRecipe(final NamespacedKey key, final ItemStack result, final net.minecraft.world.item.crafting.ShapelessRecipe recipe) {
        this(key, result);
        this.recipe = recipe;
    }
    
    public static CraftShapelessRecipe fromBukkitRecipe(final ShapelessRecipe recipe) {
        if (recipe instanceof final CraftShapelessRecipe craftShapelessRecipe) {
            return craftShapelessRecipe;
        }
        final CraftShapelessRecipe ret = new CraftShapelessRecipe(recipe.getKey(), recipe.getResult());
        ret.setGroup(recipe.getGroup());
        ret.setCategory(recipe.getCategory());
        for (final RecipeChoice ingred : recipe.getChoiceList()) {
            ret.addIngredient(ingred);
        }
        return ret;
    }
    
    @Override
    public void addToCraftingManager() {
        final List<RecipeChoice> ingred = this.getChoiceList();
        final List<Ingredient> data = new ArrayList<Ingredient>(ingred.size());
        for (final RecipeChoice i : ingred) {
            data.add(this.toNMS(i, true));
        }
        MinecraftServer.getServer().getRecipeManager().addRecipe(new RecipeHolder<Object>(CraftRecipe.toMinecraft(this.getKey()), new net.minecraft.world.item.crafting.ShapelessRecipe(this.getGroup(), CraftRecipe.getCategory(this.getCategory()), CraftItemStack.asNMSCopy(this.getResult()), data)));
    }
}
