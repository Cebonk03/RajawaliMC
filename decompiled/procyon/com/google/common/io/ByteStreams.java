// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.io;

import java.io.FilterInputStream;
import java.io.EOFException;
import java.io.ByteArrayOutputStream;
import java.io.ByteArrayInputStream;
import java.util.ArrayDeque;
import java.util.Arrays;
import com.google.common.math.IntMath;
import java.util.Queue;
import com.google.common.annotations.J2ktIncompatible;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.WritableByteChannel;
import java.nio.channels.ReadableByteChannel;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import java.io.IOException;
import com.google.common.base.Preconditions;
import java.io.InputStream;
import java.io.OutputStream;
import com.google.common.annotations.GwtIncompatible;

@GwtIncompatible
public final class ByteStreams
{
    private static final int BUFFER_SIZE = 8192;
    private static final int ZERO_COPY_CHUNK_SIZE = 524288;
    private static final int MAX_ARRAY_LEN = 2147483639;
    private static final int TO_BYTE_ARRAY_DEQUE_SIZE = 20;
    private static final OutputStream NULL_OUTPUT_STREAM;
    
    static byte[] createBuffer() {
        return new byte[8192];
    }
    
    private ByteStreams() {
    }
    
    @CanIgnoreReturnValue
    public static long copy(final InputStream from, final OutputStream to) throws IOException {
        Preconditions.checkNotNull(from);
        Preconditions.checkNotNull(to);
        final byte[] buf = createBuffer();
        long total = 0L;
        while (true) {
            final int r = from.read(buf);
            if (r == -1) {
                break;
            }
            to.write(buf, 0, r);
            total += r;
        }
        return total;
    }
    
    @J2ktIncompatible
    @CanIgnoreReturnValue
    public static long copy(final ReadableByteChannel from, final WritableByteChannel to) throws IOException {
        Preconditions.checkNotNull(from);
        Preconditions.checkNotNull(to);
        if (from instanceof FileChannel) {
            final FileChannel sourceChannel = (FileChannel)from;
            long position;
            final long oldPosition = position = sourceChannel.position();
            long copied;
            do {
                copied = sourceChannel.transferTo(position, 524288L, to);
                position += copied;
                sourceChannel.position(position);
            } while (copied > 0L || position < sourceChannel.size());
            return position - oldPosition;
        }
        final ByteBuffer buf = ByteBuffer.wrap(createBuffer());
        long total = 0L;
        while (from.read(buf) != -1) {
            Java8Compatibility.flip((Buffer)buf);
            while (buf.hasRemaining()) {
                total += to.write(buf);
            }
            Java8Compatibility.clear((Buffer)buf);
        }
        return total;
    }
    
    private static byte[] toByteArrayInternal(final InputStream in, final Queue<byte[]> bufs, int totalLen) throws IOException {
        int bufSize;
        final int initialBufferSize = bufSize = Math.min(8192, Math.max(128, Integer.highestOneBit(totalLen) * 2));
        while (totalLen < 2147483639) {
            final byte[] buf = new byte[Math.min(bufSize, 2147483639 - totalLen)];
            bufs.add(buf);
            int r;
            for (int off = 0; off < buf.length; off += r, totalLen += r) {
                r = in.read(buf, off, buf.length - off);
                if (r == -1) {
                    return combineBuffers(bufs, totalLen);
                }
            }
            bufSize = IntMath.saturatedMultiply(bufSize, (bufSize < 4096) ? 4 : 2);
        }
        if (in.read() == -1) {
            return combineBuffers(bufs, 2147483639);
        }
        throw new OutOfMemoryError("input is too large to fit in a byte array");
    }
    
    private static byte[] combineBuffers(final Queue<byte[]> bufs, final int totalLen) {
        if (bufs.isEmpty()) {
            return new byte[0];
        }
        byte[] result = bufs.remove();
        if (result.length == totalLen) {
            return result;
        }
        int remaining = totalLen - result.length;
        result = Arrays.copyOf(result, totalLen);
        while (remaining > 0) {
            final byte[] buf = bufs.remove();
            final int bytesToCopy = Math.min(remaining, buf.length);
            final int resultOffset = totalLen - remaining;
            System.arraycopy(buf, 0, result, resultOffset, bytesToCopy);
            remaining -= bytesToCopy;
        }
        return result;
    }
    
