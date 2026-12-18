// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.meta.tags;

import org.jetbrains.annotations.NotNull;

@Deprecated(since = "1.14", forRemoval = true)
public interface ItemTagType<T, Z>
{
    public static final ItemTagType<Byte, Byte> BYTE = new PrimitiveTagType<Byte>(Byte.class);
    public static final ItemTagType<Short, Short> SHORT = new PrimitiveTagType<Short>(Short.class);
    public static final ItemTagType<Integer, Integer> INTEGER = new PrimitiveTagType<Integer>(Integer.class);
    public static final ItemTagType<Long, Long> LONG = new PrimitiveTagType<Long>(Long.class);
    public static final ItemTagType<Float, Float> FLOAT = new PrimitiveTagType<Float>(Float.class);
    public static final ItemTagType<Double, Double> DOUBLE = new PrimitiveTagType<Double>(Double.class);
    public static final ItemTagType<String, String> STRING = new PrimitiveTagType<String>(String.class);
    public static final ItemTagType<byte[], byte[]> BYTE_ARRAY = new PrimitiveTagType<byte[]>(byte[].class);
    public static final ItemTagType<int[], int[]> INTEGER_ARRAY = new PrimitiveTagType<int[]>(int[].class);
    public static final ItemTagType<long[], long[]> LONG_ARRAY = new PrimitiveTagType<long[]>(long[].class);
    public static final ItemTagType<CustomItemTagContainer, CustomItemTagContainer> TAG_CONTAINER = new PrimitiveTagType<CustomItemTagContainer>(CustomItemTagContainer.class);
    
    @NotNull
    Class<T> getPrimitiveType();
    
    @NotNull
    Class<Z> getComplexType();
    
    @NotNull
    T toPrimitive(@NotNull final Z p0, @NotNull final ItemTagAdapterContext p1);
    
    @NotNull
    Z fromPrimitive(@NotNull final T p0, @NotNull final ItemTagAdapterContext p1);
    
    public static class PrimitiveTagType<T> implements ItemTagType<T, T>
    {
        private final Class<T> primitiveType;
        
        PrimitiveTagType(@NotNull final Class<T> primitiveType) {
            this.primitiveType = primitiveType;
        }
        
        @NotNull
        @Override
        public Class<T> getPrimitiveType() {
            return this.primitiveType;
        }
        
        @NotNull
        @Override
        public Class<T> getComplexType() {
            return this.primitiveType;
        }
        
        @NotNull
        @Override
        public T toPrimitive(@NotNull final T complex, @NotNull final ItemTagAdapterContext context) {
            return complex;
        }
        
        @NotNull
        @Override
        public T fromPrimitive(@NotNull final T primitive, @NotNull final ItemTagAdapterContext context) {
            return primitive;
        }
    }
}
