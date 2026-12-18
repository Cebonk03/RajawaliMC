// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.view.builder;

import org.bukkit.inventory.Merchant;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.inventory.InventoryView;

@ApiStatus.Experimental
public interface MerchantInventoryViewBuilder<V extends InventoryView> extends InventoryViewBuilder<V>
{
    MerchantInventoryViewBuilder<V> copy();
    
    MerchantInventoryViewBuilder<V> title(final Component p0);
    
    MerchantInventoryViewBuilder<V> merchant(final Merchant p0);
    
    MerchantInventoryViewBuilder<V> checkReachable(final boolean p0);
}
