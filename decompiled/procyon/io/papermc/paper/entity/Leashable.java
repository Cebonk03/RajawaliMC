// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.entity;

import org.jspecify.annotations.NullMarked;
import org.bukkit.entity.Entity;

@NullMarked
public interface Leashable extends Entity
{
    boolean isLeashed();
    
    Entity getLeashHolder() throws IllegalStateException;
    
    boolean setLeashHolder(final Entity p0);
}
