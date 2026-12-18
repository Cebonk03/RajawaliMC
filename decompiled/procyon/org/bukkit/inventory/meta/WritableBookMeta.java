// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.meta;

import java.util.List;
import org.jetbrains.annotations.NotNull;

public interface WritableBookMeta extends ItemMeta
{
    boolean hasPages();
    
    @NotNull
    String getPage(final int p0);
    
    void setPage(final int p0, @NotNull final String p1);
    
    @NotNull
    List<String> getPages();
    
    void setPages(@NotNull final List<String> p0);
    
    void setPages(@NotNull final String... p0);
    
    void addPage(@NotNull final String... p0);
    
    int getPageCount();
    
    @NotNull
    WritableBookMeta clone();
}
