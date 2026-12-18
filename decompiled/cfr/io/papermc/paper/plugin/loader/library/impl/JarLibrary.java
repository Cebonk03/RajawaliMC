/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.loader.library.impl;

import io.papermc.paper.plugin.loader.library.ClassPathLibrary;
import io.papermc.paper.plugin.loader.library.LibraryLoadingException;
import io.papermc.paper.plugin.loader.library.LibraryStore;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class JarLibrary
implements ClassPathLibrary {
    private final Path path;
    private static transient /* synthetic */ String OfTvrtZzTv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public JarLibrary(Path path) {
        this.path = path;
    }

    @Override
    public void register(LibraryStore store) throws LibraryLoadingException {
        if (Files.notExists(this.path, new LinkOption[0])) {
            throw new LibraryLoadingException("Could not find library at " + String.valueOf(this.path));
        }
        store.addLibrary(this.path);
    }
}

