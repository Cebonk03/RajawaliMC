// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.commons.io;

import org.apache.commons.io.output.AppendableWriter;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import org.apache.commons.io.function.IOSupplier;
import org.apache.commons.io.output.StringBuilderWriter;
import java.io.ByteArrayInputStream;
import java.io.CharArrayWriter;
import java.net.URI;
import org.apache.commons.io.function.IOFunction;
import org.apache.commons.io.output.ThresholdingOutputStream;
import org.apache.commons.io.output.UnsynchronizedByteArrayOutputStream;
import java.util.function.Supplier;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import org.apache.commons.io.input.CharSequenceReader;
import java.util.List;
import java.io.EOFException;
import java.nio.ByteBuffer;
import java.nio.channels.ReadableByteChannel;
import org.apache.commons.io.function.IOTriFunction;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.io.File;
import java.net.URL;
import java.io.OutputStreamWriter;
import java.nio.CharBuffer;
import org.apache.commons.io.input.QueueInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.io.UncheckedIOException;
import java.util.Iterator;
import org.apache.commons.io.channels.FileChannels;
import java.nio.channels.Channels;
import org.apache.commons.io.output.NullWriter;
import org.apache.commons.io.output.NullOutputStream;
import java.util.stream.Stream;
import java.net.Socket;
import java.net.ServerSocket;
import java.nio.channels.Selector;
import java.util.function.Consumer;
import java.net.HttpURLConnection;
import java.net.URLConnection;
import org.apache.commons.io.function.IOConsumer;
import java.io.IOException;
import java.io.Closeable;
import java.util.Arrays;
import java.io.BufferedWriter;
import java.io.Writer;
import java.io.BufferedReader;
import java.io.Reader;
import java.io.BufferedOutputStream;
import java.io.OutputStream;
import java.util.Objects;
import java.io.BufferedInputStream;
import java.io.InputStream;

public class IOUtils
{
    public static final int CR = 13;
    public static final int DEFAULT_BUFFER_SIZE = 8192;
    public static final char DIR_SEPARATOR;
    public static final char DIR_SEPARATOR_UNIX = '/';
    public static final char DIR_SEPARATOR_WINDOWS = '\\';
    public static final byte[] EMPTY_BYTE_ARRAY;
    public static final int EOF = -1;
    public static final int LF = 10;
    @Deprecated
    public static final String LINE_SEPARATOR;
    public static final String LINE_SEPARATOR_UNIX;
    public static final String LINE_SEPARATOR_WINDOWS;
    private static final ThreadLocal<byte[]> SCRATCH_BYTE_BUFFER_RW;
    private static final byte[] SCRATCH_BYTE_BUFFER_WO;
    private static final ThreadLocal<char[]> SCRATCH_CHAR_BUFFER_RW;
    private static final char[] SCRATCH_CHAR_BUFFER_WO;
    
    public static BufferedInputStream buffer(final InputStream inputStream) {
        Objects.requireNonNull(inputStream, "inputStream");
        return (BufferedInputStream)((inputStream instanceof BufferedInputStream) ? inputStream : new BufferedInputStream(inputStream));
    }
    
    public static BufferedInputStream buffer(final InputStream inputStream, final int size) {
        Objects.requireNonNull(inputStream, "inputStream");
        return (BufferedInputStream)((inputStream instanceof BufferedInputStream) ? inputStream : new BufferedInputStream(inputStream, size));
    }
    
    public static BufferedOutputStream buffer(final OutputStream outputStream) {
        Objects.requireNonNull(outputStream, "outputStream");
        return (BufferedOutputStream)((outputStream instanceof BufferedOutputStream) ? outputStream : new BufferedOutputStream(outputStream));
    }
    
    public static BufferedOutputStream buffer(final OutputStream outputStream, final int size) {
        Objects.requireNonNull(outputStream, "outputStream");
        return (BufferedOutputStream)((outputStream instanceof BufferedOutputStream) ? outputStream : new BufferedOutputStream(outputStream, size));
    }
    
    public static BufferedReader buffer(final Reader reader) {
        return (BufferedReader)((reader instanceof BufferedReader) ? reader : new BufferedReader(reader));
    }
    
    public static BufferedReader buffer(final Reader reader, final int size) {
        return (BufferedReader)((reader instanceof BufferedReader) ? reader : new BufferedReader(reader, size));
    }
    
    public static BufferedWriter buffer(final Writer writer) {
        return (BufferedWriter)((writer instanceof BufferedWriter) ? writer : new BufferedWriter(writer));
    }
    
    public static BufferedWriter buffer(final Writer writer, final int size) {
        return (BufferedWriter)((writer instanceof BufferedWriter) ? writer : new BufferedWriter(writer, size));
    }
    
    public static byte[] byteArray() {
        return byteArray(8192);
    }
    
    public static byte[] byteArray(final int size) {
        return new byte[size];
    }
    
    private static char[] charArray() {
        return charArray(8192);
    }
    
    private static char[] charArray(final int size) {
        return new char[size];
    }
    
