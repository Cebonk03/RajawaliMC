// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.commons.io.filefilter;

import java.nio.file.FileVisitResult;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.Path;
import java.io.File;
import java.nio.file.PathMatcher;
import org.apache.commons.io.file.PathFilter;
import java.io.FilenameFilter;
import java.io.FileFilter;

public interface IOFileFilter extends FileFilter, FilenameFilter, PathFilter, PathMatcher
{
    public static final String[] EMPTY_STRING_ARRAY = new String[0];
    
    boolean accept(final File p0);
    
    boolean accept(final File p0, final String p1);
    
    default FileVisitResult accept(final Path path, final BasicFileAttributes attributes) {
        return AbstractFileFilter.toDefaultFileVisitResult(path != null && this.accept(path.toFile()));
    }
    
    default IOFileFilter and(final IOFileFilter fileFilter) {
        return (IOFileFilter)new AndFileFilter(this, fileFilter);
    }
    
    default boolean matches(final Path path) {
        return this.accept(path, null) != FileVisitResult.TERMINATE;
    }
    
    default IOFileFilter negate() {
        return (IOFileFilter)new NotFileFilter(this);
    }
    
    default IOFileFilter or(final IOFileFilter fileFilter) {
        return (IOFileFilter)new OrFileFilter(this, fileFilter);
    }
}
