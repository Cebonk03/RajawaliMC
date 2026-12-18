// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.meta;

import org.jetbrains.annotations.NotNull;
import org.bukkit.block.banner.Pattern;
import java.util.List;

public interface BannerMeta extends ItemMeta
{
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
