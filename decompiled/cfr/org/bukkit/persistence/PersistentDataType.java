/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.persistence;

import org.bukkit.persistence.ListPersistentDataTypeProvider;
import org.bukkit.persistence.PersistentDataAdapterContext;
import org.bukkit.persistence.PersistentDataContainer;
import org.jetbrains.annotations.NotNull;

public interface PersistentDataType<P, C> {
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
    @Deprecated(since="1.20.4")
    public static final PersistentDataType<PersistentDataContainer[], PersistentDataContainer[]> TAG_CONTAINER_ARRAY = new PrimitivePersistentDataType<PersistentDataContainer[]>(PersistentDataContainer[].class);
    public static final PersistentDataType<PersistentDataContainer, PersistentDataContainer> TAG_CONTAINER = new PrimitivePersistentDataType<PersistentDataContainer>(PersistentDataContainer.class);
    public static final ListPersistentDataTypeProvider LIST = new ListPersistentDataTypeProvider();

    @NotNull
    public Class<P> getPrimitiveType();

    @NotNull
    public Class<C> getComplexType();

    @NotNull
    public P toPrimitive(@NotNull C var1, @NotNull PersistentDataAdapterContext var2);

    @NotNull
    public C fromPrimitive(@NotNull P var1, @NotNull PersistentDataAdapterContext var2);

    public static class PrimitivePersistentDataType<P>
    implements PersistentDataType<P, P> {
        private final Class<P> primitiveType;
        private static transient /* synthetic */ String CHjfrRASAU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        PrimitivePersistentDataType(@NotNull Class<P> primitiveType) {
            this.primitiveType = primitiveType;
        }

        @Override
        @NotNull
        public Class<P> getPrimitiveType() {
            return this.primitiveType;
        }

        @Override
        @NotNull
        public Class<P> getComplexType() {
            return this.primitiveType;
        }

        @Override
        @NotNull
        public P toPrimitive(@NotNull P complex, @NotNull PersistentDataAdapterContext context) {
            return complex;
        }

        @Override
        @NotNull
        public P fromPrimitive(@NotNull P primitive, @NotNull PersistentDataAdapterContext context) {
            return primitive;
        }
    }

    public static class BooleanPersistentDataType
    implements PersistentDataType<Byte, Boolean> {
        private static transient /* synthetic */ String hiXOLBvKVQ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        @NotNull
        public Class<Byte> getPrimitiveType() {
            return Byte.class;
        }

        @Override
        @NotNull
        public Class<Boolean> getComplexType() {
            return Boolean.class;
        }

        @Override
        @NotNull
        public Byte toPrimitive(@NotNull Boolean complex, @NotNull PersistentDataAdapterContext context) {
            return (byte)(complex != false ? 1 : 0);
        }

        @Override
        @NotNull
        public Boolean fromPrimitive(@NotNull Byte primitive, @NotNull PersistentDataAdapterContext context) {
            return primitive != 0;
        }
    }
}

