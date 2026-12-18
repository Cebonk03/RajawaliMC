// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.persistence;

import io.papermc.paper.persistence.PersistentDataContainerView;
import org.jetbrains.annotations.NotNull;
import io.papermc.paper.persistence.PersistentDataViewHolder;

public interface PersistentDataHolder extends PersistentDataViewHolder
{
    @NotNull
    PersistentDataContainer getPersistentDataContainer();
}
