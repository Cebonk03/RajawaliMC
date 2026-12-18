// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.loader.library.impl;

import io.papermc.paper.plugin.loader.library.LibraryLoadingException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import io.papermc.paper.plugin.loader.library.LibraryStore;
import java.nio.file.Path;
import org.jspecify.annotations.NullMarked;
import io.papermc.paper.plugin.loader.library.ClassPathLibrary;

@NullMarked
public class JarLibrary implements ClassPathLibrary
{
    private final Path path;
    
    public JarLibrary(final Path path) {
        this.path = path;
    }
    
    @Override
    public void register(final LibraryStore store) throws LibraryLoadingException {
        if (Files.notExists(this.path, new LinkOption[0])) {
            throw new LibraryLoadingException("Could not find library at " + String.valueOf(this.path));
        }
        store.addLibrary(this.path);
    }
}
