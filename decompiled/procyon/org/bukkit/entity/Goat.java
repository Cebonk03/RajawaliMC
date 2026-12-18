// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.NotNull;

public interface Goat extends Animals
{
    boolean hasLeftHorn();
    
    void setLeftHorn(final boolean p0);
    
    boolean hasRightHorn();
    
    void setRightHorn(final boolean p0);
    
    boolean isScreaming();
    
    void setScreaming(final boolean p0);
    
    void ram(@NotNull final LivingEntity p0);
}
