// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.lib.protobuf;

import java.util.RandomAccess;
import java.lang.reflect.Method;
import java.nio.Buffer;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;

public final class Internal
{
    static final Charset US_ASCII;
    static final Charset UTF_8;
    static final Charset ISO_8859_1;
    private static final int DEFAULT_BUFFER_SIZE = 4096;
    public static final byte[] EMPTY_BYTE_ARRAY;
    public static final ByteBuffer EMPTY_BYTE_BUFFER;
    public static final CodedInputStream EMPTY_CODED_INPUT_STREAM;
    
    private Internal() {
    }
    
    static <T> T checkNotNull(final T obj) {
        if (obj == null) {
            throw new NullPointerException();
        }
        return obj;
    }
    
    static <T> T checkNotNull(final T obj, final String message) {
        if (obj == null) {
            throw new NullPointerException(message);
        }
        return obj;
    }
    
    public static String stringDefaultValue(final String bytes) {
        return new String(bytes.getBytes(Internal.ISO_8859_1), Internal.UTF_8);
    }
    
    public static ByteString bytesDefaultValue(final String bytes) {
        return ByteString.copyFrom(bytes.getBytes(Internal.ISO_8859_1));
    }
    
    public static byte[] byteArrayDefaultValue(final String bytes) {
        return bytes.getBytes(Internal.ISO_8859_1);
    }
    
    public static ByteBuffer byteBufferDefaultValue(final String bytes) {
        return ByteBuffer.wrap(byteArrayDefaultValue(bytes));
    }
    
    public static ByteBuffer copyByteBuffer(final ByteBuffer source) {
        final ByteBuffer temp = source.duplicate();
        temp.clear();
        final ByteBuffer result = ByteBuffer.allocate(temp.capacity());
        result.put(temp);
        result.clear();
        return result;
    }
    
    public static boolean isValidUtf8(final ByteString byteString) {
        return byteString.isValidUtf8();
    }
    
    public static boolean isValidUtf8(final byte[] byteArray) {
        return Utf8.isValidUtf8(byteArray);
    }
    
    public static byte[] toByteArray(final String value) {
        return value.getBytes(Internal.UTF_8);
    }
    
    public static String toStringUtf8(final byte[] bytes) {
        return new String(bytes, Internal.UTF_8);
    }
    
    public static int hashLong(final long n) {
        return (int)(n ^ n >>> 32);
    }
    
    public static int hashBoolean(final boolean b) {
        return b ? 1231 : 1237;
    }
    
    public static int hashEnum(final EnumLite e) {
        return e.getNumber();
    }
    
    public static int hashEnumList(final List<? extends EnumLite> list) {
        int hash = 1;
        for (final EnumLite e : list) {
            hash = 31 * hash + hashEnum(e);
        }
        return hash;
    }
    
    public static boolean equals(final List<byte[]> a, final List<byte[]> b) {
        if (a.size() != b.size()) {
            return false;
        }
        for (int i = 0; i < a.size(); ++i) {
            if (!Arrays.equals(a.get(i), b.get(i))) {
                return false;
            }
        }
        return true;
    }
    
    public static int hashCode(final List<byte[]> list) {
        int hash = 1;
        for (final byte[] bytes : list) {
            hash = 31 * hash + hashCode(bytes);
        }
        return hash;
    }
    
    public static int hashCode(final byte[] bytes) {
        return hashCode(bytes, 0, bytes.length);
    }
    
    static int hashCode(final byte[] bytes, final int offset, final int length) {
        final int h = partialHash(length, bytes, offset, length);
        return (h == 0) ? 1 : h;
    }
    
    static int partialHash(int h, final byte[] bytes, final int offset, final int length) {
        for (int i = offset; i < offset + length; ++i) {
            h = h * 31 + bytes[i];
        }
        return h;
    }
    
    public static boolean equalsByteBuffer(final ByteBuffer a, final ByteBuffer b) {
        if (a.capacity() != b.capacity()) {
            return false;
        }
        final ByteBuffer aDuplicate = a.duplicate();
        Java8Compatibility.clear((Buffer)aDuplicate);
        final ByteBuffer bDuplicate = b.duplicate();
        Java8Compatibility.clear((Buffer)bDuplicate);
        return aDuplicate.equals(bDuplicate);
    }
    
