/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.pluginremap;

import com.mojang.logging.LogUtils;
import io.papermc.paper.pluginremap.RemappedPluginIndex;
import io.papermc.paper.util.Hashing;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.framework.qual.DefaultQualifier;
import org.slf4j.Logger;

@DefaultQualifier(value=NonNull.class)
final class UnknownOriginRemappedPluginIndex
extends RemappedPluginIndex {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final Set<String> used = new HashSet<String>();
    private static transient /* synthetic */ String wWJJseyxUi = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    UnknownOriginRemappedPluginIndex(Path dir) {
        super(dir, true);
    }

    @Override
    @Nullable Path getIfPresent(Path in) {
        String hash = Hashing.sha256(in);
        if (this.state.skippedHashes.contains(hash)) {
            return in;
        }
        @Nullable Path path = super.getIfPresent(hash);
        if (path != null) {
            this.used.add(hash);
        }
        return path;
    }

    @Override
    Path input(Path in) {
        String hash = Hashing.sha256(in);
        this.used.add(hash);
        return super.input(in, hash);
    }

    void write(boolean clean) {
        if (!clean) {
            super.write();
            return;
        }
        Iterator<Map.Entry<String, String>> it = this.state.hashes.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, String> next = it.next();
            if (this.used.contains(next.getKey())) continue;
            it.remove();
            Path file = this.dir().resolve(next.getValue());
            try {
                Files.deleteIfExists(file);
            }
            catch (IOException ex) {
                LOGGER.warn("Failed to delete no longer needed cached jar '{}'", (Object)file, (Object)ex);
            }
        }
        super.write();
    }
}

