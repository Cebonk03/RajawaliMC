/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.inventory;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SmithingTrimRecipe;
import org.bukkit.NamespacedKey;
import org.bukkit.craftbukkit.inventory.CraftRecipe;
import org.bukkit.craftbukkit.inventory.trim.CraftTrimPattern;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.meta.trim.TrimPattern;

public class CraftSmithingTrimRecipe
extends org.bukkit.inventory.SmithingTrimRecipe
implements CraftRecipe {
    private static transient /* synthetic */ String mwPoqHroGr = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftSmithingTrimRecipe(NamespacedKey key, RecipeChoice template, RecipeChoice base, RecipeChoice addition, TrimPattern pattern) {
        super(key, template, base, addition, pattern);
    }

    public CraftSmithingTrimRecipe(NamespacedKey key, RecipeChoice template, RecipeChoice base, RecipeChoice addition, TrimPattern pattern, boolean copyDataComponents) {
        super(key, template, base, addition, pattern, copyDataComponents);
    }

    public static CraftSmithingTrimRecipe fromBukkitRecipe(org.bukkit.inventory.SmithingTrimRecipe recipe) {
        if (recipe instanceof CraftSmithingTrimRecipe) {
            return (CraftSmithingTrimRecipe)recipe;
        }
        CraftSmithingTrimRecipe ret = new CraftSmithingTrimRecipe(recipe.getKey(), recipe.getTemplate(), recipe.getBase(), recipe.getAddition(), recipe.getTrimPattern(), recipe.willCopyDataComponents());
        return ret;
    }

    @Override
    public void addToCraftingManager() {
        SmithingTrimRecipe recipe = new SmithingTrimRecipe(this.toNMS(this.getTemplate(), false), this.toNMS(this.getBase(), false), this.toNMS(this.getAddition(), false), CraftTrimPattern.bukkitToMinecraftHolder(this.getTrimPattern()), this.willCopyDataComponents());
        MinecraftServer.getServer().getRecipeManager().addRecipe(new RecipeHolder<SmithingTrimRecipe>(CraftRecipe.toMinecraft(this.getKey()), recipe));
    }
}