    static void clear() {
        IOUtils.SCRATCH_BYTE_BUFFER_RW.remove();
        IOUtils.SCRATCH_CHAR_BUFFER_RW.remove();
        Arrays.fill(IOUtils.SCRATCH_BYTE_BUFFER_WO, (byte)0);
        Arrays.fill(IOUtils.SCRATCH_CHAR_BUFFER_WO, '\0');
    }
    
    public static void close(final Closeable closeable) throws IOException {
        if (closeable != null) {
            closeable.close();
        }
    }
    
    public static void close(final Closeable... closeables) throws IOExceptionList {
        IOConsumer.forAll(IOUtils::close, (Object[])closeables);
    }
    
    public static void close(final Closeable closeable, final IOConsumer<IOException> consumer) throws IOException {
        if (closeable != null) {
            try {
                closeable.close();
            }
            catch (final IOException e) {
                if (consumer != null) {
                    consumer.accept((Object)e);
                }
            }
            catch (final Exception e2) {
                if (consumer != null) {
                    consumer.accept((Object)new IOException(e2));
                }
            }
        }
    }
    
    public static void close(final URLConnection conn) {
        if (conn instanceof HttpURLConnection) {
            ((HttpURLConnection)conn).disconnect();
        }
    }
    
    private static void closeQ(final Closeable closeable) {
        closeQuietly(closeable, null);
    }
    
    public static void closeQuietly(final Closeable closeable) {
        closeQuietly(closeable, null);
    }
    
    public static void closeQuietly(final Closeable... closeables) {
        if (closeables != null) {
            closeQuietly(Arrays.stream(closeables));
        }
    }
    
    public static void closeQuietly(final Closeable closeable, final Consumer<Exception> consumer) {
        if (closeable != null) {
            try {
                closeable.close();
            }
            catch (final Exception e) {
                if (consumer != null) {
                    consumer.accept(e);
                }
            }
        }
    }
    
    public static void closeQuietly(final InputStream input) {
        closeQ(input);
    }
    
    public static void closeQuietly(final Iterable<Closeable> closeables) {
        if (closeables != null) {
            closeables.forEach(IOUtils::closeQuietly);
        }
    }
    
    public static void closeQuietly(final OutputStream output) {
        closeQ(output);
    }
    
    public static void closeQuietly(final Reader reader) {
        closeQ(reader);
    }
    
    public static void closeQuietly(final Selector selector) {
        closeQ(selector);
    }
    
    public static void closeQuietly(final ServerSocket serverSocket) {
        closeQ(serverSocket);
    }
    
    public static void closeQuietly(final Socket socket) {
        closeQ(socket);
    }
    
    public static void closeQuietly(final Stream<Closeable> closeables) {
        if (closeables != null) {
            closeables.forEach(IOUtils::closeQuietly);
        }
    }
    
    public static void closeQuietly(final Writer writer) {
        closeQ(writer);
    }
    
    public static long consume(final InputStream input) throws IOException {
        return copyLarge(input, NullOutputStream.INSTANCE);
    }
    
    public static long consume(final Reader input) throws IOException {
        return copyLarge(input, NullWriter.INSTANCE);
    }
    
    public static boolean contentEquals(final InputStream input1, final InputStream input2) throws IOException {
        return input1 == input2 || (input1 != null && input2 != null && FileChannels.contentEquals(Channels.newChannel(input1), Channels.newChannel(input2), 8192));
    }
    
    private static boolean contentEquals(final Iterator<?> iterator1, final Iterator<?> iterator2) {
        while (iterator1.hasNext()) {
            if (!iterator2.hasNext()) {
                return false;
            }
            if (!Objects.equals(iterator1.next(), iterator2.next())) {
                return false;
            }
        }
        return !iterator2.hasNext();
    }
    
    public static boolean contentEquals(final Reader input1, final Reader input2) throws IOException {
        if (input1 == input2) {
            return true;
        }
        if (input1 == null || input2 == null) {
            return false;
        }
        final char[] array1 = getScratchCharArray();
        final char[] array2 = charArray();
        while (true) {
            int pos1 = 0;
            int pos2 = 0;
            for (int index = 0; index < 8192; ++index) {
                if (pos1 == index) {
                    int count1;
                    do {
                        count1 = input1.read(array1, pos1, 8192 - pos1);
                    } while (count1 == 0);
                    if (count1 == -1) {
                        return pos2 == index && input2.read() == -1;
                    }
                    pos1 += count1;
                }
                if (pos2 == index) {
                    int count2;
                    do {
                        count2 = input2.read(array2, pos2, 8192 - pos2);
                    } while (count2 == 0);
                    if (count2 == -1) {
                        return pos1 == index && input1.read() == -1;
                    }
                    pos2 += count2;
                }
                if (array1[index] != array2[index]) {
                    return false;
                }
            }
        }
    }
    
    private static boolean contentEquals(final Stream<?> stream1, final Stream<?> stream2) {
        return stream1 == stream2 || (stream1 != null && stream2 != null && contentEquals(stream1.iterator(), stream2.iterator()));
    }
    
    private static boolean contentEqualsIgnoreEOL(final BufferedReader reader1, final BufferedReader reader2) {
        return reader1 == reader2 || (reader1 != null && reader2 != null && contentEquals(reader1.lines(), reader2.lines()));
    }
    
