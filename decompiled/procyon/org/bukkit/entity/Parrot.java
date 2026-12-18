// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.NotNull;

public interface Parrot extends Tameable, Sittable
{
    @NotNull
    Variant getVariant();
    
    void setVariant(@NotNull final Variant p0);
    
    boolean isDancing();
    
    public enum Variant
    {
        RED, 
        BLUE, 
        GREEN, 
        CYAN, 
        GRAY;
    }
}
