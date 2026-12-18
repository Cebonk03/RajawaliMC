/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.eventlog;

import com.mojang.logging.LogUtils;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.Reader;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.ReadableByteChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.FileAttribute;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

public class EventLogDirectory {
    static final Logger LOGGER = LogUtils.getLogger();
    private static final int COMPRESS_BUFFER_SIZE = 4096;
    private static final String COMPRESSED_EXTENSION = ".gz";
    private final Path root;
    private final String extension;
    private static transient /* synthetic */ String WOozFnuvlG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private EventLogDirectory(Path root, String extension) {
        this.root = root;
        this.extension = extension;
    }

    public static EventLogDirectory open(Path root, String extension) throws IOException {
        Files.createDirectories(root, new FileAttribute[0]);
        return new EventLogDirectory(root, extension);
    }

    public FileList listFiles() throws IOException {
        FileList var2;
        try (Stream<Path> stream = Files.list(this.root);){
            var2 = new FileList(stream.filter(path -> Files.isRegularFile(path, new LinkOption[0])).map(this::parseFile).filter(Objects::nonNull).toList());
        }
        return var2;
    }

    private @Nullable File parseFile(Path path) {
        String string = path.getFileName().toString();
        int index = string.indexOf(46);
        if (index == -1) {
            return null;
        }
        FileId fileId = FileId.parse(string.substring(0, index));
        if (fileId != null) {
            String sub = string.substring(index);
            if (sub.equals(this.extension)) {
                return new RawFile(path, fileId);
            }
            if (sub.equals(this.extension + COMPRESSED_EXTENSION)) {
                return new CompressedFile(path, fileId);
            }
        }
        return null;
    }

    static void tryCompress(Path path, Path outputPath) throws IOException {
        if (Files.exists(outputPath, new LinkOption[0])) {
            throw new IOException("Compressed target file already exists: " + String.valueOf(outputPath));
        }
        try (FileChannel fileChannel = FileChannel.open(path, StandardOpenOption.WRITE, StandardOpenOption.READ);){
            FileLock fileLock = fileChannel.tryLock();
            if (fileLock == null) {
                throw new IOException("Raw log file is already locked, cannot compress: " + String.valueOf(path));
            }
            EventLogDirectory.writeCompressed(fileChannel, outputPath);
            fileChannel.truncate(0L);
        }
        Files.delete(path);
    }

    private static void writeCompressed(ReadableByteChannel channel, Path outputPath) throws IOException {
        try (GZIPOutputStream outputStream = new GZIPOutputStream(Files.newOutputStream(outputPath, new OpenOption[0]));){
            byte[] bytes = new byte[4096];
            ByteBuffer byteBuffer = ByteBuffer.wrap(bytes);
            while (channel.read(byteBuffer) >= 0) {
                byteBuffer.flip();
                ((OutputStream)outputStream).write(bytes, 0, byteBuffer.limit());
                byteBuffer.clear();
            }
        }
    }

    public RawFile createNewFile(LocalDate date) throws IOException {
        FileId fileId;
        int i = 1;
        Set<FileId> set = this.listFiles().ids();
        while (set.contains(fileId = new FileId(date, i++))) {
        }
        RawFile rawFile = new RawFile(this.root.resolve(fileId.toFileName(this.extension)), fileId);
        Files.createFile(rawFile.path(), new FileAttribute[0]);
        return rawFile;
    }

    public static class FileList
    implements Iterable<File> {
        private final List<File> files;
        private static transient /* synthetic */ String njRqiHPKGE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        FileList(List<File> files) {
            this.files = new ArrayList<File>(files);
        }

        public FileList prune(LocalDate date, int daysToKeep) {
            this.files.removeIf(file -> {
                FileId fileId = file.id();
                LocalDate localDate = fileId.date().plusDays(daysToKeep);
                if (!date.isBefore(localDate)) {
                    try {
                        Files.delete(file.path());
                        return true;
                    }
                    catch (IOException var6) {
                        LOGGER.warn("Failed to delete expired event log file: {}", (Object)file.path(), (Object)var6);
                    }
                }
                return false;
            });
            return this;
        }

        public FileList compressAll() {
            ListIterator<File> listIterator = this.files.listIterator();
            while (listIterator.hasNext()) {
                File file = listIterator.next();
                try {
                    listIterator.set(file.compress());
                }
                catch (IOException var4) {
                    LOGGER.warn("Failed to compress event log file: {}", (Object)file.path(), (Object)var4);
                }
            }
            return this;
        }

        @Override
        public Iterator<File> iterator() {
            return this.files.iterator();
        }

        public Stream<File> stream() {
            return this.files.stream();
        }

        public Set<FileId> ids() {
            return this.files.stream().map(File::id).collect(Collectors.toSet());
        }
    }

    public record FileId(LocalDate date, int index) {
        private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.BASIC_ISO_DATE;
        private static transient /* synthetic */ String LOIeXfFusU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public static @Nullable FileId parse(String fileName) {
            int index = fileName.indexOf("-");
            if (index == -1) {
                return null;
            }
            String sub = fileName.substring(0, index);
            String sub1 = fileName.substring(index + 1);
            try {
                return new FileId(LocalDate.parse(sub, DATE_FORMATTER), Integer.parseInt(sub1));
            }
            catch (NumberFormatException | DateTimeParseException var5) {
                return null;
            }
        }

        @Override
        public String toString() {
            return DATE_FORMATTER.format(this.date) + "-" + this.index;
        }

        public String toFileName(String extension) {
            return String.valueOf(this) + extension;
        }
    }

    public record RawFile(Path path, FileId id) implements File
    {
        private static transient /* synthetic */ String XVZtpIAGSY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public FileChannel openChannel() throws IOException {
            return FileChannel.open(this.path, StandardOpenOption.WRITE, StandardOpenOption.READ);
        }

        @Override
        public @Nullable Reader openReader() throws IOException {
            return Files.exists(this.path, new LinkOption[0]) ? Files.newBufferedReader(this.path) : null;
        }

        @Override
        public CompressedFile compress() throws IOException {
            Path path = this.path.resolveSibling(this.path.getFileName().toString() + EventLogDirectory.COMPRESSED_EXTENSION);
            EventLogDirectory.tryCompress(this.path, path);
            return new CompressedFile(path, this.id);
        }
    }

    public record CompressedFile(Path path, FileId id) implements File
    {
        private static transient /* synthetic */ String KDRzorRVEb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public @Nullable Reader openReader() throws IOException {
            return !Files.exists(this.path, new LinkOption[0]) ? null : new BufferedReader(new InputStreamReader((InputStream)new GZIPInputStream(Files.newInputStream(this.path, new OpenOption[0])), StandardCharsets.UTF_8));
        }

        @Override
        public CompressedFile compress() {
            return this;
        }
    }

    public static interface File {
        public Path path();

        public FileId id();

        public @Nullable Reader openReader() throws IOException;

        public CompressedFile compress() throws IOException;
    }
}