    public static boolean contentEqualsIgnoreEOL(final Reader reader1, final Reader reader2) throws UncheckedIOException {
        return reader1 == reader2 || (reader1 != null && reader2 != null && contentEqualsIgnoreEOL(toBufferedReader(reader1), toBufferedReader(reader2)));
    }
    
    public static int copy(final InputStream inputStream, final OutputStream outputStream) throws IOException {
        final long count = copyLarge(inputStream, outputStream);
        return (count > 2147483647L) ? -1 : ((int)count);
    }
    
    public static long copy(final InputStream inputStream, final OutputStream outputStream, final int bufferSize) throws IOException {
        return copyLarge(inputStream, outputStream, byteArray(bufferSize));
    }
    
    @Deprecated
    public static void copy(final InputStream input, final Writer writer) throws IOException {
        copy(input, writer, Charset.defaultCharset());
    }
    
    public static void copy(final InputStream input, final Writer writer, final Charset inputCharset) throws IOException {
        copy(new InputStreamReader(input, Charsets.toCharset(inputCharset)), writer);
    }
    
    public static void copy(final InputStream input, final Writer writer, final String inputCharsetName) throws IOException {
        copy(input, writer, Charsets.toCharset(inputCharsetName));
    }
    
    public static QueueInputStream copy(final ByteArrayOutputStream outputStream) throws IOException {
        Objects.requireNonNull(outputStream, "outputStream");
        final QueueInputStream in = new QueueInputStream();
        outputStream.writeTo(in.newQueueOutputStream());
        return in;
    }
    
    public static long copy(final Reader reader, final Appendable output) throws IOException {
        return copy(reader, output, CharBuffer.allocate(8192));
    }
    
    public static long copy(final Reader reader, final Appendable output, final CharBuffer buffer) throws IOException {
        long count = 0L;
        int n;
        while (-1 != (n = reader.read(buffer))) {
            buffer.flip();
            output.append(buffer, 0, n);
            count += n;
        }
        return count;
    }
    
    @Deprecated
    public static void copy(final Reader reader, final OutputStream output) throws IOException {
        copy(reader, output, Charset.defaultCharset());
    }
    
    public static void copy(final Reader reader, final OutputStream output, final Charset outputCharset) throws IOException {
        final OutputStreamWriter writer = new OutputStreamWriter(output, Charsets.toCharset(outputCharset));
        copy(reader, writer);
        writer.flush();
    }
    
    public static void copy(final Reader reader, final OutputStream output, final String outputCharsetName) throws IOException {
        copy(reader, output, Charsets.toCharset(outputCharsetName));
    }
    
    public static int copy(final Reader reader, final Writer writer) throws IOException {
        final long count = copyLarge(reader, writer);
        if (count > 2147483647L) {
            return -1;
        }
        return (int)count;
    }
    
    public static long copy(final URL url, final File file) throws IOException {
        try (final OutputStream outputStream = Files.newOutputStream(Objects.requireNonNull(file, "file").toPath(), new OpenOption[0])) {
            return copy(url, outputStream);
        }
    }
    
    public static long copy(final URL url, final OutputStream outputStream) throws IOException {
        try (final InputStream inputStream = Objects.requireNonNull(url, "url").openStream()) {
            return copyLarge(inputStream, outputStream);
        }
    }
    
    public static long copyLarge(final InputStream inputStream, final OutputStream outputStream) throws IOException {
        return copy(inputStream, outputStream, 8192);
    }
    
    public static long copyLarge(final InputStream inputStream, final OutputStream outputStream, final byte[] buffer) throws IOException {
        Objects.requireNonNull(inputStream, "inputStream");
        Objects.requireNonNull(outputStream, "outputStream");
        long count = 0L;
        int n;
        while (-1 != (n = inputStream.read(buffer))) {
            outputStream.write(buffer, 0, n);
            count += n;
        }
        return count;
    }
    
    public static long copyLarge(final InputStream input, final OutputStream output, final long inputOffset, final long length) throws IOException {
        return copyLarge(input, output, inputOffset, length, getScratchByteArray());
    }
    
    public static long copyLarge(final InputStream input, final OutputStream output, final long inputOffset, final long length, final byte[] buffer) throws IOException {
        if (inputOffset > 0L) {
            skipFully(input, inputOffset);
        }
        if (length == 0L) {
            return 0L;
        }
        int bytesToRead;
        final int bufferLength = bytesToRead = buffer.length;
        if (length > 0L && length < bufferLength) {
            bytesToRead = (int)length;
        }
        long totalRead;
        int read;
        for (totalRead = 0L; bytesToRead > 0 && -1 != (read = input.read(buffer, 0, bytesToRead)); bytesToRead = (int)Math.min(length - totalRead, bufferLength)) {
            output.write(buffer, 0, read);
            totalRead += read;
            if (length > 0L) {}
        }
        return totalRead;
    }
    
    public static long copyLarge(final Reader reader, final Writer writer) throws IOException {
        return copyLarge(reader, writer, getScratchCharArray());
    }
    
