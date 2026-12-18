// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.packs.resources;

import java.io.IOException;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.io.InputStream;
import java.nio.file.Path;

@FunctionalInterface
public interface IoSupplier<T>
{
    default IoSupplier<InputStream> create(final Path path) {
        return () -> Files.newInputStream(path, new OpenOption[0]);
    }
    
    default IoSupplier<InputStream> create(final ZipFile zipFile, final ZipEntry zipEntry) {
        return () -> zipFile.getInputStream(zipEntry);
    }
    
    T get() throws IOException;
}
