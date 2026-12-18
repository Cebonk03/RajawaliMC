// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.FileSystemAlreadyExistsException;
import java.nio.file.FileSystems;
import java.util.Collections;
import java.nio.file.FileSystemNotFoundException;
import java.nio.file.Paths;
import java.nio.file.Path;
import java.net.URI;
import org.slf4j.Logger;

public class FileSystemUtil
{
    private static final Logger LOGGER;
    
    public static Path safeGetPath(final URI uri) throws IOException {
        try {
            return Paths.get(uri);
        }
        catch (final FileSystemNotFoundException ex) {}
        catch (final Throwable var4) {
            FileSystemUtil.LOGGER.warn("Unable to get path for: {}", uri, var4);
        }
        try {
            FileSystems.newFileSystem(uri, Collections.emptyMap());
        }
        catch (final FileSystemAlreadyExistsException ex2) {}
        return Paths.get(uri);
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
