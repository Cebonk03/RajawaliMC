// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import java.util.List;
import net.minecraft.core.component.DataComponentExactPredicate;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.core.component.DataComponentMap;
import com.google.common.base.Preconditions;
import java.util.Optional;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.Items;
import org.bukkit.inventory.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import org.bukkit.inventory.MerchantRecipe;

public class CraftMerchantRecipe extends MerchantRecipe
{
    private final MerchantOffer handle;
    
    public CraftMerchantRecipe(final MerchantOffer merchantRecipe) {
        super(CraftItemStack.asBukkitCopy(merchantRecipe.result), 0);
        this.handle = merchantRecipe;
        this.addIngredient(CraftItemStack.asBukkitCopy(merchantRecipe.baseCostA.itemStack()));
        merchantRecipe.costB.ifPresent(costB -> this.addIngredient(CraftItemStack.asBukkitCopy(costB.itemStack())));
    }
    
    @Deprecated
    public CraftMerchantRecipe(final ItemStack result, final int uses, final int maxUses, final boolean experienceReward, final int experience, final float priceMultiplier) {
        this(result, uses, maxUses, experienceReward, experience, priceMultiplier, 0, 0, false);
    }
    
    public CraftMerchantRecipe(final ItemStack result, final int uses, final int maxUses, final boolean experienceReward, final int experience, final float priceMultiplier, final boolean ignoreDiscounts) {
        this(result, uses, maxUses, experienceReward, experience, priceMultiplier, 0, 0, ignoreDiscounts);
    }
    
    public CraftMerchantRecipe(final ItemStack result, final int uses, final int maxUses, final boolean experienceReward, final int experience, final float priceMultiplier, final int demand, final int specialPrice) {
        this(result, uses, maxUses, experienceReward, experience, priceMultiplier, demand, specialPrice, false);
    }
    
    public CraftMerchantRecipe(final ItemStack result, final int uses, final int maxUses, final boolean experienceReward, final int experience, final float priceMultiplier, final int demand, final int specialPrice, final boolean ignoreDiscounts) {
        super(result, uses, maxUses, experienceReward, experience, priceMultiplier, demand, specialPrice, ignoreDiscounts);
        this.handle = new MerchantOffer(new ItemCost(Items.AIR), Optional.empty(), CraftItemStack.asNMSCopy(result), uses, maxUses, experience, priceMultiplier, demand, ignoreDiscounts, this);
        this.setSpecialPrice(specialPrice);
        this.setExperienceReward(experienceReward);
    }
    
    @Override
    public int getSpecialPrice() {
        return this.handle.getSpecialPriceDiff();
    }
    
    @Override
    public void setSpecialPrice(final int specialPrice) {
        this.handle.specialPriceDiff = specialPrice;
    }
    
    @Override
    public int getDemand() {
        return this.handle.demand;
    }
    
    @Override
    public void setDemand(final int demand) {
        this.handle.demand = demand;
    }
    
    @Override
    public int getUses() {
        return this.handle.uses;
    }
    
    @Override
    public void setUses(final int uses) {
        this.handle.uses = uses;
    }
    
    @Override
    public int getMaxUses() {
        return this.handle.maxUses;
    }
    
    @Override
    public void setMaxUses(final int maxUses) {
        this.handle.maxUses = maxUses;
    }
    
    @Override
    public boolean hasExperienceReward() {
        return this.handle.rewardExp;
    }
    
    @Override
    public void setExperienceReward(final boolean flag) {
        this.handle.rewardExp = flag;
    }
    
    @Override
    public int getVillagerExperience() {
        return this.handle.xp;
    }
    
    @Override
    public void setVillagerExperience(final int villagerExperience) {
        this.handle.xp = villagerExperience;
    }
    
    @Override
    public float getPriceMultiplier() {
        return this.handle.priceMultiplier;
    }
    
    @Override
    public void setPriceMultiplier(final float priceMultiplier) {
        this.handle.priceMultiplier = priceMultiplier;
    }
    
    @Override
    public boolean shouldIgnoreDiscounts() {
        return this.handle.ignoreDiscounts;
    }
    
    @Override
    public void setIgnoreDiscounts(final boolean ignoreDiscounts) {
        this.handle.ignoreDiscounts = ignoreDiscounts;
    }
    
    public MerchantOffer toMinecraft() {
        final List<ItemStack> ingredients = this.getIngredients();
        Preconditions.checkState(!ingredients.isEmpty(), (Object)"No offered ingredients");
        final net.minecraft.world.item.ItemStack baseCostA = CraftItemStack.asNMSCopy(ingredients.get(0));
        final DataComponentExactPredicate baseCostAPredicate = DataComponentExactPredicate.allOf(PatchedDataComponentMap.fromPatch(DataComponentMap.EMPTY, baseCostA.getComponentsPatch()));
        this.handle.baseCostA = new ItemCost(baseCostA.getItemHolder(), baseCostA.getCount(), baseCostAPredicate, baseCostA);
        if (ingredients.size() > 1) {
            final net.minecraft.world.item.ItemStack costB = CraftItemStack.asNMSCopy(ingredients.get(1));
            final DataComponentExactPredicate costBPredicate = DataComponentExactPredicate.allOf(PatchedDataComponentMap.fromPatch(DataComponentMap.EMPTY, costB.getComponentsPatch()));
            this.handle.costB = Optional.of(new ItemCost(costB.getItemHolder(), costB.getCount(), costBPredicate, costB));
        }
        else {
            this.handle.costB = Optional.empty();
        }
        return this.handle;
    }
    
    public static CraftMerchantRecipe fromBukkit(final MerchantRecipe recipe) {
        if (recipe instanceof final CraftMerchantRecipe craftMerchantRecipe) {
            return craftMerchantRecipe;
        }
        final CraftMerchantRecipe craft = new CraftMerchantRecipe(recipe.getResult(), recipe.getUses(), recipe.getMaxUses(), recipe.hasExperienceReward(), recipe.getVillagerExperience(), recipe.getPriceMultiplier(), recipe.getDemand(), recipe.getSpecialPrice(), recipe.shouldIgnoreDiscounts());
        craft.setIngredients(recipe.getIngredients());
        return craft;
    }
}
