// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.types.nbt;

import java.lang.invoke.CallSite;
import java.lang.reflect.UndeclaredThrowableException;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.SwitchBootstraps;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles;
import java.util.Iterator;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ShortTag;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ByteArrayTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.EndTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.CompoundTag;
import ca.spottedleaf.dataconverter.minecraft.converters.helpers.CopyHelper;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.types.ListType;
import net.minecraft.nbt.Tag;
import ca.spottedleaf.dataconverter.types.TypeUtil;

public final class NBTTypeUtil implements TypeUtil<Tag>
{
    @Override
    public ListType createEmptyList() {
        return new NBTListType();
    }
    
    @Override
    public MapType createEmptyMap() {
        return new NBTMapType();
    }
    
    @Override
    public Object convertTo(final Object valueGeneric, final TypeUtil<?> to) {
        if (valueGeneric == null || valueGeneric instanceof String || valueGeneric instanceof Boolean) {
            return valueGeneric;
        }
        if (valueGeneric instanceof final Number number) {
            if (CopyHelper.sanitizeNumber(number) == null) {
                throw new IllegalStateException("Unknown type: " + String.valueOf(number));
            }
            return number;
        }
        else {
            if (valueGeneric instanceof final NBTListType listType) {
                return convertNBT(to, listType.list);
            }
            if (valueGeneric instanceof final NBTMapType mapType) {
                return convertNBT(to, mapType.map);
            }
            throw new IllegalStateException("Unknown type: " + String.valueOf(valueGeneric));
        }
    }
    
    @Override
    public Object convertFromBaseToGeneric(final Tag input, final TypeUtil<?> to) {
        return convertNBTToGeneric(to, input);
    }
    
    @Override
    public Object baseToGeneric(final Tag input) {
        return switch (/* invokedynamic(!) */ProcyonInvokeDynamicHelper_4.invoke(input, false)) {
            case 0 -> {
                final CompoundTag ct = (CompoundTag)input;
                yield new NBTMapType(ct);
            }
            case 1 -> {
                final ListTag lt = (ListTag)input;
                yield new NBTListType(lt);
            }
            case 2 -> {
                final EndTag endTag = (EndTag)input;
                yield null;
            }
            case 3 -> {
                final StringTag st = (StringTag)input;
                yield st.value();
            }
            case 4 -> {
                final ByteArrayTag bt = (ByteArrayTag)input;
                yield bt.getAsByteArray();
            }
            case 5 -> {
                final IntArrayTag it = (IntArrayTag)input;
                yield it.getAsIntArray();
            }
            case 6 -> {
                final LongArrayTag lt2 = (LongArrayTag)input;
                yield lt2.getAsLongArray();
            }
            case 7 -> {
                final NumericTag nt = (NumericTag)input;
                yield nt.box();
            }
            case -1 -> null;
            default -> throw new IllegalStateException("Unknown tag: " + String.valueOf(input));
        };
    }
    
    @Override
    public Tag genericToBase(final Object input) {
        return switch (/* invokedynamic(!) */ProcyonInvokeDynamicHelper_5.invoke(input, false)) {
            case -1 -> EndTag.INSTANCE;
            case 0 -> {
                final NBTMapType mapType = (NBTMapType)input;
                yield mapType.map;
            }
            case 1 -> {
                final NBTListType listType = (NBTListType)input;
                yield listType.list;
            }
            case 2 -> {
                final String string = (String)input;
                yield StringTag.valueOf(string);
            }
            case 3 -> {
                final Boolean bool = (Boolean)input;
                yield ByteTag.valueOf(bool);
            }
            case 4 -> {
                final Byte b = (Byte)input;
                yield ByteTag.valueOf(b);
            }
            case 5 -> {
                final Short s = (Short)input;
                yield ShortTag.valueOf(s);
            }
            case 6 -> {
                final Integer i = (Integer)input;
                yield IntTag.valueOf(i);
            }
            case 7 -> {
                final Long l = (Long)input;
                yield LongTag.valueOf(l);
            }
            case 8 -> {
                final byte[] bytes = (byte[])input;
                yield new ByteArrayTag(bytes);
            }
            case 9 -> {
                final int[] ints = (int[])input;
                yield new IntArrayTag(ints);
            }
            case 10 -> {
                final long[] longs = (long[])input;
                yield new LongArrayTag(longs);
            }
            default -> throw new IllegalStateException("Unrecognized type " + String.valueOf(input));
        };
    }
    
    private static Object convertNBTToGeneric(final TypeUtil<?> to, final Tag nbt) {
        return switch (/* invokedynamic(!) */ProcyonInvokeDynamicHelper_6.invoke(nbt, false)) {
            case 0 -> {
                final CompoundTag ct = (CompoundTag)nbt;
                yield convertNBT(to, ct);
            }
            case 1 -> {
                final ListTag lt = (ListTag)nbt;
                yield convertNBT(to, lt);
            }
            case 2 -> {
                final EndTag endTag = (EndTag)nbt;
                yield null;
            }
            case 3 -> {
                final StringTag st = (StringTag)nbt;
                yield st.value();
            }
            case 4 -> {
                final ByteArrayTag bt = (ByteArrayTag)nbt;
                yield bt.getAsByteArray();
            }
            case 5 -> {
                final IntArrayTag it = (IntArrayTag)nbt;
                yield it.getAsIntArray();
            }
            case 6 -> {
                final LongArrayTag lt2 = (LongArrayTag)nbt;
                yield lt2.getAsLongArray();
            }
            case 7 -> {
                final NumericTag nt = (NumericTag)nbt;
                yield nt.box();
            }
            case -1 -> null;
            default -> throw new IllegalStateException("Unknown tag: " + String.valueOf(nbt));
        };
    }
    
