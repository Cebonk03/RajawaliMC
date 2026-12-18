// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory;

import org.jetbrains.annotations.ApiStatus;
import com.google.common.base.Preconditions;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.recipe.CraftingBookCategory;
import org.bukkit.NamespacedKey;
import org.bukkit.Keyed;

public abstract class CraftingRecipe implements Recipe, Keyed
{
    private final NamespacedKey key;
    private final ItemStack output;
    private String group;
    private CraftingBookCategory category;
    
    protected CraftingRecipe(@NotNull final NamespacedKey key, @NotNull final ItemStack result) {
        this.group = "";
        this.category = CraftingBookCategory.MISC;
        Preconditions.checkArgument(key != null, (Object)"key cannot be null");
        this.key = key;
        this.output = new ItemStack(result);
    }
    
    @NotNull
    @Override
    public NamespacedKey getKey() {
        return this.key;
    }
    
    @NotNull
    @Override
    public ItemStack getResult() {
        return this.output.clone();
    }
    
    @NotNull
    public String getGroup() {
        return this.group;
    }
    
    public void setGroup(@NotNull final String group) {
        Preconditions.checkArgument(group != null, (Object)"group cannot be null");
        this.group = group;
    }
    
    @NotNull
    public CraftingBookCategory getCategory() {
        return this.category;
    }
    
    public void setCategory(@NotNull final CraftingBookCategory category) {
        Preconditions.checkArgument(category != null, (Object)"category cannot be null");
        this.category = category;
    }
    
    @ApiStatus.Internal
    @NotNull
    protected static ItemStack checkResult(@NotNull final ItemStack result) {
        Preconditions.checkArgument(!result.isEmpty(), (Object)"Recipe cannot have an empty result.");
        return result;
    }
}
