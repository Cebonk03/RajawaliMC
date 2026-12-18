// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.NotNull;
import org.bukkit.Art;

public interface Painting extends Hanging
{
    @NotNull
    Art getArt();
    
    boolean setArt(@NotNull final Art p0);
    
    boolean setArt(@NotNull final Art p0, final boolean p1);
}