    public static long copyLarge(final Reader reader, final Writer writer, final char[] buffer) throws IOException {
        long count = 0L;
        int n;
        while (-1 != (n = reader.read(buffer))) {
            writer.write(buffer, 0, n);
            count += n;
        }
        return count;
    }
    
    public static long copyLarge(final Reader reader, final Writer writer, final long inputOffset, final long length) throws IOException {
        return copyLarge(reader, writer, inputOffset, length, getScratchCharArray());
    }
    
    public static long copyLarge(final Reader reader, final Writer writer, final long inputOffset, final long length, final char[] buffer) throws IOException {
        if (inputOffset > 0L) {
            skipFully(reader, inputOffset);
        }
        if (length == 0L) {
            return 0L;
        }
        int bytesToRead = buffer.length;
        if (length > 0L && length < buffer.length) {
            bytesToRead = (int)length;
        }
        long totalRead;
        int read;
        for (totalRead = 0L; bytesToRead > 0 && -1 != (read = reader.read(buffer, 0, bytesToRead)); bytesToRead = (int)Math.min(length - totalRead, buffer.length)) {
            writer.write(buffer, 0, read);
            totalRead += read;
            if (length > 0L) {}
        }
        return totalRead;
    }
    
    private static byte[] fill0(final byte[] arr) {
        Arrays.fill(arr, (byte)0);
        return arr;
    }
    
    private static char[] fill0(final char[] arr) {
        Arrays.fill(arr, '\0');
        return arr;
    }
    
    static byte[] getScratchByteArray() {
        return fill0(IOUtils.SCRATCH_BYTE_BUFFER_RW.get());
    }
    
    static byte[] getScratchByteArrayWriteOnly() {
        return fill0(IOUtils.SCRATCH_BYTE_BUFFER_WO);
    }
    
    static char[] getScratchCharArray() {
        return fill0(IOUtils.SCRATCH_CHAR_BUFFER_RW.get());
    }
    
    static char[] getScratchCharArrayWriteOnly() {
        return fill0(IOUtils.SCRATCH_CHAR_BUFFER_WO);
    }
    
    public static int length(final byte[] array) {
        return (array == null) ? 0 : array.length;
    }
    
    public static int length(final char[] array) {
        return (array == null) ? 0 : array.length;
    }
    
    public static int length(final CharSequence csq) {
        return (csq == null) ? 0 : csq.length();
    }
    
    public static int length(final Object[] array) {
        return (array == null) ? 0 : array.length;
    }
    
    public static LineIterator lineIterator(final InputStream input, final Charset charset) {
        return new LineIterator((Reader)new InputStreamReader(input, Charsets.toCharset(charset)));
    }
    
    public static LineIterator lineIterator(final InputStream input, final String charsetName) {
        return lineIterator(input, Charsets.toCharset(charsetName));
    }
    
    public static LineIterator lineIterator(final Reader reader) {
        return new LineIterator(reader);
    }
    
    public static int read(final InputStream input, final byte[] buffer) throws IOException {
        return read(input, buffer, 0, buffer.length);
    }
    
    public static int read(final InputStream input, final byte[] buffer, final int offset, final int length) throws IOException {
        if (length == 0) {
            return 0;
        }
        Objects.requireNonNull(input);
        return read((IOTriFunction<byte[], Integer, Integer, Integer>)input::read, buffer, offset, length);
    }
    
    static int read(final IOTriFunction<byte[], Integer, Integer, Integer> input, final byte[] buffer, final int offset, final int length) throws IOException {
        if (length < 0) {
            throw new IllegalArgumentException("Length must not be negative: " + length);
        }
        int remaining;
        int count;
        for (remaining = length; remaining > 0; remaining -= count) {
            final int location = length - remaining;
            count = (int)input.apply((Object)buffer, (Object)(offset + location), (Object)remaining);
            if (-1 == count) {
                break;
            }
        }
        return length - remaining;
    }
    
    public static int read(final ReadableByteChannel input, final ByteBuffer buffer) throws IOException {
        final int length = buffer.remaining();
        while (buffer.remaining() > 0) {
            final int count = input.read(buffer);
            if (-1 == count) {
                break;
            }
        }
        return length - buffer.remaining();
    }
    
    public static int read(final Reader reader, final char[] buffer) throws IOException {
        return read(reader, buffer, 0, buffer.length);
    }
    
    public static int read(final Reader reader, final char[] buffer, final int offset, final int length) throws IOException {
        if (length < 0) {
            throw new IllegalArgumentException("Length must not be negative: " + length);
        }
        int remaining;
        int count;
        for (remaining = length; remaining > 0; remaining -= count) {
            final int location = length - remaining;
            count = reader.read(buffer, offset + location, remaining);
            if (-1 == count) {
                break;
            }
        }
        return length - remaining;
    }
    
    public static void readFully(final InputStream input, final byte[] buffer) throws IOException {
        readFully(input, buffer, 0, buffer.length);
    }
    
    public static void readFully(final InputStream input, final byte[] buffer, final int offset, final int length) throws IOException {
        final int actual = read(input, buffer, offset, length);
        if (actual != length) {
            throw new EOFException("Length to read: " + length + " actual: " + actual);
        }
    }
    
