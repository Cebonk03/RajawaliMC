// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block;

import org.jetbrains.annotations.NotNull;
import java.util.List;
import org.bukkit.entity.Entity;

public interface EntityBlockStorage<T extends Entity> extends TileState
{
    boolean isFull();
    
    int getEntityCount();
    
    int getMaxEntities();
    
    void setMaxEntities(final int p0);
    
    @NotNull
    List<T> releaseEntities();
    
    void addEntity(@NotNull final T p0);
    
    void clearEntities();
}
