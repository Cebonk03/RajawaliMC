// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.loader.library;

import org.jetbrains.annotations.NotNull;
import java.util.ArrayList;
import java.nio.file.Path;
import java.util.List;

public class PaperLibraryStore implements LibraryStore
{
    private final List<Path> paths;
    
    public PaperLibraryStore() {
        this.paths = new ArrayList<Path>();
    }
    
    @Override
    public void addLibrary(@NotNull final Path library) {
        this.paths.add(library);
    }
    
    public List<Path> getPaths() {
        return this.paths;
    }
}
