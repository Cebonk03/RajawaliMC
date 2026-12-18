// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.loader.library;

import org.jspecify.annotations.NullMarked;

@NullMarked
public interface ClassPathLibrary
{
    void register(final LibraryStore p0) throws LibraryLoadingException;
}
