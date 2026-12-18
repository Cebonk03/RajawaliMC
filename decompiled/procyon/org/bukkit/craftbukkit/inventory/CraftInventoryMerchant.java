// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import net.minecraft.world.item.trading.MerchantOffer;
import org.bukkit.inventory.MerchantRecipe;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.MerchantContainer;
import net.minecraft.world.item.trading.Merchant;
import org.bukkit.inventory.MerchantInventory;

public class CraftInventoryMerchant extends CraftInventory implements MerchantInventory
{
    private final Merchant merchant;
    
    public CraftInventoryMerchant(final Merchant merchant, final MerchantContainer inventory) {
        super(inventory);
        this.merchant = merchant;
    }
    
    @Override
    public int getSelectedRecipeIndex() {
        return this.getInventory().selectionHint;
    }
    
    @Override
    public MerchantRecipe getSelectedRecipe() {
        final MerchantOffer nmsRecipe = this.getInventory().getActiveOffer();
        return (nmsRecipe == null) ? null : nmsRecipe.asBukkit();
    }
    
    @Override
    public MerchantContainer getInventory() {
        return (MerchantContainer)super.inventory;
    }
    
    @Override
    public org.bukkit.inventory.Merchant getMerchant() {
        return this.merchant.getCraftMerchant();
    }
}
