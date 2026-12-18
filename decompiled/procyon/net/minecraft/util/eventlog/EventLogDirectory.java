// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.eventlog;

import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.Iterator;
import java.util.ListIterator;
import java.time.chrono.ChronoLocalDate;
import java.util.Collection;
import java.util.ArrayList;
import java.util.List;
import java.time.temporal.TemporalAccessor;
import java.time.format.DateTimeParseException;
import java.time.format.DateTimeFormatter;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPInputStream;
import java.io.BufferedReader;
import java.io.Reader;
import com.mojang.logging.LogUtils;
import java.util.Set;
import java.time.LocalDate;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.util.zip.GZIPOutputStream;
import java.nio.channels.FileLock;
import java.nio.channels.ReadableByteChannel;
import java.nio.channels.FileChannel;
import java.nio.file.StandardOpenOption;
import java.nio.file.OpenOption;
import java.util.stream.Stream;
import java.util.function.Predicate;
import java.util.Objects;
import java.util.function.Function;
import java.nio.file.LinkOption;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.attribute.FileAttribute;
import java.nio.file.Path;
import org.slf4j.Logger;

public class EventLogDirectory
{
    static final Logger LOGGER;
    private static final int COMPRESS_BUFFER_SIZE = 4096;
    private static final String COMPRESSED_EXTENSION = ".gz";
    private final Path root;
    private final String extension;
    
    private EventLogDirectory(final Path root, final String extension) {
        this.root = root;
        this.extension = extension;
    }
    
    public static EventLogDirectory open(final Path root, final String extension) throws IOException {
        Files.createDirectories(root, (FileAttribute<?>[])new FileAttribute[0]);
        return new EventLogDirectory(root, extension);
    }
    
    public FileList listFiles() throws IOException {
        FileList var2;
        try (final Stream<Path> stream = Files.list(this.root)) {
            var2 = new FileList(stream.filter(path -> Files.isRegularFile(path, new LinkOption[0])).map((Function<? super Path, ? extends File>)this::parseFile).filter(Objects::nonNull).toList());
        }
        return var2;
    }
    
    private File parseFile(final Path path) {
        final String string = path.getFileName().toString();
        final int index = string.indexOf(46);
        if (index == -1) {
            return null;
        }
        final FileId fileId = FileId.parse(string.substring(0, index));
        if (fileId != null) {
            final String sub = string.substring(index);
            if (sub.equals(this.extension)) {
                return new RawFile(path, fileId);
            }
            if (sub.equals(this.extension + ".gz")) {
                return new CompressedFile(path, fileId);
            }
        }
        return null;
    }
    
    static void tryCompress(final Path path, final Path outputPath) throws IOException {
        if (Files.exists(outputPath, new LinkOption[0])) {
            throw new IOException("Compressed target file already exists: " + String.valueOf(outputPath));
        }
        try (final FileChannel fileChannel = FileChannel.open(path, StandardOpenOption.WRITE, StandardOpenOption.READ)) {
            final FileLock fileLock = fileChannel.tryLock();
            if (fileLock == null) {
                throw new IOException("Raw log file is already locked, cannot compress: " + String.valueOf(path));
            }
            writeCompressed(fileChannel, outputPath);
            fileChannel.truncate(0L);
        }
        Files.delete(path);
    }
    
    private static void writeCompressed(final ReadableByteChannel channel, final Path outputPath) throws IOException {
        try (final OutputStream outputStream = new GZIPOutputStream(Files.newOutputStream(outputPath, new OpenOption[0]))) {
            final byte[] bytes = new byte[4096];
            final ByteBuffer byteBuffer = ByteBuffer.wrap(bytes);
            while (channel.read(byteBuffer) >= 0) {
                byteBuffer.flip();
                outputStream.write(bytes, 0, byteBuffer.limit());
                byteBuffer.clear();
            }
        }
    }
    