    public static byte[] readFully(final InputStream input, final int length) throws IOException {
        final byte[] buffer = byteArray(length);
        readFully(input, buffer, 0, buffer.length);
        return buffer;
    }
    
    public static void readFully(final ReadableByteChannel input, final ByteBuffer buffer) throws IOException {
        final int expected = buffer.remaining();
        final int actual = read(input, buffer);
        if (actual != expected) {
            throw new EOFException("Length to read: " + expected + " actual: " + actual);
        }
    }
    
    public static void readFully(final Reader reader, final char[] buffer) throws IOException {
        readFully(reader, buffer, 0, buffer.length);
    }
    
    public static void readFully(final Reader reader, final char[] buffer, final int offset, final int length) throws IOException {
        final int actual = read(reader, buffer, offset, length);
        if (actual != length) {
            throw new EOFException("Length to read: " + length + " actual: " + actual);
        }
    }
    
    public static List<String> readLines(final CharSequence csq) throws UncheckedIOException {
        try (final CharSequenceReader reader = new CharSequenceReader(csq)) {
            return readLines(reader);
        }
    }
    
    @Deprecated
    public static List<String> readLines(final InputStream input) throws UncheckedIOException {
        return readLines(input, Charset.defaultCharset());
    }
    
    public static List<String> readLines(final InputStream input, final Charset charset) throws UncheckedIOException {
        return readLines(new InputStreamReader(input, Charsets.toCharset(charset)));
    }
    
    public static List<String> readLines(final InputStream input, final String charsetName) throws UncheckedIOException {
        return readLines(input, Charsets.toCharset(charsetName));
    }
    
    public static List<String> readLines(final Reader reader) throws UncheckedIOException {
        return toBufferedReader(reader).lines().collect((Collector<? super String, ?, List<String>>)Collectors.toList());
    }
    
    public static byte[] resourceToByteArray(final String name) throws IOException {
        return resourceToByteArray(name, null);
    }
    
    public static byte[] resourceToByteArray(final String name, final ClassLoader classLoader) throws IOException {
        return toByteArray(resourceToURL(name, classLoader));
    }
    
    public static String resourceToString(final String name, final Charset charset) throws IOException {
        return resourceToString(name, charset, null);
    }
    
    public static String resourceToString(final String name, final Charset charset, final ClassLoader classLoader) throws IOException {
        return toString(resourceToURL(name, classLoader), charset);
    }
    
    public static URL resourceToURL(final String name) throws IOException {
        return resourceToURL(name, null);
    }
    
    public static URL resourceToURL(final String name, final ClassLoader classLoader) throws IOException {
        final URL resource = (classLoader == null) ? IOUtils.class.getResource(name) : classLoader.getResource(name);
        if (resource == null) {
            throw new IOException("Resource not found: " + name);
        }
        return resource;
    }
    
    public static long skip(final InputStream input, final long skip) throws IOException {
        return skip(input, skip, IOUtils::getScratchByteArrayWriteOnly);
    }
    
    public static long skip(final InputStream input, final long skip, final Supplier<byte[]> skipBufferSupplier) throws IOException {
        if (skip < 0L) {
            throw new IllegalArgumentException("Skip count must be non-negative, actual: " + skip);
        }
        long remain;
        long n;
        for (remain = skip; remain > 0L; remain -= n) {
            final byte[] skipBuffer = skipBufferSupplier.get();
            n = input.read(skipBuffer, 0, (int)Math.min(remain, skipBuffer.length));
            if (n < 0L) {
                break;
            }
        }
        return skip - remain;
    }
    
    public static long skip(final ReadableByteChannel input, final long toSkip) throws IOException {
        if (toSkip < 0L) {
            throw new IllegalArgumentException("Skip count must be non-negative, actual: " + toSkip);
        }
        final ByteBuffer skipByteBuffer = ByteBuffer.allocate((int)Math.min(toSkip, 8192L));
        long remain;
        int n;
        for (remain = toSkip; remain > 0L; remain -= n) {
            skipByteBuffer.position();
            skipByteBuffer.limit();
            n = input.read(skipByteBuffer);
            if (n == -1) {
                break;
            }
        }
        return toSkip - remain;
    }
    
    public static long skip(final Reader reader, final long toSkip) throws IOException {
        if (toSkip < 0L) {
            throw new IllegalArgumentException("Skip count must be non-negative, actual: " + toSkip);
        }
        long remain;
        long n;
        for (remain = toSkip; remain > 0L; remain -= n) {
            final char[] charArray = getScratchCharArrayWriteOnly();
            n = reader.read(charArray, 0, (int)Math.min(remain, charArray.length));
            if (n < 0L) {
                break;
            }
        }
        return toSkip - remain;
    }
    
    public static void skipFully(final InputStream input, final long toSkip) throws IOException {
        final long skipped = skip(input, toSkip, IOUtils::getScratchByteArrayWriteOnly);
        if (skipped != toSkip) {
            throw new EOFException("Bytes to skip: " + toSkip + " actual: " + skipped);
        }
    }
    
