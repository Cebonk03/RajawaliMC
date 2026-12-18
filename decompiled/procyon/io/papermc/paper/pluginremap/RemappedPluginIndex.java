// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.pluginremap;

import java.util.HashSet;
import java.util.Set;
import com.google.gson.GsonBuilder;
import com.mojang.logging.LogUtils;
import java.io.BufferedWriter;
import org.spongepowered.configurate.loader.AtomicFiles;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Map;
import java.util.function.Function;
import io.papermc.paper.util.Hashing;
import java.util.HashMap;
import java.util.List;
import java.util.Iterator;
import java.io.BufferedReader;
import io.papermc.paper.util.MappingEnvironment;
import java.io.Reader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.attribute.FileAttribute;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import com.google.gson.Gson;
import org.slf4j.Logger;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(NonNull.class)
class RemappedPluginIndex
{
    private static final Logger LOGGER;
    private static final Gson GSON;
    private static final String INDEX_FILE_NAME = "index.json";
    protected final State state;
    private final Path dir;
    private final Path indexFile;
    private final boolean handleDuplicateFileNames;
    
    RemappedPluginIndex(final Path dir, final boolean handleDuplicateFileNames) {
        this.dir = dir;
        this.handleDuplicateFileNames = handleDuplicateFileNames;
        if (!Files.exists(this.dir, new LinkOption[0])) {
            try {
                Files.createDirectories(this.dir, (FileAttribute<?>[])new FileAttribute[0]);
            }
            catch (final IOException ex) {
                throw new UncheckedIOException(ex);
            }
        }
        this.indexFile = dir.resolve("index.json");
        if (Files.isRegularFile(this.indexFile, new LinkOption[0])) {
            this.state = this.readIndex();
        }
        else {
            this.state = new State();
        }
    }
    
    private State readIndex() {
        State state;
        try (final BufferedReader reader = Files.newBufferedReader(this.indexFile)) {
            state = RemappedPluginIndex.GSON.fromJson(reader, State.class);
        }
        catch (final Exception ex) {
            throw new RuntimeException("Failed to read index file '" + String.valueOf(this.indexFile), (Throwable)ex);
        }
        if (!state.mappingsHash.equals(MappingEnvironment.mappingsHash())) {
            for (final String fileName : state.hashes.values()) {
                final Path path = this.dir.resolve(fileName);
                try {
                    Files.deleteIfExists(path);
                }
                catch (final IOException ex2) {
                    throw new UncheckedIOException("Failed to delete no longer needed file '" + String.valueOf(path), ex2);
                }
            }
            return new State();
        }
        return state;
    }
    
    Path dir() {
        return this.dir;
    }
    
    List<Path> getAllIfPresent(final List<Path> paths) {
        final Map<Path, String> hashCache = new HashMap<Path, String>();
        Path path = null;
        final Function<Path, String> inputFileHash = (Function<Path, String>)(path -> hashCache.computeIfAbsent(path, Hashing::sha256));
        final Iterator<Map.Entry<String, String>> iterator = this.state.hashes.entrySet().iterator();
        while (iterator.hasNext()) {
            final Map.Entry<String, String> entry = iterator.next();
            final String inputHash = entry.getKey();
            final String fileName = entry.getValue();
            if (paths.stream().anyMatch(path -> inputFileHash.apply(path).equals(inputHash))) {
                continue;
            }
            iterator.remove();
            final Path filePath = this.dir.resolve(fileName);
            try {
                Files.deleteIfExists(filePath);
            }
            catch (final IOException ex) {
                throw new UncheckedIOException("Failed to delete no longer needed file '" + String.valueOf(filePath), ex);
            }
        }
        this.state.skippedHashes.removeIf(hash -> paths.stream().noneMatch(path -> inputFileHash.apply(path).equals(hash)));
        final List<Path> ret = new ArrayList<Path>();
        final Iterator<Path> iterator2 = paths.iterator();
        while (iterator2.hasNext()) {
            path = iterator2.next();
            final String inputHash2 = inputFileHash.apply(path);
            if (this.state.skippedHashes.contains(inputHash2)) {
                ret.add(path);
            }
            else {
                final Path cached = this.getIfPresent(inputHash2);
                if (cached == null) {
                    return null;
                }
                ret.add(cached);
            }
        }
        return ret;
    }
    
    private String createCachedFileName(final Path in) {
        if (this.handleDuplicateFileNames) {
            final String fileName = in.getFileName().toString();
            final int i = fileName.lastIndexOf(".jar");
            return fileName.substring(0, i) + "-" + System.currentTimeMillis() + ".jar";
        }
        return in.getFileName().toString();
    }
    
    Path getIfPresent(final Path in) {
        final String inHash = Hashing.sha256(in);
        if (this.state.skippedHashes.contains(inHash)) {
            return in;
        }
        return this.getIfPresent(inHash);
    }
    
    protected Path getIfPresent(final String inHash) {
        final String fileName = this.state.hashes.get(inHash);
        if (fileName == null) {
            return null;
        }
        final Path path = this.dir.resolve(fileName);
        if (Files.exists(path, new LinkOption[0])) {
            return path;
        }
        return null;
    }
    
    Path input(final Path in) {
        return this.input(in, Hashing.sha256(in));
    }
    
    void skip(final Path in) {
        this.state.skippedHashes.add(Hashing.sha256(in));
    }
    
    protected Path input(final Path in, final String hashString) {
        final String name = this.createCachedFileName(in);
        this.state.hashes.put(hashString, name);
        return this.dir.resolve(name);
    }
    
    void write() {
        try (final BufferedWriter writer = AtomicFiles.atomicBufferedWriter(this.indexFile, StandardCharsets.UTF_8)) {
            RemappedPluginIndex.GSON.toJson(this.state, writer);
        }
        catch (final IOException ex) {
            RemappedPluginIndex.LOGGER.warn("Failed to write index file '{}'", this.indexFile, ex);
        }
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        GSON = new GsonBuilder().setPrettyPrinting().create();
    }
    
    static final class State
    {
        final Map<String, String> hashes;
        final Set<String> skippedHashes;
        private final String mappingsHash;
        
        State() {
            this.hashes = new HashMap<String, String>();
            this.skippedHashes = new HashSet<String>();
            this.mappingsHash = MappingEnvironment.mappingsHash();
        }
    }
}