    public static byte[] toByteArray(final InputStream in) throws IOException {
        Preconditions.checkNotNull(in);
        return toByteArrayInternal(in, new ArrayDeque<byte[]>(20), 0);
    }
    
    static byte[] toByteArray(final InputStream in, final long expectedSize) throws IOException {
        Preconditions.checkArgument(expectedSize >= 0L, "expectedSize (%s) must be non-negative", expectedSize);
        if (expectedSize > 2147483639L) {
            throw new OutOfMemoryError(expectedSize + " bytes is too large to fit in a byte array");
        }
        final byte[] bytes = new byte[(int)expectedSize];
        int read;
        for (int remaining = (int)expectedSize; remaining > 0; remaining -= read) {
            final int off = (int)expectedSize - remaining;
            read = in.read(bytes, off, remaining);
            if (read == -1) {
                return Arrays.copyOf(bytes, off);
            }
        }
        final int b = in.read();
        if (b == -1) {
            return bytes;
        }
        final Queue<byte[]> bufs = new ArrayDeque<byte[]>(22);
        bufs.add(bytes);
        bufs.add(new byte[] { (byte)b });
        return toByteArrayInternal(in, bufs, bytes.length + 1);
    }
    
    @CanIgnoreReturnValue
    public static long exhaust(final InputStream in) throws IOException {
        long total = 0L;
        final byte[] buf = createBuffer();
        long read;
        while ((read = in.read(buf)) != -1L) {
            total += read;
        }
        return total;
    }
    
    @J2ktIncompatible
    public static ByteArrayDataInput newDataInput(final byte[] bytes) {
        return newDataInput(new ByteArrayInputStream(bytes));
    }
    
    @J2ktIncompatible
    public static ByteArrayDataInput newDataInput(final byte[] bytes, final int start) {
        Preconditions.checkPositionIndex(start, bytes.length);
        return newDataInput(new ByteArrayInputStream(bytes, start, bytes.length - start));
    }
    
    @J2ktIncompatible
    public static ByteArrayDataInput newDataInput(final ByteArrayInputStream byteArrayInputStream) {
        return (ByteArrayDataInput)new ByteStreams.ByteArrayDataInputStream((ByteArrayInputStream)Preconditions.checkNotNull(byteArrayInputStream));
    }
    
    @J2ktIncompatible
    public static ByteArrayDataOutput newDataOutput() {
        return newDataOutput(new ByteArrayOutputStream());
    }
    
    @J2ktIncompatible
    public static ByteArrayDataOutput newDataOutput(final int size) {
        if (size < 0) {
            throw new IllegalArgumentException(String.format("Invalid size: %s", size));
        }
        return newDataOutput(new ByteArrayOutputStream(size));
    }
    
    @J2ktIncompatible
    public static ByteArrayDataOutput newDataOutput(final ByteArrayOutputStream byteArrayOutputStream) {
        return (ByteArrayDataOutput)new ByteStreams.ByteArrayDataOutputStream((ByteArrayOutputStream)Preconditions.checkNotNull(byteArrayOutputStream));
    }
    
    public static OutputStream nullOutputStream() {
        return ByteStreams.NULL_OUTPUT_STREAM;
    }
    
    @J2ktIncompatible
    public static InputStream limit(final InputStream in, final long limit) {
        return new LimitedInputStream(in, limit);
    }
    
    public static void readFully(final InputStream in, final byte[] b) throws IOException {
        readFully(in, b, 0, b.length);
    }
    
    public static void readFully(final InputStream in, final byte[] b, final int off, final int len) throws IOException {
        final int read = read(in, b, off, len);
        if (read != len) {
            throw new EOFException("reached end of stream after reading " + read + " bytes; " + len + " bytes expected");
        }
    }
    
    public static void skipFully(final InputStream in, final long n) throws IOException {
        final long skipped = skipUpTo(in, n);
        if (skipped < n) {
            throw new EOFException("reached end of stream after skipping " + skipped + " bytes; " + n + " bytes expected");
        }
    }
    
    static long skipUpTo(final InputStream in, final long n) throws IOException {
        long totalSkipped = 0L;
        byte[] buf = null;
        while (totalSkipped < n) {
            final long remaining = n - totalSkipped;
            long skipped = skipSafely(in, remaining);
            if (skipped == 0L) {
                final int skip = (int)Math.min(remaining, 8192L);
                if (buf == null) {
                    buf = new byte[skip];
                }
                if ((skipped = in.read(buf, 0, skip)) == -1L) {
                    break;
                }
            }
            totalSkipped += skipped;
        }
        return totalSkipped;
    }
    