    public static MapType convertNBT(final TypeUtil<?> to, final CompoundTag nbt) {
        final MapType ret = to.createEmptyMap();
        for (final String key : nbt.keySet()) {
            ret.setGeneric(key, convertNBTToGeneric(to, nbt.get(key)));
        }
        return ret;
    }
    
    public static ListType convertNBT(final TypeUtil<?> to, final ListTag nbt) {
        final ListType ret = to.createEmptyList();
        for (int i = 0, len = nbt.size(); i < len; ++i) {
            ret.addGeneric(convertNBTToGeneric(to, nbt.get(i)));
        }
        return ret;
    }
    
    // This helper class was generated by Procyon to approximate the behavior of an
    // 'invokedynamic' instruction that it doesn't know how to interpret.
    private static final class ProcyonInvokeDynamicHelper_4
    {
        private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
        private static MethodHandle handle;
        private static volatile int fence;
        
        private static MethodHandle handle() {
            final MethodHandle handle = ProcyonInvokeDynamicHelper_4.handle;
            if (handle != null)
                return handle;
            return ProcyonInvokeDynamicHelper_4.ensureHandle();
        }
        
        private static MethodHandle ensureHandle() {
            ProcyonInvokeDynamicHelper_4.fence = 0;
            MethodHandle handle = ProcyonInvokeDynamicHelper_4.handle;
            if (handle == null) {
                MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_4.LOOKUP;
                try {
                    handle = ((CallSite)SwitchBootstraps.typeSwitch(lookup, "typeSwitch", MethodType.methodType(int.class, Object.class, int.class), CompoundTag.class, ListTag.class, EndTag.class, StringTag.class, ByteArrayTag.class, IntArrayTag.class, LongArrayTag.class, NumericTag.class)).dynamicInvoker();
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
                ProcyonInvokeDynamicHelper_4.fence = 1;
                ProcyonInvokeDynamicHelper_4.handle = handle;
                ProcyonInvokeDynamicHelper_4.fence = 0;
            }
            return handle;
        }
        
        private static int invoke(Object p0, int p1) {
            try {
                return ProcyonInvokeDynamicHelper_4.handle().invokeExact(p0, p1);
            }
            catch (Throwable t) {
                throw new UndeclaredThrowableException(t);
            }
        }
    }
    
    // This helper class was generated by Procyon to approximate the behavior of an
    // 'invokedynamic' instruction that it doesn't know how to interpret.
    private static final class ProcyonInvokeDynamicHelper_5
    {
        private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
        private static MethodHandle handle;
        private static volatile int fence;
        
        private static MethodHandle handle() {
            final MethodHandle handle = ProcyonInvokeDynamicHelper_5.handle;
            if (handle != null)
                return handle;
            return ProcyonInvokeDynamicHelper_5.ensureHandle();
        }
        
        private static MethodHandle ensureHandle() {
            ProcyonInvokeDynamicHelper_5.fence = 0;
            MethodHandle handle = ProcyonInvokeDynamicHelper_5.handle;
            if (handle == null) {
                MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_5.LOOKUP;
                try {
                    handle = ((CallSite)SwitchBootstraps.typeSwitch(lookup, "typeSwitch", MethodType.methodType(int.class, Object.class, int.class), NBTMapType.class, NBTListType.class, String.class, Boolean.class, Byte.class, Short.class, Integer.class, Long.class, byte[].class, int[].class, long[].class)).dynamicInvoker();
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
                ProcyonInvokeDynamicHelper_5.fence = 1;
                ProcyonInvokeDynamicHelper_5.handle = handle;
                ProcyonInvokeDynamicHelper_5.fence = 0;
            }
            return handle;
        }
        
        private static int invoke(Object p0, int p1) {
            try {
                return ProcyonInvokeDynamicHelper_5.handle().invokeExact(p0, p1);
            }
            catch (Throwable t) {
                throw new UndeclaredThrowableException(t);
            }
        }
    }
    
    // This helper class was generated by Procyon to approximate the behavior of an
    // 'invokedynamic' instruction that it doesn't know how to interpret.
    private static final class ProcyonInvokeDynamicHelper_6
    {
        private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
        private static MethodHandle handle;
        private static volatile int fence;
        
        private static MethodHandle handle() {
            final MethodHandle handle = ProcyonInvokeDynamicHelper_6.handle;
            if (handle != null)
                return handle;
            return ProcyonInvokeDynamicHelper_6.ensureHandle();
        }
        
        private static MethodHandle ensureHandle() {
            ProcyonInvokeDynamicHelper_6.fence = 0;
            MethodHandle handle = ProcyonInvokeDynamicHelper_6.handle;
            if (handle == null) {
                MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_6.LOOKUP;
                try {
                    handle = ((CallSite)SwitchBootstraps.typeSwitch(lookup, "typeSwitch", MethodType.methodType(int.class, Object.class, int.class), CompoundTag.class, ListTag.class, EndTag.class, StringTag.class, ByteArrayTag.class, IntArrayTag.class, LongArrayTag.class, NumericTag.class)).dynamicInvoker();
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
                ProcyonInvokeDynamicHelper_6.fence = 1;
                ProcyonInvokeDynamicHelper_6.handle = handle;
                ProcyonInvokeDynamicHelper_6.fence = 0;
            }
            return handle;
        }
        
        private static int invoke(Object p0, int p1) {
            try {
                return ProcyonInvokeDynamicHelper_6.handle().invokeExact(p0, p1);
            }
            catch (Throwable t) {
                throw new UndeclaredThrowableException(t);
            }
        }
    }
}
