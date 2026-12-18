// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.NotNull;
import org.bukkit.DyeColor;
import io.papermc.paper.entity.SchoolableFish;

public interface TropicalFish extends SchoolableFish
{
    @NotNull
    DyeColor getPatternColor();
    
    void setPatternColor(@NotNull final DyeColor p0);
    
    @NotNull
    DyeColor getBodyColor();
    
    void setBodyColor(@NotNull final DyeColor p0);
    
    @NotNull
    Pattern getPattern();
    
    void setPattern(@NotNull final Pattern p0);
    
    public enum Pattern
    {
        KOB, 
        SUNSTREAK, 
        SNOOPER, 
        DASHER, 
        BRINELY, 
        SPOTTY, 
        FLOPPER, 
        STRIPEY, 
        GLITTER, 
        BLOCKFISH, 
        BETTY, 
        CLAYFISH;
    }
}
