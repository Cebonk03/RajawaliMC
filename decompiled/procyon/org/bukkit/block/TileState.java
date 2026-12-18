// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block;

import io.papermc.paper.persistence.PersistentDataContainerView;
import org.jetbrains.annotations.NotNull;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataHolder;

public interface TileState extends BlockState, PersistentDataHolder
{
    @NotNull
    PersistentDataContainer getPersistentDataContainer();
    
    boolean isSnapshot();
}
