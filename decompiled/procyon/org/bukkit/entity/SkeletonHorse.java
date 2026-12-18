// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

public interface SkeletonHorse extends AbstractHorse
{
    boolean isTrapped();
    
    void setTrapped(final boolean p0);
    
    int getTrapTime();
    
    void setTrapTime(final int p0);
    
    @Deprecated
    default boolean isTrap() {
        return this.isTrapped();
    }
    
    @Deprecated
    default void setTrap(final boolean trap) {
        this.setTrapped(trap);
    }
}
