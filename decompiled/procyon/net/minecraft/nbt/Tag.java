// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.nbt;

import java.util.function.Function;
import java.util.Optional;
import java.io.IOException;
import java.io.DataOutput;

public sealed interface Tag permits CompoundTag, CollectionTag, PrimitiveTag, EndTag
{
    public static final int OBJECT_HEADER = 8;
    public static final int ARRAY_HEADER = 12;
    public static final int OBJECT_REFERENCE = 4;
    public static final int STRING_SIZE = 28;
    public static final byte TAG_END = 0;
    public static final byte TAG_BYTE = 1;
    public static final byte TAG_SHORT = 2;
    public static final byte TAG_INT = 3;
    public static final byte TAG_LONG = 4;
    public static final byte TAG_FLOAT = 5;
    public static final byte TAG_DOUBLE = 6;
    public static final byte TAG_BYTE_ARRAY = 7;
    public static final byte TAG_STRING = 8;
    public static final byte TAG_LIST = 9;
    public static final byte TAG_COMPOUND = 10;
    public static final byte TAG_INT_ARRAY = 11;
    public static final byte TAG_LONG_ARRAY = 12;
    public static final int MAX_DEPTH = 512;
    
    void write(final DataOutput p0) throws IOException;
    
    String toString();
    
    byte getId();
    
    TagType<?> getType();
    
    Tag copy();
    
    int sizeInBytes();
    
    void accept(final TagVisitor p0);
    
    StreamTagVisitor.ValueResult accept(final StreamTagVisitor p0);
    
    default void acceptAsRoot(final StreamTagVisitor visitor) {
        final StreamTagVisitor.ValueResult valueResult = visitor.visitRootEntry(this.getType());
        if (valueResult == StreamTagVisitor.ValueResult.CONTINUE) {
            this.accept(visitor);
        }
    }
    
    default Optional<String> asString() {
        return Optional.empty();
    }
    
    default Optional<Number> asNumber() {
        return Optional.empty();
    }
    
    default Optional<Byte> asByte() {
        return this.asNumber().map((Function<? super Number, ? extends Byte>)Number::byteValue);
    }
    
    default Optional<Short> asShort() {
        return this.asNumber().map((Function<? super Number, ? extends Short>)Number::shortValue);
    }
    
    default Optional<Integer> asInt() {
        return this.asNumber().map((Function<? super Number, ? extends Integer>)Number::intValue);
    }
    
    default Optional<Long> asLong() {
        return this.asNumber().map((Function<? super Number, ? extends Long>)Number::longValue);
    }
    
    default Optional<Float> asFloat() {
        return this.asNumber().map((Function<? super Number, ? extends Float>)Number::floatValue);
    }
    
    default Optional<Double> asDouble() {
        return this.asNumber().map((Function<? super Number, ? extends Double>)Number::doubleValue);
    }
    
    default Optional<Boolean> asBoolean() {
        return this.asByte().map(_byte -> _byte != 0);
    }
    
    default Optional<byte[]> asByteArray() {
        return Optional.empty();
    }
    
    default Optional<int[]> asIntArray() {
        return Optional.empty();
    }
    
    default Optional<long[]> asLongArray() {
        return Optional.empty();
    }
    
    default Optional<CompoundTag> asCompound() {
        return Optional.empty();
    }
    
    default Optional<ListTag> asList() {
        return Optional.empty();
    }
}
