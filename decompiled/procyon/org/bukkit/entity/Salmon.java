// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.NotNull;
import io.papermc.paper.entity.SchoolableFish;

public interface Salmon extends SchoolableFish
{
    @NotNull
    Variant getVariant();
    
    void setVariant(@NotNull final Variant p0);
    
    public enum Variant
    {
        SMALL, 
        MEDIUM, 
        LARGE;
    }
}
