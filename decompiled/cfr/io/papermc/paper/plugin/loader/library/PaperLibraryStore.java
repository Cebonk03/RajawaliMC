/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.loader.library;

import io.papermc.paper.plugin.loader.library.LibraryStore;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.NotNull;

public class PaperLibraryStore
implements LibraryStore {
    private final List<Path> paths = new ArrayList<Path>();
    private static transient /* synthetic */ String KTfuwjyrHB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public void addLibrary(@NotNull Path library) {
        this.paths.add(library);
    }

    public List<Path> getPaths() {
        return this.paths;
    }
}