    public static boolean equalsByteBuffer(final List<ByteBuffer> a, final List<ByteBuffer> b) {
        if (a.size() != b.size()) {
            return false;
        }
        for (int i = 0; i < a.size(); ++i) {
            if (!equalsByteBuffer(a.get(i), b.get(i))) {
                return false;
            }
        }
        return true;
    }
    
    public static int hashCodeByteBuffer(final List<ByteBuffer> list) {
        int hash = 1;
        for (final ByteBuffer bytes : list) {
            hash = 31 * hash + hashCodeByteBuffer(bytes);
        }
        return hash;
    }
    
    public static int hashCodeByteBuffer(final ByteBuffer bytes) {
        if (bytes.hasArray()) {
            final int h = partialHash(bytes.capacity(), bytes.array(), bytes.arrayOffset(), bytes.capacity());
            return (h == 0) ? 1 : h;
        }
        final int bufferSize = (bytes.capacity() > 4096) ? 4096 : bytes.capacity();
        final byte[] buffer = new byte[bufferSize];
        final ByteBuffer duplicated = bytes.duplicate();
        Java8Compatibility.clear((Buffer)duplicated);
        int h2 = bytes.capacity();
        while (duplicated.remaining() > 0) {
            final int length = (duplicated.remaining() <= bufferSize) ? duplicated.remaining() : bufferSize;
            duplicated.get(buffer, 0, length);
            h2 = partialHash(h2, buffer, 0, length);
        }
        return (h2 == 0) ? 1 : h2;
    }
    
    public static <T extends MessageLite> T getDefaultInstance(final Class<T> clazz) {
        try {
            final Method method = clazz.getMethod("getDefaultInstance", (Class<?>[])new Class[0]);
            return (T)method.invoke(method, new Object[0]);
        }
        catch (final Exception e) {
            throw new RuntimeException("Failed to get default instance for " + clazz, e);
        }
    }
    
    static Object mergeMessage(final Object destination, final Object source) {
        return ((MessageLite)destination).toBuilder().mergeFrom((MessageLite)source).buildPartial();
    }
    
    static {
        US_ASCII = Charset.forName("US-ASCII");
        UTF_8 = Charset.forName("UTF-8");
        ISO_8859_1 = Charset.forName("ISO-8859-1");
        EMPTY_BYTE_ARRAY = new byte[0];
        EMPTY_BYTE_BUFFER = ByteBuffer.wrap(Internal.EMPTY_BYTE_ARRAY);
        EMPTY_CODED_INPUT_STREAM = CodedInputStream.newInstance(Internal.EMPTY_BYTE_ARRAY);
    }
    
    public interface IntList extends ProtobufList<Integer>
    {
        int getInt(final int index);
        
        void addInt(final int element);
        
        @CanIgnoreReturnValue
        int setInt(final int index, final int element);
        
        IntList mutableCopyWithCapacity(final int capacity);
    }
    
    public interface BooleanList extends ProtobufList<Boolean>
    {
        boolean getBoolean(final int index);
        
        void addBoolean(final boolean element);
        
        @CanIgnoreReturnValue
        boolean setBoolean(final int index, final boolean element);
        
        BooleanList mutableCopyWithCapacity(final int capacity);
    }
    
    public interface LongList extends ProtobufList<Long>
    {
        long getLong(final int index);
        
        void addLong(final long element);
        
        @CanIgnoreReturnValue
        long setLong(final int index, final long element);
        
        LongList mutableCopyWithCapacity(final int capacity);
    }
    
    public interface DoubleList extends ProtobufList<Double>
    {
        double getDouble(final int index);
        
        void addDouble(final double element);
        
        @CanIgnoreReturnValue
        double setDouble(final int index, final double element);
        
        DoubleList mutableCopyWithCapacity(final int capacity);
    }
    
    public interface FloatList extends ProtobufList<Float>
    {
        float getFloat(final int index);
        
        void addFloat(final float element);
        
        @CanIgnoreReturnValue
        float setFloat(final int index, final float element);
        
        FloatList mutableCopyWithCapacity(final int capacity);
    }
    
    public interface EnumLite
    {
        int getNumber();
    }
    
    public interface ProtobufList<E> extends List<E>, RandomAccess
    {
        void makeImmutable();
        
        boolean isModifiable();
        
        ProtobufList<E> mutableCopyWithCapacity(final int capacity);
    }
    
    public interface EnumLiteMap<T extends EnumLite>
    {
        T findValueByNumber(final int number);
    }
}