    public static void skipFully(final InputStream input, final long toSkip, final Supplier<byte[]> skipBufferSupplier) throws IOException {
        if (toSkip < 0L) {
            throw new IllegalArgumentException("Bytes to skip must not be negative: " + toSkip);
        }
        final long skipped = skip(input, toSkip, skipBufferSupplier);
        if (skipped != toSkip) {
            throw new EOFException("Bytes to skip: " + toSkip + " actual: " + skipped);
        }
    }
    
    public static void skipFully(final ReadableByteChannel input, final long toSkip) throws IOException {
        if (toSkip < 0L) {
            throw new IllegalArgumentException("Bytes to skip must not be negative: " + toSkip);
        }
        final long skipped = skip(input, toSkip);
        if (skipped != toSkip) {
            throw new EOFException("Bytes to skip: " + toSkip + " actual: " + skipped);
        }
    }
    
    public static void skipFully(final Reader reader, final long toSkip) throws IOException {
        final long skipped = skip(reader, toSkip);
        if (skipped != toSkip) {
            throw new EOFException("Chars to skip: " + toSkip + " actual: " + skipped);
        }
    }
    
    public static InputStream toBufferedInputStream(final InputStream input) throws IOException {
        return org.apache.commons.io.output.ByteArrayOutputStream.toBufferedInputStream(input);
    }
    
    public static InputStream toBufferedInputStream(final InputStream input, final int size) throws IOException {
        return org.apache.commons.io.output.ByteArrayOutputStream.toBufferedInputStream(input, size);
    }
    
    public static BufferedReader toBufferedReader(final Reader reader) {
        return (BufferedReader)((reader instanceof BufferedReader) ? reader : new BufferedReader(reader));
    }
    
    public static BufferedReader toBufferedReader(final Reader reader, final int size) {
        return (BufferedReader)((reader instanceof BufferedReader) ? reader : new BufferedReader(reader, size));
    }
    
    public static byte[] toByteArray(final InputStream inputStream) throws IOException {
        try (final UnsynchronizedByteArrayOutputStream ubaOutput = UnsynchronizedByteArrayOutputStream.builder().get();
             final ThresholdingOutputStream thresholdOutput = new ThresholdingOutputStream(Integer.MAX_VALUE, (IOConsumer<ThresholdingOutputStream>)(os -> {
            throw new IllegalArgumentException(String.format("Cannot read more than %,d into a byte array", Integer.MAX_VALUE));
        }), (IOFunction<ThresholdingOutputStream, OutputStream>)(os -> ubaOutput))) {
            copy(inputStream, thresholdOutput);
            return ubaOutput.toByteArray();
        }
    }
    
    public static byte[] toByteArray(final InputStream input, final int size) throws IOException {
        if (size == 0) {
            return IOUtils.EMPTY_BYTE_ARRAY;
        }
        final InputStream obj = Objects.requireNonNull(input, "input");
        Objects.requireNonNull(obj);
        return toByteArray((IOTriFunction<byte[], Integer, Integer, Integer>)obj::read, size);
    }
    
    public static byte[] toByteArray(final InputStream input, final long size) throws IOException {
        if (size > 2147483647L) {
            throw new IllegalArgumentException("Size cannot be greater than Integer max value: " + size);
        }
        return toByteArray(input, (int)size);
    }
    
    static byte[] toByteArray(final IOTriFunction<byte[], Integer, Integer, Integer> input, final int size) throws IOException {
        if (size < 0) {
            throw new IllegalArgumentException("Size must be equal or greater than zero: " + size);
        }
        if (size == 0) {
            return IOUtils.EMPTY_BYTE_ARRAY;
        }
        byte[] data;
        int offset;
        int read;
        for (data = byteArray(size), offset = 0; offset < size && (read = (int)input.apply((Object)data, (Object)offset, (Object)(size - offset))) != -1; offset += read) {}
        if (offset != size) {
            throw new IOException("Unexpected read size, current: " + offset + ", expected: " + size);
        }
        return data;
    }
    
    @Deprecated
    public static byte[] toByteArray(final Reader reader) throws IOException {
        return toByteArray(reader, Charset.defaultCharset());
    }
    
    public static byte[] toByteArray(final Reader reader, final Charset charset) throws IOException {
        try (final org.apache.commons.io.output.ByteArrayOutputStream output = new org.apache.commons.io.output.ByteArrayOutputStream()) {
            copy(reader, output, charset);
            return output.toByteArray();
        }
    }
    
    public static byte[] toByteArray(final Reader reader, final String charsetName) throws IOException {
        return toByteArray(reader, Charsets.toCharset(charsetName));
    }
    
    @Deprecated
    public static byte[] toByteArray(final String input) {
        return input.getBytes(Charset.defaultCharset());
    }
    
    public static byte[] toByteArray(final URI uri) throws IOException {
        return toByteArray(uri.toURL());
    }
    
    public static byte[] toByteArray(final URL url) throws IOException {
        try (final CloseableURLConnection urlConnection = CloseableURLConnection.open(url)) {
            return toByteArray(urlConnection);
        }
    }
    
    public static byte[] toByteArray(final URLConnection urlConnection) throws IOException {
        try (final InputStream inputStream = urlConnection.getInputStream()) {
            return toByteArray(inputStream);
        }
    }
    
