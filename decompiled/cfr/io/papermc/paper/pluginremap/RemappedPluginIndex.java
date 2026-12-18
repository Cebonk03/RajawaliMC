/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.pluginremap;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.logging.LogUtils;
import io.papermc.paper.util.Hashing;
import io.papermc.paper.util.MappingEnvironment;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.framework.qual.DefaultQualifier;
import org.slf4j.Logger;
import org.spongepowered.configurate.loader.AtomicFiles;

@DefaultQualifier(value=NonNull.class)
class RemappedPluginIndex {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String INDEX_FILE_NAME = "index.json";
    protected final State state;
    private final Path dir;
    private final Path indexFile;
    private final boolean handleDuplicateFileNames;
    private static transient /* synthetic */ String MwJAEtKPZk = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    RemappedPluginIndex(Path dir, boolean handleDuplicateFileNames) {
        this.dir = dir;
        this.handleDuplicateFileNames = handleDuplicateFileNames;
        if (!Files.exists(this.dir, new LinkOption[0])) {
            try {
                Files.createDirectories(this.dir, new FileAttribute[0]);
            }
            catch (IOException ex) {
                throw new UncheckedIOException(ex);
            }
        }
        this.indexFile = dir.resolve(INDEX_FILE_NAME);
        this.state = Files.isRegularFile(this.indexFile, new LinkOption[0]) ? this.readIndex() : new State();
    }

    private State readIndex() {
        State state;
        try (BufferedReader reader = Files.newBufferedReader(this.indexFile);){
            state = GSON.fromJson((Reader)reader, State.class);
        }
        catch (Exception ex) {
            throw new RuntimeException("Failed to read index file '" + String.valueOf(this.indexFile) + "'", ex);
        }
        if (!state.mappingsHash.equals(MappingEnvironment.mappingsHash())) {
            for (String fileName : state.hashes.values()) {
                Path path = this.dir.resolve(fileName);
                try {
                    Files.deleteIfExists(path);
                }
                catch (IOException ex) {
                    throw new UncheckedIOException("Failed to delete no longer needed file '" + String.valueOf(path) + "'", ex);
                }
            }
            return new State();
        }
        return state;
    }

    Path dir() {
        return this.dir;
    }

    @Nullable List<Path> getAllIfPresent(List<Path> paths) {
        HashMap hashCache = new HashMap();
        Function<Path, String> inputFileHash = path -> hashCache.computeIfAbsent(path, Hashing::sha256);
        Iterator<Map.Entry<String, String>> iterator = this.state.hashes.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, String> entry = iterator.next();
            String inputHash = entry.getKey();
            String fileName = entry.getValue();
            if (paths.stream().anyMatch(path -> ((String)inputFileHash.apply((Path)path)).equals(inputHash))) continue;
            iterator.remove();
            Path filePath = this.dir.resolve(fileName);
            try {
                Files.deleteIfExists(filePath);
            }
            catch (IOException ex) {
                throw new UncheckedIOException("Failed to delete no longer needed file '" + String.valueOf(filePath) + "'", ex);
            }
        }
        this.state.skippedHashes.removeIf(hash -> paths.stream().noneMatch(path -> ((String)inputFileHash.apply((Path)path)).equals(hash)));
        ArrayList<Path> ret = new ArrayList<Path>();
        for (Path path2 : paths) {
            String inputHash = inputFileHash.apply(path2);
            if (this.state.skippedHashes.contains(inputHash)) {
                ret.add(path2);
                continue;
            }
            @Nullable Path cached = this.getIfPresent(inputHash);
            if (cached == null) {
                return null;
            }
            ret.add(cached);
        }
        return ret;
    }

    private String createCachedFileName(Path in) {
        if (this.handleDuplicateFileNames) {
            String fileName = in.getFileName().toString();
            int i = fileName.lastIndexOf(".jar");
            return fileName.substring(0, i) + "-" + System.currentTimeMillis() + ".jar";
        }
        return in.getFileName().toString();
    }

    @Nullable Path getIfPresent(Path in) {
        String inHash = Hashing.sha256(in);
        if (this.state.skippedHashes.contains(inHash)) {
            return in;
        }
        return this.getIfPresent(inHash);
    }

    protected @Nullable Path getIfPresent(String inHash) {
        @Nullable String fileName = this.state.hashes.get(inHash);
        if (fileName == null) {
            return null;
        }
        Path path = this.dir.resolve(fileName);
        if (Files.exists(path, new LinkOption[0])) {
            return path;
        }
        return null;
    }

    Path input(Path in) {
        return this.input(in, Hashing.sha256(in));
    }

    void skip(Path in) {
        this.state.skippedHashes.add(Hashing.sha256(in));
    }

    protected Path input(Path in, String hashString) {
        String name = this.createCachedFileName(in);
        this.state.hashes.put(hashString, name);
        return this.dir.resolve(name);
    }

    void write() {
        try (BufferedWriter writer = AtomicFiles.atomicBufferedWriter(this.indexFile, StandardCharsets.UTF_8);){
            GSON.toJson((Object)this.state, (Appendable)writer);
        }
        catch (IOException ex) {
            LOGGER.warn("Failed to write index file '{}'", (Object)this.indexFile, (Object)ex);
        }
    }

    static final class State {
        final Map<String, String> hashes = new HashMap<String, String>();
        final Set<String> skippedHashes = new HashSet<String>();
        private final String mappingsHash = MappingEnvironment.mappingsHash();
        private static transient /* synthetic */ String tuhnjDhoiR = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        State() {
        }
    }
}

