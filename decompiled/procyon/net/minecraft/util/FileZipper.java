// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import com.mojang.logging.LogUtils;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Iterator;
import java.util.stream.Stream;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.List;
import java.nio.file.FileVisitOption;
import java.nio.file.LinkOption;
import java.nio.file.CopyOption;
import java.nio.file.OpenOption;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.attribute.FileAttribute;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Map;
import com.google.common.collect.ImmutableMap;
import java.nio.file.FileSystem;
import java.nio.file.Path;
import org.slf4j.Logger;
import java.io.Closeable;

public class FileZipper implements Closeable
{
    private static final Logger LOGGER;
    private final Path outputFile;
    private final Path tempFile;
    private final FileSystem fs;
    
    public FileZipper(final Path outputFile) {
        this.outputFile = outputFile;
        this.tempFile = outputFile.resolveSibling(outputFile.getFileName().toString() + "_tmp");
        try {
            this.fs = Util.ZIP_FILE_SYSTEM_PROVIDER.newFileSystem(this.tempFile, ImmutableMap.of("create", "true"));
        }
        catch (final IOException var3) {
            throw new UncheckedIOException(var3);
        }
    }
    
    public void add(final Path path, final String filename) {
        try {
            final Path path2 = this.fs.getPath(File.separator, new String[0]);
            final Path path3 = path2.resolve(path.toString());
            Files.createDirectories(path3.getParent(), (FileAttribute<?>[])new FileAttribute[0]);
            Files.write(path3, filename.getBytes(StandardCharsets.UTF_8), new OpenOption[0]);
        }
        catch (final IOException var5) {
            throw new UncheckedIOException(var5);
        }
    }
    
    public void add(final Path path, final File filename) {
        try {
            final Path path2 = this.fs.getPath(File.separator, new String[0]);
            final Path path3 = path2.resolve(path.toString());
            Files.createDirectories(path3.getParent(), (FileAttribute<?>[])new FileAttribute[0]);
            Files.copy(filename.toPath(), path3, new CopyOption[0]);
        }
        catch (final IOException var5) {
            throw new UncheckedIOException(var5);
        }
    }
    
    public void add(final Path path) {
        try {
            final Path path2 = this.fs.getPath(File.separator, new String[0]);
            if (Files.isRegularFile(path, new LinkOption[0])) {
                final Path path3 = path2.resolve(path.getParent().relativize(path).toString());
                Files.copy(path3, path, new CopyOption[0]);
            }
            else {
                try (final Stream<Path> stream = Files.find(path, Integer.MAX_VALUE, (path5, basicFileAttributes) -> basicFileAttributes.isRegularFile(), new FileVisitOption[0])) {
                    for (final Path path4 : stream.collect((Collector<? super Path, ?, List<? super Path>>)Collectors.toList())) {
                        final Path path5 = path2.resolve(path.relativize(path4).toString());
                        Files.createDirectories(path5.getParent(), (FileAttribute<?>[])new FileAttribute[0]);
                        Files.copy(path4, path5, new CopyOption[0]);
                    }
                }
            }
        }
        catch (final IOException var9) {
            throw new UncheckedIOException(var9);
        }
    }
    
    @Override
    public void close() {
        try {
            this.fs.close();
            Files.move(this.tempFile, this.outputFile, new CopyOption[0]);
            FileZipper.LOGGER.info("Compressed to {}", this.outputFile);
        }
        catch (final IOException var2) {
            throw new UncheckedIOException(var2);
        }
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
