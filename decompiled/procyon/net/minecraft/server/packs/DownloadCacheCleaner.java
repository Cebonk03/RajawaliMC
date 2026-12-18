// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.packs;

import java.util.function.Function;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.nio.file.NoSuchFileException;
import java.nio.file.FileVisitor;
import java.nio.file.attribute.FileTime;
import java.nio.file.FileVisitResult;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.SimpleFileVisitor;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Set;
import java.io.UncheckedIOException;
import java.nio.file.DirectoryNotEmptyException;
import java.io.IOException;
import java.nio.file.Files;
import java.util.HashSet;
import java.util.List;
import java.util.Collections;
import java.util.Comparator;
import java.nio.file.Path;
import org.slf4j.Logger;

public class DownloadCacheCleaner
{
    private static final Logger LOGGER;
    
    public static void vacuumCacheDir(final Path path, final int maxEntries) {
        try {
            final List<PathAndTime> list = listFilesWithModificationTimes(path);
            final int i = list.size() - maxEntries;
            if (i <= 0) {
                return;
            }
            list.sort(PathAndTime.NEWEST_FIRST);
            final List<PathAndPriority> list2 = prioritizeFilesInDirs(list);
            Collections.reverse(list2);
            list2.sort(PathAndPriority.HIGHEST_PRIORITY_FIRST);
            final Set<Path> set = new HashSet<Path>();
            for (int i2 = 0; i2 < i; ++i2) {
                final PathAndPriority pathAndPriority = list2.get(i2);
                final Path path2 = pathAndPriority.path;
                try {
                    Files.delete(path2);
                    if (pathAndPriority.removalPriority == 0) {
                        set.add(path2.getParent());
                    }
                }
                catch (final IOException var12) {
                    DownloadCacheCleaner.LOGGER.warn("Failed to delete cache file {}", path2, var12);
                }
            }
            set.remove(path);
            for (final Path path3 : set) {
                try {
                    Files.delete(path3);
                }
                catch (final DirectoryNotEmptyException ex) {}
                catch (final IOException var13) {
                    DownloadCacheCleaner.LOGGER.warn("Failed to delete empty(?) cache directory {}", path3, var13);
                }
            }
        }
        catch (final UncheckedIOException | IOException var14) {
            DownloadCacheCleaner.LOGGER.error("Failed to vacuum cache dir {}", path, var14);
        }
    }
    
    private static List<PathAndTime> listFilesWithModificationTimes(final Path path) throws IOException {
        try {
            final List<PathAndTime> list = new ArrayList<PathAndTime>();
            Files.walkFileTree(path, new SimpleFileVisitor<Path>() {
                @Override
                public FileVisitResult visitFile(final Path file, final BasicFileAttributes attributes) {
                    if (attributes.isRegularFile() && !file.getParent().equals(path)) {
                        final FileTime fileTime = attributes.lastModifiedTime();
                        list.add(new PathAndTime(file, fileTime));
                    }
                    return FileVisitResult.CONTINUE;
                }
            });
            return list;
        }
        catch (final NoSuchFileException var2) {
            return List.of();
        }
    }
    
    private static List<PathAndPriority> prioritizeFilesInDirs(final List<PathAndTime> paths) {
        final List<PathAndPriority> list = new ArrayList<PathAndPriority>();
        final Object2IntOpenHashMap<Path> map = new Object2IntOpenHashMap<Path>();
        for (final PathAndTime pathAndTime : paths) {
            final int i = map.addTo(pathAndTime.path.getParent(), 1);
            list.add(new PathAndPriority(pathAndTime.path, i));
        }
        return list;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    record PathAndPriority(Path path, int removalPriority) {
        public static final Comparator<PathAndPriority> HIGHEST_PRIORITY_FIRST;
        
        static {
            HIGHEST_PRIORITY_FIRST = Comparator.comparing((Function<? super PathAndPriority, ? extends Comparable>)PathAndPriority::removalPriority).reversed();
        }
    }
    
    record PathAndTime(Path path, FileTime modifiedTime) {
        public static final Comparator<PathAndTime> NEWEST_FIRST;
        
        static {
            NEWEST_FIRST = Comparator.comparing((Function<? super PathAndTime, ? extends Comparable>)PathAndTime::modifiedTime).reversed();
        }
    }
}
