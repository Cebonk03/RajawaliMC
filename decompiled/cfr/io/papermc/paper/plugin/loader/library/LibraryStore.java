/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.loader.library;

import java.nio.file.Path;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Internal
public interface LibraryStore {
    public void addLibrary(Path var1);
}

