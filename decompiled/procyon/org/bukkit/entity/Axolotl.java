// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.NotNull;
import io.papermc.paper.entity.Bucketable;

public interface Axolotl extends Animals, Bucketable
{
    boolean isPlayingDead();
    
    void setPlayingDead(final boolean p0);
    
    @NotNull
    Variant getVariant();
    
    void setVariant(@NotNull final Variant p0);
    
    public enum Variant
    {
        LUCY, 
        WILD, 
        GOLD, 
        CYAN, 
        BLUE;
    }
}
