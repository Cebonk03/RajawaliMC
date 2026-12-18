// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.persistence;

import com.google.common.collect.Lists;
import java.util.List;
import org.jetbrains.annotations.NotNull;

public final class ListPersistentDataTypeProvider
{
    private static final ListPersistentDataType<Byte, Byte> BYTE;
    private static final ListPersistentDataType<Short, Short> SHORT;
    private static final ListPersistentDataType<Integer, Integer> INTEGER;
    private static final ListPersistentDataType<Long, Long> LONG;
    private static final ListPersistentDataType<Float, Float> FLOAT;
    private static final ListPersistentDataType<Double, Double> DOUBLE;
    private static final ListPersistentDataType<Byte, Boolean> BOOLEAN;
    private static final ListPersistentDataType<String, String> STRING;
    private static final ListPersistentDataType<byte[], byte[]> BYTE_ARRAY;
    private static final ListPersistentDataType<int[], int[]> INTEGER_ARRAY;
    private static final ListPersistentDataType<long[], long[]> LONG_ARRAY;
    private static final ListPersistentDataType<PersistentDataContainer, PersistentDataContainer> DATA_CONTAINER;
    
    ListPersistentDataTypeProvider() {
    }
    
    @NotNull
    public ListPersistentDataType<Byte, Byte> bytes() {
        return ListPersistentDataTypeProvider.BYTE;
    }
    
    @NotNull
    public ListPersistentDataType<Short, Short> shorts() {
        return ListPersistentDataTypeProvider.SHORT;
    }
    
    @NotNull
    public ListPersistentDataType<Integer, Integer> integers() {
        return ListPersistentDataTypeProvider.INTEGER;
    }
    
    @NotNull
    public ListPersistentDataType<Long, Long> longs() {
        return ListPersistentDataTypeProvider.LONG;
    }
    
    @NotNull
    public ListPersistentDataType<Float, Float> floats() {
        return ListPersistentDataTypeProvider.FLOAT;
    }
    
    @NotNull
    public ListPersistentDataType<Double, Double> doubles() {
        return ListPersistentDataTypeProvider.DOUBLE;
    }
    
    @NotNull
    public ListPersistentDataType<Byte, Boolean> booleans() {
        return ListPersistentDataTypeProvider.BOOLEAN;
    }
    
    @NotNull
    public ListPersistentDataType<String, String> strings() {
        return ListPersistentDataTypeProvider.STRING;
    }
    
    @NotNull
    public ListPersistentDataType<byte[], byte[]> byteArrays() {
        return ListPersistentDataTypeProvider.BYTE_ARRAY;
    }
    
    @NotNull
    public ListPersistentDataType<int[], int[]> integerArrays() {
        return ListPersistentDataTypeProvider.INTEGER_ARRAY;
    }
    
    @NotNull
    public ListPersistentDataType<long[], long[]> longArrays() {
        return ListPersistentDataTypeProvider.LONG_ARRAY;
    }
    
    @NotNull
    public ListPersistentDataType<PersistentDataContainer, PersistentDataContainer> dataContainers() {
        return ListPersistentDataTypeProvider.DATA_CONTAINER;
    }
    
    @NotNull
    public <P, C> ListPersistentDataType<P, C> listTypeFrom(@NotNull final PersistentDataType<P, C> elementType) {
        return new ListPersistentDataTypeImpl<P, C>(elementType);
    }
    
    static {
        BYTE = new ListPersistentDataTypeImpl<Byte, Byte>(PersistentDataType.BYTE);
        SHORT = new ListPersistentDataTypeImpl<Short, Short>(PersistentDataType.SHORT);
        INTEGER = new ListPersistentDataTypeImpl<Integer, Integer>(PersistentDataType.INTEGER);
        LONG = new ListPersistentDataTypeImpl<Long, Long>(PersistentDataType.LONG);
        FLOAT = new ListPersistentDataTypeImpl<Float, Float>(PersistentDataType.FLOAT);
        DOUBLE = new ListPersistentDataTypeImpl<Double, Double>(PersistentDataType.DOUBLE);
        BOOLEAN = new ListPersistentDataTypeImpl<Byte, Boolean>(PersistentDataType.BOOLEAN);
        STRING = new ListPersistentDataTypeImpl<String, String>(PersistentDataType.STRING);
        BYTE_ARRAY = new ListPersistentDataTypeImpl<byte[], byte[]>(PersistentDataType.BYTE_ARRAY);
        INTEGER_ARRAY = new ListPersistentDataTypeImpl<int[], int[]>(PersistentDataType.INTEGER_ARRAY);
        LONG_ARRAY = new ListPersistentDataTypeImpl<long[], long[]>(PersistentDataType.LONG_ARRAY);
        DATA_CONTAINER = new ListPersistentDataTypeImpl<PersistentDataContainer, PersistentDataContainer>(PersistentDataType.TAG_CONTAINER);
    }
    
    private static final class ListPersistentDataTypeImpl<P, C> implements ListPersistentDataType<P, C>
    {
        @NotNull
        private final PersistentDataType<P, C> innerType;
        
        private ListPersistentDataTypeImpl(@NotNull final PersistentDataType<P, C> innerType) {
            this.innerType = innerType;
        }
        
        @NotNull
        @Override
        public Class<List<P>> getPrimitiveType() {
            return (Class)List.class;
        }
        
        @NotNull
        @Override
        public Class<List<C>> getComplexType() {
            return (Class)List.class;
        }
        
        @NotNull
        @Override
        public List<P> toPrimitive(@NotNull final List<C> complex, @NotNull final PersistentDataAdapterContext context) {
            return Lists.transform(complex, s -> this.innerType.toPrimitive((C)s, context));
        }
        
        @NotNull
        @Override
        public List<C> fromPrimitive(@NotNull final List<P> primitive, @NotNull final PersistentDataAdapterContext context) {
            return Lists.transform(primitive, s -> this.innerType.fromPrimitive((P)s, context));
        }
        
        @NotNull
        @Override
        public PersistentDataType<P, C> elementType() {
            return this.innerType;
        }
    }
}
