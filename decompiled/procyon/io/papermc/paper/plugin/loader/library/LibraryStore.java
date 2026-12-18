// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.loader.library;

import java.nio.file.Path;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Internal
public interface LibraryStore
{
    void addLibrary(final Path p0);
}
