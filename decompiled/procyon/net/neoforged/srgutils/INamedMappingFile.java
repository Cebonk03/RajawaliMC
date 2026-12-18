// 
// Decompiled by Procyon v0.6.0
// 

package net.neoforged.srgutils;

import java.nio.file.Path;
import java.util.List;
import java.io.IOException;
import java.io.InputStream;
import java.io.FileInputStream;
import java.io.File;

public interface INamedMappingFile
{
    default INamedMappingFile load(final File path) throws IOException {
        try (final InputStream in = new FileInputStream(path)) {
            return load(in);
        }
    }
    
    default INamedMappingFile load(final InputStream in) throws IOException {
        return InternalUtils.loadNamed(in);
    }
    
    List<String> getNames();
    
    IMappingFile getMap(final String p0, final String p1);
    
    default void write(final Path path, final IMappingFile.Format format) throws IOException {
        this.write(path, format, (String[])this.getNames().toArray(new String[this.getNames().size()]));
    }
    
    void write(final Path p0, final IMappingFile.Format p1, final String... p2) throws IOException;
}
