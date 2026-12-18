// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.persistence;

import org.jetbrains.annotations.NotNull;

public interface PersistentDataType<P, C>
{
    public static final PersistentDataType<Byte, Byte> BYTE = new PrimitivePersistentDataType<Byte>(Byte.class);
    public static final PersistentDataType<Short, Short> SHORT = new PrimitivePersistentDataType<Short>(Short.class);
    public static final PersistentDataType<Integer, Integer> INTEGER = new PrimitivePersistentDataType<Integer>(Integer.class);
    public static final PersistentDataType<Long, Long> LONG = new PrimitivePersistentDataType<Long>(Long.class);
    public static final PersistentDataType<Float, Float> FLOAT = new PrimitivePersistentDataType<Float>(Float.class);
    public static final PersistentDataType<Double, Double> DOUBLE = new PrimitivePersistentDataType<Double>(Double.class);
    public static final PersistentDataType<Byte, Boolean> BOOLEAN = new BooleanPersistentDataType();
    public static final PersistentDataType<String, String> STRING = new PrimitivePersistentDataType<String>(String.class);
    public static final PersistentDataType<byte[], byte[]> BYTE_ARRAY = new PrimitivePersistentDataType<byte[]>(byte[].class);
    public static final PersistentDataType<int[], int[]> INTEGER_ARRAY = new PrimitivePersistentDataType<int[]>(int[].class);
    public static final PersistentDataType<long[], long[]> LONG_ARRAY = new PrimitivePersistentDataType<long[]>(long[].class);
    @Deprecated(since = "1.20.4")
    public static final PersistentDataType<PersistentDataContainer[], PersistentDataContainer[]> TAG_CONTAINER_ARRAY = new PrimitivePersistentDataType<PersistentDataContainer[]>(PersistentDataContainer[].class);
    public static final PersistentDataType<PersistentDataContainer, PersistentDataContainer> TAG_CONTAINER = new PrimitivePersistentDataType<PersistentDataContainer>(PersistentDataContainer.class);
    public static final ListPersistentDataTypeProvider LIST = new ListPersistentDataTypeProvider();
    
    @NotNull
    Class<P> getPrimitiveType();
    
    @NotNull
    Class<C> getComplexType();
    
    @NotNull
    P toPrimitive(@NotNull final C p0, @NotNull final PersistentDataAdapterContext p1);
    
    @NotNull
    C fromPrimitive(@NotNull final P p0, @NotNull final PersistentDataAdapterContext p1);
    
    public static class PrimitivePersistentDataType<P> implements PersistentDataType<P, P>
    {
        private final Class<P> primitiveType;
        
        PrimitivePersistentDataType(@NotNull final Class<P> primitiveType) {
            this.primitiveType = primitiveType;
        }
        
        @NotNull
        @Override
        public Class<P> getPrimitiveType() {
            return this.primitiveType;
        }
        
        @NotNull
        @Override
        public Class<P> getComplexType() {
            return this.primitiveType;
        }
        
        @NotNull
        @Override
        public P toPrimitive(@NotNull final P complex, @NotNull final PersistentDataAdapterContext context) {
            return complex;
        }
        
        @NotNull
        @Override
        public P fromPrimitive(@NotNull final P primitive, @NotNull final PersistentDataAdapterContext context) {
            return primitive;
        }
    }
    
    public static class BooleanPersistentDataType implements PersistentDataType<Byte, Boolean>
    {
        @NotNull
        @Override
        public Class<Byte> getPrimitiveType() {
            return Byte.class;
        }
        
        @NotNull
        @Override
        public Class<Boolean> getComplexType() {
            return Boolean.class;
        }
        
        @NotNull
        @Override
        public Byte toPrimitive(@NotNull final Boolean complex, @NotNull final PersistentDataAdapterContext context) {
            return (byte)(((boolean)complex) ? 1 : 0);
        }
        
        @NotNull
        @Override
        public Boolean fromPrimitive(@NotNull final Byte primitive, @NotNull final PersistentDataAdapterContext context) {
            return primitive != 0;
        }
    }
}
