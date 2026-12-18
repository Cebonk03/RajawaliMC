// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory.view;

import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.HumanEntity;
import net.minecraft.world.item.trading.Merchant;
import org.bukkit.inventory.view.MerchantView;
import org.bukkit.inventory.MerchantInventory;
import net.minecraft.world.inventory.MerchantMenu;
import org.bukkit.craftbukkit.inventory.CraftInventoryView;

public class CraftMerchantView extends CraftInventoryView<MerchantMenu, MerchantInventory> implements MerchantView
{
    private final Merchant trader;
    
    public CraftMerchantView(final HumanEntity player, final MerchantInventory viewing, final MerchantMenu container, final Merchant trader) {
        super(player, viewing, container);
        this.trader = trader;
    }
    
    @NotNull
    @Override
    public org.bukkit.inventory.Merchant getMerchant() {
        return this.trader.getCraftMerchant();
    }
}