    @Deprecated
    public static char[] toCharArray(final InputStream inputStream) throws IOException {
        return toCharArray(inputStream, Charset.defaultCharset());
    }
    
    public static char[] toCharArray(final InputStream inputStream, final Charset charset) throws IOException {
        final CharArrayWriter writer = new CharArrayWriter();
        copy(inputStream, writer, charset);
        return writer.toCharArray();
    }
    
    public static char[] toCharArray(final InputStream inputStream, final String charsetName) throws IOException {
        return toCharArray(inputStream, Charsets.toCharset(charsetName));
    }
    
    public static char[] toCharArray(final Reader reader) throws IOException {
        final CharArrayWriter sw = new CharArrayWriter();
        copy(reader, sw);
        return sw.toCharArray();
    }
    
    @Deprecated
    public static InputStream toInputStream(final CharSequence input) {
        return toInputStream(input, Charset.defaultCharset());
    }
    
    public static InputStream toInputStream(final CharSequence input, final Charset charset) {
        return toInputStream(input.toString(), charset);
    }
    
    public static InputStream toInputStream(final CharSequence input, final String charsetName) {
        return toInputStream(input, Charsets.toCharset(charsetName));
    }
    
    @Deprecated
    public static InputStream toInputStream(final String input) {
        return toInputStream(input, Charset.defaultCharset());
    }
    
    public static InputStream toInputStream(final String input, final Charset charset) {
        return new ByteArrayInputStream(input.getBytes(Charsets.toCharset(charset)));
    }
    
    public static InputStream toInputStream(final String input, final String charsetName) {
        return new ByteArrayInputStream(input.getBytes(Charsets.toCharset(charsetName)));
    }
    
    @Deprecated
    public static String toString(final byte[] input) {
        return new String(input, Charset.defaultCharset());
    }
    
    public static String toString(final byte[] input, final String charsetName) {
        return new String(input, Charsets.toCharset(charsetName));
    }
    
    @Deprecated
    public static String toString(final InputStream input) throws IOException {
        return toString(input, Charset.defaultCharset());
    }
    
    public static String toString(final InputStream input, final Charset charset) throws IOException {
        try (final StringBuilderWriter sw = new StringBuilderWriter()) {
            copy(input, sw, charset);
            return sw.toString();
        }
    }
    
    public static String toString(final InputStream input, final String charsetName) throws IOException {
        return toString(input, Charsets.toCharset(charsetName));
    }
    
    public static String toString(final IOSupplier<InputStream> input, final Charset charset) throws IOException {
        return toString(input, charset, (IOSupplier<String>)(() -> {
            throw new NullPointerException("input");
        }));
    }
    
    public static String toString(final IOSupplier<InputStream> input, final Charset charset, final IOSupplier<String> defaultString) throws IOException {
        if (input == null) {
            return (String)defaultString.get();
        }
        try (final InputStream inputStream = (InputStream)input.get()) {
            return (String)((inputStream != null) ? toString(inputStream, charset) : defaultString.get());
        }
    }
    
    public static String toString(final Reader reader) throws IOException {
        try (final StringBuilderWriter sw = new StringBuilderWriter()) {
            copy(reader, sw);
            return sw.toString();
        }
    }
    
    @Deprecated
    public static String toString(final URI uri) throws IOException {
        return toString(uri, Charset.defaultCharset());
    }
    
    public static String toString(final URI uri, final Charset encoding) throws IOException {
        return toString(uri.toURL(), Charsets.toCharset(encoding));
    }
    
    public static String toString(final URI uri, final String charsetName) throws IOException {
        return toString(uri, Charsets.toCharset(charsetName));
    }
    
    @Deprecated
    public static String toString(final URL url) throws IOException {
        return toString(url, Charset.defaultCharset());
    }
    
    public static String toString(final URL url, final Charset encoding) throws IOException {
        Objects.requireNonNull(url);
        return toString((IOSupplier<InputStream>)url::openStream, encoding);
    }
    
    public static String toString(final URL url, final String charsetName) throws IOException {
        return toString(url, Charsets.toCharset(charsetName));
    }
    
    public static void write(final byte[] data, final OutputStream output) throws IOException {
        if (data != null) {
            output.write(data);
        }
    }
    
    @Deprecated
    public static void write(final byte[] data, final Writer writer) throws IOException {
        write(data, writer, Charset.defaultCharset());
    }
    
    public static void write(final byte[] data, final Writer writer, final Charset charset) throws IOException {
        if (data != null) {
            writer.write(new String(data, Charsets.toCharset(charset)));
        }
    }
    
    public static void write(final byte[] data, final Writer writer, final String charsetName) throws IOException {
        write(data, writer, Charsets.toCharset(charsetName));
    }
    
    @Deprecated
    public static void write(final char[] data, final OutputStream output) throws IOException {
        write(data, output, Charset.defaultCharset());
    }
    
    public static void write(final char[] data, final OutputStream output, final Charset charset) throws IOException {
        if (data != null) {
            write(new String(data), output, charset);
        }
    }
    
    public static void write(final char[] data, final OutputStream output, final String charsetName) throws IOException {
        write(data, output, Charsets.toCharset(charsetName));
    }
    
