// 
// Decompiled by Procyon v0.6.0
// 

package oshi.util;

import org.slf4j.LoggerFactory;
import java.io.File;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Arrays;
import java.net.URL;
import java.util.stream.Collector;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.LinkedHashSet;
import java.util.Properties;
import java.util.Iterator;
import java.util.HashMap;
import java.util.Map;
import com.sun.jna.Pointer;
import com.sun.jna.platform.unix.LibCAPI;
import com.sun.jna.Native;
import com.sun.jna.NativeLong;
import java.nio.ByteOrder;
import java.nio.ByteBuffer;
import java.io.BufferedReader;
import java.util.ArrayList;
import java.nio.file.Path;
import java.io.IOException;
import java.util.Collections;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import org.slf4j.Logger;
import oshi.annotation.concurrent.ThreadSafe;

@ThreadSafe
public final class FileUtil
{
    private static final Logger LOG;
    private static final String READING_LOG = "Reading file {}";
    private static final String READ_LOG = "Read {}";
    
    private FileUtil() {
    }
    
    public static List<String> readFile(final String filename) {
        return readFile(filename, true);
    }
    
    public static List<String> readFile(final String filename, final boolean reportError) {
        final Path path = Paths.get(filename, new String[0]);
        if (Files.isReadable(path)) {
            if (FileUtil.LOG.isDebugEnabled()) {
                FileUtil.LOG.debug("Reading file {}", filename);
            }
            try {
                return Files.readAllLines(path, StandardCharsets.UTF_8);
            }
            catch (final IOException e) {
                if (reportError) {
                    FileUtil.LOG.error("Error reading file {}. {}", filename, e.getMessage());
                }
                else {
                    FileUtil.LOG.debug("Error reading file {}. {}", filename, e.getMessage());
                }
                return Collections.emptyList();
            }
        }
        if (reportError) {
            FileUtil.LOG.warn("File not found or not readable: {}", filename);
        }
        return Collections.emptyList();
    }
    
    public static List<String> readLines(final String filename, final int count) {
        return readLines(filename, count, true);
    }
    
    public static List<String> readLines(final String filename, final int count, final boolean reportError) {
        final Path file = Paths.get(filename, new String[0]);
        if (Files.isReadable(file)) {
            if (FileUtil.LOG.isDebugEnabled()) {
                FileUtil.LOG.debug("Reading file {}", filename);
            }
            try (final BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                final List<String> lines = new ArrayList<String>(count);
                for (int i = 0; i < count; ++i) {
                    final String line = reader.readLine();
                    if (line == null) {
                        break;
                    }
                    lines.add(line);
                }
                return lines;
            }
            catch (final IOException e) {
                if (reportError) {
                    FileUtil.LOG.error("Error reading file {}. {}", filename, e.getMessage());
                }
                else {
                    FileUtil.LOG.debug("Error reading file {}. {}", filename, e.getMessage());
                }
                return Collections.emptyList();
            }
        }
        if (reportError) {
            FileUtil.LOG.warn("File not found or not readable: {}", filename);
        }
        return Collections.emptyList();
    }
    
    public static byte[] readAllBytes(final String filename, final boolean reportError) {
        final Path path = Paths.get(filename, new String[0]);
        if (Files.isReadable(path)) {
            if (FileUtil.LOG.isDebugEnabled()) {
                FileUtil.LOG.debug("Reading file {}", filename);
            }
            try {
                return Files.readAllBytes(path);
            }
            catch (final IOException e) {
                if (reportError) {
                    FileUtil.LOG.error("Error reading file {}. {}", filename, e.getMessage());
                }
                else {
                    FileUtil.LOG.debug("Error reading file {}. {}", filename, e.getMessage());
                }
                return new byte[0];
            }
        }
        if (reportError) {
            FileUtil.LOG.warn("File not found or not readable: {}", filename);
        }
        return new byte[0];
    }
    
    public static ByteBuffer readAllBytesAsBuffer(final String filename) {
        final byte[] bytes = readAllBytes(filename, false);
        final ByteBuffer buff = ByteBuffer.allocate(bytes.length);
        buff.order(ByteOrder.nativeOrder());
        for (final byte b : bytes) {
            buff.put(b);
        }
        buff.flip();
        return buff;
    }
    
    public static byte readByteFromBuffer(final ByteBuffer buff) {
        if (buff.position() < buff.limit()) {
            return buff.get();
        }
        return 0;
    }
    
    public static short readShortFromBuffer(final ByteBuffer buff) {
        if (buff.position() <= buff.limit() - 2) {
            return buff.getShort();
        }
        return 0;
    }
    
    public static int readIntFromBuffer(final ByteBuffer buff) {
        if (buff.position() <= buff.limit() - 4) {
            return buff.getInt();
        }
        return 0;
    }
    
    public static long readLongFromBuffer(final ByteBuffer buff) {
        if (buff.position() <= buff.limit() - 8) {
            return buff.getLong();
        }
        return 0L;
    }
    
    public static NativeLong readNativeLongFromBuffer(final ByteBuffer buff) {
        return new NativeLong((Native.LONG_SIZE == 4) ? ((long)readIntFromBuffer(buff)) : readLongFromBuffer(buff));
    }
    
    public static LibCAPI.size_t readSizeTFromBuffer(final ByteBuffer buff) {
        return new LibCAPI.size_t((Native.SIZE_T_SIZE == 4) ? ((long)readIntFromBuffer(buff)) : readLongFromBuffer(buff));
    }
    
    public static void readByteArrayFromBuffer(final ByteBuffer buff, final byte[] array) {
        if (buff.position() <= buff.limit() - array.length) {
            buff.get(array);
        }
    }
    
