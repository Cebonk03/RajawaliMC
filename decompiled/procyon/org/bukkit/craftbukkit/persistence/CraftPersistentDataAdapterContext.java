// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.persistence;

import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataAdapterContext;

public final class CraftPersistentDataAdapterContext implements PersistentDataAdapterContext
{
    private final CraftPersistentDataTypeRegistry registry;
    
    public CraftPersistentDataAdapterContext(final CraftPersistentDataTypeRegistry registry) {
        this.registry = registry;
    }
    
    @Override
    public CraftPersistentDataContainer newPersistentDataContainer() {
        return new CraftPersistentDataContainer(this.registry);
    }
}