    public static void write(final char[] data, final Writer writer) throws IOException {
        if (data != null) {
            writer.write(data);
        }
    }
    
    @Deprecated
    public static void write(final CharSequence data, final OutputStream output) throws IOException {
        write(data, output, Charset.defaultCharset());
    }
    
    public static void write(final CharSequence data, final OutputStream output, final Charset charset) throws IOException {
        if (data != null) {
            write(data.toString(), output, charset);
        }
    }
    
    public static void write(final CharSequence data, final OutputStream output, final String charsetName) throws IOException {
        write(data, output, Charsets.toCharset(charsetName));
    }
    
    public static void write(final CharSequence data, final Writer writer) throws IOException {
        if (data != null) {
            write(data.toString(), writer);
        }
    }
    
    @Deprecated
    public static void write(final String data, final OutputStream output) throws IOException {
        write(data, output, Charset.defaultCharset());
    }
    
    public static void write(final String data, final OutputStream output, final Charset charset) throws IOException {
        if (data != null) {
            Channels.newChannel(output).write(Charsets.toCharset(charset).encode(data));
        }
    }
    
    public static void write(final String data, final OutputStream output, final String charsetName) throws IOException {
        write(data, output, Charsets.toCharset(charsetName));
    }
    
    public static void write(final String data, final Writer writer) throws IOException {
        if (data != null) {
            writer.write(data);
        }
    }
    
    @Deprecated
    public static void write(final StringBuffer data, final OutputStream output) throws IOException {
        write(data, output, null);
    }
    
    @Deprecated
    public static void write(final StringBuffer data, final OutputStream output, final String charsetName) throws IOException {
        if (data != null) {
            write(data.toString(), output, Charsets.toCharset(charsetName));
        }
    }
    
    @Deprecated
    public static void write(final StringBuffer data, final Writer writer) throws IOException {
        if (data != null) {
            writer.write(data.toString());
        }
    }
    
    public static void writeChunked(final byte[] data, final OutputStream output) throws IOException {
        if (data != null) {
            int chunk;
            for (int bytes = data.length, offset = 0; bytes > 0; bytes -= chunk, offset += chunk) {
                chunk = Math.min(bytes, 8192);
                output.write(data, offset, chunk);
            }
        }
    }
    
    public static void writeChunked(final char[] data, final Writer writer) throws IOException {
        if (data != null) {
            int chunk;
            for (int bytes = data.length, offset = 0; bytes > 0; bytes -= chunk, offset += chunk) {
                chunk = Math.min(bytes, 8192);
                writer.write(data, offset, chunk);
            }
        }
    }
    
    @Deprecated
    public static void writeLines(final Collection<?> lines, final String lineEnding, final OutputStream output) throws IOException {
        writeLines(lines, lineEnding, output, Charset.defaultCharset());
    }
    
    public static void writeLines(final Collection<?> lines, String lineEnding, final OutputStream output, Charset charset) throws IOException {
        if (lines == null) {
            return;
        }
        if (lineEnding == null) {
            lineEnding = System.lineSeparator();
        }
        if (StandardCharsets.UTF_16.equals(charset)) {
            charset = StandardCharsets.UTF_16BE;
        }
        final byte[] eolBytes = lineEnding.getBytes(charset);
        for (final Object line : lines) {
            if (line != null) {
                write(line.toString(), output, charset);
            }
            output.write(eolBytes);
        }
    }
    
    public static void writeLines(final Collection<?> lines, final String lineEnding, final OutputStream output, final String charsetName) throws IOException {
        writeLines(lines, lineEnding, output, Charsets.toCharset(charsetName));
    }
    
    public static void writeLines(final Collection<?> lines, String lineEnding, final Writer writer) throws IOException {
        if (lines == null) {
            return;
        }
        if (lineEnding == null) {
            lineEnding = System.lineSeparator();
        }
        for (final Object line : lines) {
            if (line != null) {
                writer.write(line.toString());
            }
            writer.write(lineEnding);
        }
    }
    
    public static Writer writer(final Appendable appendable) {
        Objects.requireNonNull(appendable, "appendable");
        if (appendable instanceof Writer) {
            return (Writer)appendable;
        }
        if (appendable instanceof StringBuilder) {
            return new StringBuilderWriter((StringBuilder)appendable);
        }
        return new AppendableWriter<Object>((Object)appendable);
    }
    
    @Deprecated
    public IOUtils() {
    }
    
    static {
        DIR_SEPARATOR = File.separatorChar;
        EMPTY_BYTE_ARRAY = new byte[0];
        LINE_SEPARATOR = System.lineSeparator();
        LINE_SEPARATOR_UNIX = StandardLineSeparator.LF.getString();
        LINE_SEPARATOR_WINDOWS = StandardLineSeparator.CRLF.getString();
        SCRATCH_BYTE_BUFFER_RW = ThreadLocal.withInitial((Supplier<? extends byte[]>)IOUtils::byteArray);
        SCRATCH_BYTE_BUFFER_WO = byteArray();
        SCRATCH_CHAR_BUFFER_RW = ThreadLocal.withInitial((Supplier<? extends char[]>)IOUtils::charArray);
        SCRATCH_CHAR_BUFFER_WO = charArray();
    }
}
