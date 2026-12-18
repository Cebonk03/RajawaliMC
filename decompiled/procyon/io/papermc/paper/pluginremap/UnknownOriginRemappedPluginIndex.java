// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.pluginremap;

import com.mojang.logging.LogUtils;
import java.util.Iterator;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Map;
import io.papermc.paper.util.Hashing;
import java.util.HashSet;
import java.nio.file.Path;
import java.util.Set;
import org.slf4j.Logger;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(NonNull.class)
final class UnknownOriginRemappedPluginIndex extends RemappedPluginIndex
{
    private static final Logger LOGGER;
    private final Set<String> used;
    
    UnknownOriginRemappedPluginIndex(final Path dir) {
        super(dir, true);
        this.used = new HashSet<String>();
    }
    
    @Override
    Path getIfPresent(final Path in) {
        final String hash = Hashing.sha256(in);
        if (super.state.skippedHashes.contains(hash)) {
            return in;
        }
        final Path path = super.getIfPresent(hash);
        if (path != null) {
            this.used.add(hash);
        }
        return path;
    }
    
    @Override
    Path input(final Path in) {
        final String hash = Hashing.sha256(in);
        this.used.add(hash);
        return super.input(in, hash);
    }
    
    void write(final boolean clean) {
        if (!clean) {
            super.write();
            return;
        }
        final Iterator<Map.Entry<String, String>> it = super.state.hashes.entrySet().iterator();
        while (it.hasNext()) {
            final Map.Entry<String, String> next = it.next();
            if (this.used.contains(next.getKey())) {
                continue;
            }
            it.remove();
            final Path file = this.dir().resolve(next.getValue());
            try {
                Files.deleteIfExists(file);
            }
            catch (final IOException ex) {
                UnknownOriginRemappedPluginIndex.LOGGER.warn("Failed to delete no longer needed cached jar '{}'", file, ex);
            }
        }
        super.write();
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
