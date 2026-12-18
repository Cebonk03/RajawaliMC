// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory;

import org.bukkit.util.NumberConversions;
import org.bukkit.Material;
import org.jetbrains.annotations.Nullable;
import java.util.Iterator;
import com.google.common.base.Preconditions;
import java.util.ArrayList;
import org.jetbrains.annotations.NotNull;
import java.util.List;

public class MerchantRecipe implements Recipe
{
    private ItemStack result;
    private List<ItemStack> ingredients;
    private int uses;
    private int maxUses;
    private boolean experienceReward;
    private int specialPrice;
    private int demand;
    private int villagerExperience;
    private float priceMultiplier;
    private boolean ignoreDiscounts;
    
    public MerchantRecipe(@NotNull final ItemStack result, final int maxUses) {
        this(result, 0, maxUses, false);
    }
    
    public MerchantRecipe(@NotNull final ItemStack result, final int uses, final int maxUses, final boolean experienceReward) {
        this(result, uses, maxUses, experienceReward, 0, 0.0f, 0, 0);
    }
    
    public MerchantRecipe(@NotNull final ItemStack result, final int uses, final int maxUses, final boolean experienceReward, final int villagerExperience, final float priceMultiplier) {
        this(result, uses, maxUses, experienceReward, villagerExperience, priceMultiplier, 0, 0);
    }
    
    public MerchantRecipe(@NotNull final ItemStack result, final int uses, final int maxUses, final boolean experienceReward, final int villagerExperience, final float priceMultiplier, final int demand, final int specialPrice) {
        this(result, uses, maxUses, experienceReward, villagerExperience, priceMultiplier, demand, specialPrice, false);
    }
    
    public MerchantRecipe(@NotNull final ItemStack result, final int uses, final int maxUses, final boolean experienceReward, final int villagerExperience, final float priceMultiplier, final boolean ignoreDiscounts) {
        this(result, uses, maxUses, experienceReward, villagerExperience, priceMultiplier, 0, 0, ignoreDiscounts);
    }
    
    public MerchantRecipe(@NotNull final ItemStack result, final int uses, final int maxUses, final boolean experienceReward, final int villagerExperience, final float priceMultiplier, final int demand, final int specialPrice, final boolean ignoreDiscounts) {
        this.ingredients = new ArrayList<ItemStack>();
        Preconditions.checkArgument(!result.isEmpty(), (Object)"Recipe cannot have an empty result.");
        this.ignoreDiscounts = ignoreDiscounts;
        this.result = result;
        this.uses = uses;
        this.maxUses = maxUses;
        this.experienceReward = experienceReward;
        this.villagerExperience = villagerExperience;
        this.priceMultiplier = priceMultiplier;
        this.demand = demand;
        this.specialPrice = specialPrice;
    }
    
    public MerchantRecipe(@NotNull final MerchantRecipe recipe) {
        this(recipe.result.clone(), recipe.uses, recipe.maxUses, recipe.experienceReward, recipe.villagerExperience, recipe.priceMultiplier, recipe.demand, recipe.specialPrice, recipe.ignoreDiscounts);
        this.setIngredients(recipe.ingredients);
    }
    
    @NotNull
    @Override
    public ItemStack getResult() {
        return this.result.clone();
    }
    
    public void addIngredient(@NotNull final ItemStack item) {
        Preconditions.checkState(this.ingredients.size() < 2, (Object)"MerchantRecipe can only have maximum 2 ingredients");
        Preconditions.checkArgument(!item.isEmpty(), (Object)"Recipe cannot have an empty itemstack ingredient.");
        this.ingredients.add(item.clone());
    }
    
    public void removeIngredient(final int index) {
        this.ingredients.remove(index);
    }
    
    public void setIngredients(@NotNull final List<ItemStack> ingredients) {
        Preconditions.checkState(ingredients.size() <= 2, (Object)"MerchantRecipe can only have maximum 2 ingredients");
        this.ingredients = new ArrayList<ItemStack>();
        for (final ItemStack item : ingredients) {
            Preconditions.checkArgument(!item.isEmpty(), (Object)"Recipe cannot have an empty itemstack ingredient.");
            this.ingredients.add(item.clone());
        }
    }
    
    @NotNull
    public List<ItemStack> getIngredients() {
        final List<ItemStack> copy = new ArrayList<ItemStack>();
        for (final ItemStack item : this.ingredients) {
            copy.add(item.clone());
        }
        return copy;
    }
    
    @Nullable
    public ItemStack getAdjustedIngredient1() {
        if (this.ingredients.isEmpty()) {
            return null;
        }
        final ItemStack firstIngredient = this.ingredients.get(0).clone();
        this.adjust(firstIngredient);
        return firstIngredient;
    }
    
    public void adjust(@Nullable final ItemStack itemStack) {
        if (itemStack == null || itemStack.getType() == Material.AIR || itemStack.getAmount() <= 0) {
            return;
        }
        final int amount = itemStack.getAmount();
        final int demandAdjustment = Math.max(0, NumberConversions.floor(amount * this.getDemand() * this.getPriceMultiplier()));
        itemStack.setAmount(Math.max(1, Math.min(itemStack.getMaxStackSize(), amount + demandAdjustment + this.getSpecialPrice())));
    }
    
    public int getDemand() {
        return this.demand;
    }
    
    public void setDemand(final int demand) {
        this.demand = demand;
    }
    
    public int getSpecialPrice() {
        return this.specialPrice;
    }
    
    public void setSpecialPrice(final int specialPrice) {
        this.specialPrice = specialPrice;
    }
    
    public int getUses() {
        return this.uses;
    }
    
    public void setUses(final int uses) {
        this.uses = uses;
    }
    
    public int getMaxUses() {
        return this.maxUses;
    }
    
    public void setMaxUses(final int maxUses) {
        this.maxUses = maxUses;
    }
    
    public boolean hasExperienceReward() {
        return this.experienceReward;
    }
    
    public void setExperienceReward(final boolean flag) {
        this.experienceReward = flag;
    }
    
    public int getVillagerExperience() {
        return this.villagerExperience;
    }
    
    public void setVillagerExperience(final int villagerExperience) {
        this.villagerExperience = villagerExperience;
    }
    
    public float getPriceMultiplier() {
        return this.priceMultiplier;
    }
    
    public void setPriceMultiplier(final float priceMultiplier) {
        this.priceMultiplier = priceMultiplier;
    }
    
    public boolean shouldIgnoreDiscounts() {
        return this.ignoreDiscounts;
    }
    
    public void setIgnoreDiscounts(final boolean ignoreDiscounts) {
        this.ignoreDiscounts = ignoreDiscounts;
    }
}
