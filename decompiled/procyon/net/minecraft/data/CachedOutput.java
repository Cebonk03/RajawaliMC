// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data;

import java.nio.file.Files;
import java.nio.file.OpenOption;
import net.minecraft.util.FileUtil;
import java.io.IOException;
import com.google.common.hash.HashCode;
import java.nio.file.Path;

public interface CachedOutput
{
    public static final CachedOutput NO_CACHE = (filePath, data, hashCode) -> {
        FileUtil.createDirectoriesSafe(filePath.getParent());
        Files.write(filePath, data, new OpenOption[0]);
    };
    
    void writeIfNeeded(final Path p0, final byte[] p1, final HashCode p2) throws IOException;
}