    public RawFile createNewFile(final LocalDate date) throws IOException {
        int i = 1;
        final Set<FileId> set = this.listFiles().ids();
        FileId fileId;
        do {
            fileId = new FileId(date, i++);
        } while (set.contains(fileId));
        final RawFile rawFile = new RawFile(this.root.resolve(fileId.toFileName(this.extension)), fileId);
        Files.createFile(rawFile.path(), (FileAttribute<?>[])new FileAttribute[0]);
        return rawFile;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    record CompressedFile(Path path, FileId id) implements File {
        @Override
        public Reader openReader() throws IOException {
            Reader reader;
            if (!Files.exists(this.path, new LinkOption[0])) {
                reader = null;
            }
            else {
                final InputStreamReader in;
                reader = new BufferedReader(in);
                in = new InputStreamReader(new GZIPInputStream(Files.newInputStream(this.path, new OpenOption[0])), StandardCharsets.UTF_8);
            }
            return reader;
        }
        
        @Override
        public CompressedFile compress() {
            return this;
        }
    }
    
    record FileId(LocalDate date, int index) {
        private static final DateTimeFormatter DATE_FORMATTER;
        
        public static FileId parse(final String fileName) {
            final int index = fileName.indexOf("-");
            if (index == -1) {
                return null;
            }
            final String sub = fileName.substring(0, index);
            final String sub2 = fileName.substring(index + 1);
            try {
                return new FileId(LocalDate.parse(sub, FileId.DATE_FORMATTER), Integer.parseInt(sub2));
            }
            catch (final DateTimeParseException | NumberFormatException var5) {
                return null;
            }
        }
        
        @Override
        public String toString() {
            return FileId.DATE_FORMATTER.format(this.date) + "-" + this.index;
        }
        
        public String toFileName(final String extension) {
            return String.valueOf(this) + extension;
        }
        
        static {
            DATE_FORMATTER = DateTimeFormatter.BASIC_ISO_DATE;
        }
    }
    
    public static class FileList implements Iterable<File>
    {
        private final List<File> files;
        
        FileList(final List<File> files) {
            this.files = new ArrayList<File>(files);
        }
        
        public FileList prune(final LocalDate date, final int daysToKeep) {
            this.files.removeIf(file -> {
                final FileId fileId = file.id();
                final LocalDate localDate = fileId.date().plusDays(daysToKeep);
                if (!date.isBefore(localDate)) {
                    try {
                        Files.delete(file.path());
                        return true;
                    }
                    catch (final IOException var6) {
                        EventLogDirectory.LOGGER.warn("Failed to delete expired event log file: {}", file.path(), var6);
                    }
                }
                return false;
            });
            return this;
        }
        
        public FileList compressAll() {
            final ListIterator<File> listIterator = this.files.listIterator();
            while (listIterator.hasNext()) {
                final File file = listIterator.next();
                try {
                    listIterator.set(file.compress());
                }
                catch (final IOException var4) {
                    EventLogDirectory.LOGGER.warn("Failed to compress event log file: {}", file.path(), var4);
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
            return this.files.stream().map((Function<? super Object, ?>)File::id).collect((Collector<? super Object, ?, Set<FileId>>)Collectors.toSet());
        }
    }
    
    record RawFile(Path path, FileId id) implements File {
        public FileChannel openChannel() throws IOException {
            return FileChannel.open(this.path, StandardOpenOption.WRITE, StandardOpenOption.READ);
        }
        
        @Override
        public Reader openReader() throws IOException {
            return Files.exists(this.path, new LinkOption[0]) ? Files.newBufferedReader(this.path) : null;
        }
        
        @Override
        public CompressedFile compress() throws IOException {
            final Path path = this.path.resolveSibling(this.path.getFileName().toString() + ".gz");
            EventLogDirectory.tryCompress(this.path, path);
            return new CompressedFile(path, this.id);
        }
    }
    
    public interface File
    {
        Path path();
        
        FileId id();
        
        Reader openReader() throws IOException;
        
        CompressedFile compress() throws IOException;
    }
}