    private static long skipSafely(final InputStream in, final long n) throws IOException {
        final int available = in.available();
        return (available == 0) ? 0L : in.skip(Math.min(available, n));
    }
    
    @CanIgnoreReturnValue
    @ParametricNullness
    @J2ktIncompatible
    public static <T> T readBytes(final InputStream input, final ByteProcessor<T> processor) throws IOException {
        Preconditions.checkNotNull(input);
        Preconditions.checkNotNull(processor);
        final byte[] buf = createBuffer();
        int read;
        do {
            read = input.read(buf);
        } while (read != -1 && processor.processBytes(buf, 0, read));
        return (T)processor.getResult();
    }
    
    @CanIgnoreReturnValue
    public static int read(final InputStream in, final byte[] b, final int off, final int len) throws IOException {
        Preconditions.checkNotNull(in);
        Preconditions.checkNotNull(b);
        if (len < 0) {
            throw new IndexOutOfBoundsException(String.format("len (%s) cannot be negative", len));
        }
        Preconditions.checkPositionIndexes(off, off + len, b.length);
        int total;
        int result;
        for (total = 0; total < len; total += result) {
            result = in.read(b, off + total, len - total);
            if (result == -1) {
                break;
            }
        }
        return total;
    }
    
    static boolean contentsEqual(final InputStream in1, final InputStream in2) throws IOException {
        final byte[] buf1 = createBuffer();
        final byte[] buf2 = createBuffer();
        while (true) {
            final int read1 = read(in1, buf1, 0, 8192);
            final int read2 = read(in2, buf2, 0, 8192);
            if (read1 != read2 || !arraysEqual(buf1, buf2, read1)) {
                return false;
            }
            if (read1 != 8192) {
                return true;
            }
        }
    }
    
    private static boolean arraysEqual(final byte[] array1, final byte[] array2, final int count) {
        for (int i = 0; i < count; ++i) {
            if (array1[i] != array2[i]) {
                return false;
            }
        }
        return true;
    }
    
    static {
        NULL_OUTPUT_STREAM = new OutputStream() {
            @Override
            public void write(final int b) {
            }
            
            @Override
            public void write(final byte[] b) {
                Preconditions.checkNotNull(b);
            }
            
            @Override
            public void write(final byte[] b, final int off, final int len) {
                Preconditions.checkNotNull(b);
                Preconditions.checkPositionIndexes(off, off + len, b.length);
            }
            
            @Override
            public String toString() {
                return "ByteStreams.nullOutputStream()";
            }
        };
    }
    
    @J2ktIncompatible
    private static final class LimitedInputStream extends FilterInputStream
    {
        private long left;
        private long mark;
        
        LimitedInputStream(final InputStream in, final long limit) {
            super(in);
            this.mark = -1L;
            Preconditions.checkNotNull(in);
            Preconditions.checkArgument(limit >= 0L, (Object)"limit must be non-negative");
            this.left = limit;
        }
        
        @Override
        public int available() throws IOException {
            return (int)Math.min(this.in.available(), this.left);
        }
        
        @Override
        public synchronized void mark(final int readLimit) {
            this.in.mark(readLimit);
            this.mark = this.left;
        }
        
        @Override
        public int read() throws IOException {
            if (this.left == 0L) {
                return -1;
            }
            final int result = this.in.read();
            if (result != -1) {
                --this.left;
            }
            return result;
        }
        
        @Override
        public int read(final byte[] b, final int off, int len) throws IOException {
            if (this.left == 0L) {
                return -1;
            }
            len = (int)Math.min(len, this.left);
            final int result = this.in.read(b, off, len);
            if (result != -1) {
                this.left -= result;
            }
            return result;
        }
        
        @Override
        public synchronized void reset() throws IOException {
            if (!this.in.markSupported()) {
                throw new IOException("Mark not supported");
            }
            if (this.mark == -1L) {
                throw new IOException("Mark not set");
            }
            this.in.reset();
            this.left = this.mark;
        }
        
        @Override
        public long skip(long n) throws IOException {
            n = Math.min(n, this.left);
            final long skipped = this.in.skip(n);
            this.left -= skipped;
            return skipped;
        }
    }
}