    public static Pointer readPointerFromBuffer(final ByteBuffer buff) {
        if (buff.position() <= buff.limit() - Native.POINTER_SIZE) {
            return (Native.POINTER_SIZE == 4) ? new Pointer((long)buff.getInt()) : new Pointer(buff.getLong());
        }
        return Pointer.NULL;
    }
    
    public static long getLongFromFile(final String filename) {
        if (FileUtil.LOG.isDebugEnabled()) {
            FileUtil.LOG.debug("Reading file {}", filename);
        }
        final List<String> read = readLines(filename, 1, false);
        if (!read.isEmpty()) {
            if (FileUtil.LOG.isTraceEnabled()) {
                FileUtil.LOG.trace("Read {}", read.get(0));
            }
            return ParseUtil.parseLongOrDefault(read.get(0), 0L);
        }
        return 0L;
    }
    
    public static long getUnsignedLongFromFile(final String filename) {
        if (FileUtil.LOG.isDebugEnabled()) {
            FileUtil.LOG.debug("Reading file {}", filename);
        }
        final List<String> read = readLines(filename, 1, false);
        if (!read.isEmpty()) {
            if (FileUtil.LOG.isTraceEnabled()) {
                FileUtil.LOG.trace("Read {}", read.get(0));
            }
            return ParseUtil.parseUnsignedLongOrDefault(read.get(0), 0L);
        }
        return 0L;
    }
    
    public static int getIntFromFile(final String filename) {
        if (FileUtil.LOG.isDebugEnabled()) {
            FileUtil.LOG.debug("Reading file {}", filename);
        }
        try {
            final List<String> read = readLines(filename, 1, false);
            if (!read.isEmpty()) {
                if (FileUtil.LOG.isTraceEnabled()) {
                    FileUtil.LOG.trace("Read {}", read.get(0));
                }
                return ParseUtil.parseIntOrDefault(read.get(0), 0);
            }
        }
        catch (final NumberFormatException ex) {
            FileUtil.LOG.warn("Unable to read value from {}. {}", filename, ex.getMessage());
        }
        return 0;
    }
    
    public static String getStringFromFile(final String filename) {
        if (FileUtil.LOG.isDebugEnabled()) {
            FileUtil.LOG.debug("Reading file {}", filename);
        }
        final List<String> read = readLines(filename, 1, false);
        if (!read.isEmpty()) {
            if (FileUtil.LOG.isTraceEnabled()) {
                FileUtil.LOG.trace("Read {}", read.get(0));
            }
            return read.get(0);
        }
        return "";
    }
    
    public static Map<String, String> getKeyValueMapFromFile(final String filename, final String separator) {
        final Map<String, String> map = new HashMap<String, String>();
        if (FileUtil.LOG.isDebugEnabled()) {
            FileUtil.LOG.debug("Reading file {}", filename);
        }
        final List<String> lines = readFile(filename, false);
        for (final String line : lines) {
            final String[] parts = line.split(separator);
            if (parts.length == 2) {
                map.put(parts[0], parts[1].trim());
            }
        }
        return map;
    }
    
    public static Properties readPropertiesFromFilename(final String propsFilename) {
        final Properties archProps = new Properties();
        for (final ClassLoader loader : Stream.of(new ClassLoader[] { Thread.currentThread().getContextClassLoader(), ClassLoader.getSystemClassLoader(), FileUtil.class.getClassLoader() }).collect((Collector<? super ClassLoader, ?, LinkedHashSet>)Collectors.toCollection((Supplier<R>)LinkedHashSet::new))) {
            if (readPropertiesFromClassLoader(propsFilename, archProps, loader)) {
                return archProps;
            }
        }
        FileUtil.LOG.warn("Failed to load configuration file from classloader: {}", propsFilename);
        return archProps;
    }
    
    private static boolean readPropertiesFromClassLoader(final String propsFilename, final Properties archProps, final ClassLoader loader) {
        if (loader == null) {
            return false;
        }
        try {
            final List<URL> resources = Collections.list(loader.getResources(propsFilename));
            if (resources.isEmpty()) {
                FileUtil.LOG.debug("No {} file found from ClassLoader {}", propsFilename, loader);
                return false;
            }
            if (resources.size() > 1) {
                final byte[] propsAsBytes = readFileAsBytes(resources.get(0));
                for (int i = 1; i < resources.size(); ++i) {
                    if (!Arrays.equals(propsAsBytes, readFileAsBytes(resources.get(i)))) {
                        FileUtil.LOG.warn("Configuration conflict: there is more than one {} file on the classpath: {}", propsFilename, resources);
                        break;
                    }
                }
            }
            try (final InputStream in = resources.get(0).openStream()) {
                if (in != null) {
                    archProps.load(in);
                }
            }
            return true;
        }
        catch (final IOException e) {
            return false;
        }
    }
    
    public static byte[] readFileAsBytes(final URL url) throws IOException {
        try (final InputStream in = url.openStream()) {
            final ByteArrayOutputStream buf = new ByteArrayOutputStream();
            final byte[] data = new byte[1024];
            int bytesRead;
            while ((bytesRead = in.read(data, 0, data.length)) != -1) {
                buf.write(data, 0, bytesRead);
            }
            buf.flush();
            return buf.toByteArray();
        }
    }
    
    public static String readSymlinkTarget(final File file) {
        try {
            return Files.readSymbolicLink(Paths.get(file.getAbsolutePath(), new String[0])).toString();
        }
        catch (final IOException e) {
            return null;
        }
    }
    
    static {
        LOG = LoggerFactory.getLogger(FileUtil.class);
    }
}
