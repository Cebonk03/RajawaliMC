// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.validation;

import java.util.Optional;
import com.mojang.logging.LogUtils;
import java.util.stream.Stream;
import java.io.BufferedReader;
import java.nio.file.Path;
import java.util.Iterator;
import java.nio.file.FileSystem;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.util.List;
import org.slf4j.Logger;
import java.nio.file.PathMatcher;

public class PathAllowList implements PathMatcher
{
    private static final Logger LOGGER;
    private static final String COMMENT_PREFIX = "#";
    private final List<ConfigEntry> entries;
    private final Map<String, PathMatcher> compiledPaths;
    
    public PathAllowList(final List<ConfigEntry> entries) {
        this.compiledPaths = new ConcurrentHashMap<String, PathMatcher>();
        this.entries = entries;
    }
    
    public PathMatcher getForFileSystem(final FileSystem fileSystem) {
        return this.compiledPaths.computeIfAbsent(fileSystem.provider().getScheme(), key -> {
            List<PathMatcher> list;
            try {
                list = this.entries.stream().map(configEntry -> configEntry.compile(fileSystem)).toList();
            }
            catch (final Exception var5) {
                PathAllowList.LOGGER.error("Failed to compile file pattern list", var5);
                return path -> 0;
            }
            return switch (list.size()) {
                case 0 -> path -> 0;
                case 1 -> list.get(0);
                default -> path -> {
                    list.iterator();
                    final Iterator iterator;
                    while (iterator.hasNext()) {
                        final PathMatcher pathMatcher2 = iterator.next();
                        if (pathMatcher2.matches(path)) {
                            return 1;
                        }
                    }
                    return 0;
                };
            };
        });
    }
    
    @Override
    public boolean matches(final Path path) {
        return this.getForFileSystem(path.getFileSystem()).matches(path);
    }
    
    public static PathAllowList readPlain(final BufferedReader reader) {
        return new PathAllowList(reader.lines().flatMap(line -> ConfigEntry.parse(line).stream()).toList());
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    record ConfigEntry(EntryType type, String pattern) {
        public PathMatcher compile(final FileSystem fileSystem) {
            return this.type().compile(fileSystem, this.pattern);
        }
        
        static Optional<ConfigEntry> parse(final String string) {
            if (string.isBlank() || string.startsWith("#")) {
                return Optional.empty();
            }
            if (!string.startsWith("[")) {
                return Optional.of(new ConfigEntry(EntryType.PREFIX, string));
            }
            final int index = string.indexOf(93, 1);
            if (index == -1) {
                throw new IllegalArgumentException("Unterminated type in line '" + string);
            }
            final String sub = string.substring(1, index);
            final String sub2 = string.substring(index + 1);
            final String s = sub;
            return switch (s) {
                case "glob",  "regex" -> Optional.of(new ConfigEntry(EntryType.FILESYSTEM, sub + ":" + sub2));
                case "prefix" -> Optional.of(new ConfigEntry(EntryType.PREFIX, sub2));
                default -> throw new IllegalArgumentException("Unsupported definition type in line '" + string);
            };
        }
        
        static ConfigEntry glob(final String glob) {
            return new ConfigEntry(EntryType.FILESYSTEM, "glob:" + glob);
        }
        
        static ConfigEntry regex(final String regex) {
            return new ConfigEntry(EntryType.FILESYSTEM, "regex:" + regex);
        }
        
        static ConfigEntry prefix(final String prefix) {
            return new ConfigEntry(EntryType.PREFIX, prefix);
        }
    }
    
    @FunctionalInterface
    public interface EntryType
    {
        public static final EntryType FILESYSTEM = FileSystem::getPathMatcher;
        public static final EntryType PREFIX = (fileSystem, pattern) -> path -> path.toString().startsWith(pattern);
        
        PathMatcher compile(final FileSystem p0, final String p1);
    }
}
