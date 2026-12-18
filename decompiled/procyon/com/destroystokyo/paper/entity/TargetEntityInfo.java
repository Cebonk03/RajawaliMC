// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.entity;

import org.jetbrains.annotations.NotNull;
import org.bukkit.util.Vector;
import org.bukkit.entity.Entity;

@Deprecated(forRemoval = true, since = "1.19.3")
public class TargetEntityInfo
{
    private final Entity entity;
    private final Vector hitVec;
    
    public TargetEntityInfo(@NotNull final Entity entity, @NotNull final Vector hitVec) {
        this.entity = entity;
        this.hitVec = hitVec;
    }
    
    @NotNull
    public Entity getEntity() {
        return this.entity;
    }
    
    @NotNull
    public Vector getHitVector() {
        return this.hitVec;
    }
}
