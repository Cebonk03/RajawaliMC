/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.loader.library;

import io.papermc.paper.plugin.loader.library.LibraryLoadingException;
import io.papermc.paper.plugin.loader.library.LibraryStore;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface ClassPathLibrary {
    public void register(LibraryStore var1) throws LibraryLoadingException;
}

