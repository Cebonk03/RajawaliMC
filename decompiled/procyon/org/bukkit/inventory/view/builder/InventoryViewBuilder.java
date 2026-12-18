// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.view.builder;

import org.bukkit.entity.HumanEntity;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.inventory.InventoryView;

@ApiStatus.Experimental
public interface InventoryViewBuilder<V extends InventoryView>
{
    InventoryViewBuilder<V> copy();
    
    InventoryViewBuilder<V> title(final Component p0);
    
    V build(final HumanEntity p0);
}
