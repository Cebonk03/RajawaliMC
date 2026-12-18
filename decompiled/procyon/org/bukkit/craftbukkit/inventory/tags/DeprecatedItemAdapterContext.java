// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory.tags;

import org.bukkit.inventory.meta.tags.CustomItemTagContainer;
import org.bukkit.persistence.PersistentDataAdapterContext;
import org.bukkit.inventory.meta.tags.ItemTagAdapterContext;

public final class DeprecatedItemAdapterContext implements ItemTagAdapterContext
{
    private final PersistentDataAdapterContext context;
    
    public DeprecatedItemAdapterContext(final PersistentDataAdapterContext context) {
        this.context = context;
    }
    
    @Override
    public CustomItemTagContainer newTagContainer() {
        return new DeprecatedCustomTagContainer(this.context.newPersistentDataContainer());
    }
}
