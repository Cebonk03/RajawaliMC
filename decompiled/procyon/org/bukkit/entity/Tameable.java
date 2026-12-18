// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.Nullable;
import java.util.UUID;

public interface Tameable extends Animals
{
    boolean isTamed();
    
    void setTamed(final boolean p0);
    
    @Nullable
    UUID getOwnerUniqueId();
    
    @Nullable
    AnimalTamer getOwner();
    
    void setOwner(@Nullable final AnimalTamer p0);
}
