// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block;

import org.bukkit.block.banner.Pattern;
import java.util.List;
import org.jetbrains.annotations.NotNull;
import org.bukkit.DyeColor;
import org.bukkit.Nameable;

public interface Banner extends TileState, Nameable
{
    @NotNull
    DyeColor getBaseColor();
    
    void setBaseColor(@NotNull final DyeColor p0);
    
    @NotNull
    List<Pattern> getPatterns();
    
    void setPatterns(@NotNull final List<Pattern> p0);
    
    void addPattern(@NotNull final Pattern p0);
    
    @NotNull
    Pattern getPattern(final int p0);
    
    @NotNull
    Pattern removePattern(final int p0);
    
    void setPattern(final int p0, @NotNull final Pattern p1);
    
    int numberOfPatterns();
}
