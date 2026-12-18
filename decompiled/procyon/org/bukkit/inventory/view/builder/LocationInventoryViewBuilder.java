// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.view.builder;

import org.bukkit.Location;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.inventory.InventoryView;

@ApiStatus.Experimental
public interface LocationInventoryViewBuilder<V extends InventoryView> extends InventoryViewBuilder<V>
{
    LocationInventoryViewBuilder<V> copy();
    
    LocationInventoryViewBuilder<V> title(final Component p0);
    
    LocationInventoryViewBuilder<V> checkReachable(final boolean p0);
    
    LocationInventoryViewBuilder<V> location(final Location p0);
}
