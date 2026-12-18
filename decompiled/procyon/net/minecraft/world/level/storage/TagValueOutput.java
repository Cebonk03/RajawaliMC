// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage;

import java.lang.invoke.CallSite;
import java.lang.reflect.UndeclaredThrowableException;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.SwitchBootstraps;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles;
import java.util.AbstractList;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.nbt.ListTag;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.DataResult;
import java.util.Objects;
import com.mojang.serialization.Codec;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import com.mojang.serialization.DynamicOps;
import net.minecraft.util.ProblemReporter;

public class TagValueOutput implements ValueOutput
{
    private final ProblemReporter problemReporter;
    private final DynamicOps<Tag> ops;
    public final CompoundTag output;
    
    TagValueOutput(final ProblemReporter problemReporter, final DynamicOps<Tag> ops, final CompoundTag output) {
        this.problemReporter = problemReporter;
        this.ops = ops;
        this.output = output;
    }
    
    public static TagValueOutput createWrappingGlobal(final ProblemReporter problemReporter, final CompoundTag output) {
        return new TagValueOutput(problemReporter, NbtOps.INSTANCE, output);
    }
    
    public static TagValueOutput createWrappingWithContext(final ProblemReporter problemReporter, final HolderLookup.Provider lookup, final CompoundTag output) {
        return new TagValueOutput(problemReporter, (DynamicOps<Tag>)lookup.createSerializationContext((DynamicOps<Object>)NbtOps.INSTANCE), output);
    }
    
    public static TagValueOutput createWithContext(final ProblemReporter problemReporter, final HolderLookup.Provider lookup) {
        return new TagValueOutput(problemReporter, (DynamicOps<Tag>)lookup.createSerializationContext((DynamicOps<Object>)NbtOps.INSTANCE), new CompoundTag());
    }
    
    public static TagValueOutput createWithoutContext(final ProblemReporter problemReporter) {
        return new TagValueOutput(problemReporter, NbtOps.INSTANCE, new CompoundTag());
    }
    
    @Override
    public <T> void store(final String key, final Codec<T> codec, final T value) {
        final DataResult<Tag> encodeStart = codec.encodeStart(this.ops, value);
        Objects.requireNonNull(encodeStart);
        final DataResult.Error<Tag> error2 = (DataResult.Error<Tag>)encodeStart;
        switch (/* invokedynamic(!) */ProcyonInvokeDynamicHelper_42.invoke(error2, false)) {
            case 0: {
                final DataResult.Success<Tag> success = (DataResult.Success<Tag>)error2;
                this.output.put(key, success.value());
                break;
            }
            case 1: {
                final DataResult.Error<Tag> error = error2;
                this.problemReporter.report(new EncodeToFieldFailedProblem(key, value, error));
                error.partialValue().ifPresent(tag -> this.output.put(key, tag));
                break;
            }
            default: {
                throw new MatchException(null, null);
            }
        }
    }
    
    @Override
    public <T> void storeNullable(final String key, final Codec<T> codec, final T value) {
        if (value != null) {
            this.store(key, (Codec<Object>)codec, value);
        }
    }
    
    @Override
    public <T> void store(final MapCodec<T> codec, final T value) {
        final DataResult<Tag> encodeStart = codec.encoder().encodeStart(this.ops, value);
        Objects.requireNonNull(encodeStart);
        final DataResult.Error<Tag> error2 = (DataResult.Error<Tag>)encodeStart;
        switch (/* invokedynamic(!) */ProcyonInvokeDynamicHelper_43.invoke(error2, false)) {
            case 0: {
                final DataResult.Success<Tag> success = (DataResult.Success<Tag>)error2;
                this.output.merge(success.value());
                break;
            }
            case 1: {
                final DataResult.Error<Tag> error = error2;
                this.problemReporter.report(new EncodeToMapFailedProblem(value, error));
                error.partialValue().ifPresent(tag -> this.output.merge((CompoundTag)tag));
                break;
            }
            default: {
                throw new MatchException(null, null);
            }
        }
    }
    
    @Override
    public void putBoolean(final String key, final boolean value) {
        this.output.putBoolean(key, value);
    }
    
    @Override
    public void putByte(final String key, final byte value) {
        this.output.putByte(key, value);
    }
    
    @Override
    public void putShort(final String key, final short value) {
        this.output.putShort(key, value);
    }
    
    @Override
    public void putInt(final String key, final int value) {
        this.output.putInt(key, value);
    }
    
    @Override
    public void putLong(final String key, final long value) {
        this.output.putLong(key, value);
    }
    
    @Override
    public void putFloat(final String key, final float value) {
        this.output.putFloat(key, value);
    }
    
    @Override
    public void putDouble(final String key, final double value) {
        this.output.putDouble(key, value);
    }
    
    @Override
    public void putString(final String key, final String value) {
        this.output.putString(key, value);
    }
    
    @Override
    public void putIntArray(final String key, final int[] value) {
        this.output.putIntArray(key, value);
    }
    
    private ProblemReporter reporterForChild(final String name) {
        return this.problemReporter.forChild(new ProblemReporter.FieldPathElement(name));
    }
    
    @Override
    public ValueOutput child(final String key) {
        final CompoundTag compoundTag = new CompoundTag();
        this.output.put(key, compoundTag);
        return new TagValueOutput(this.reporterForChild(key), this.ops, compoundTag);
    }
    
    @Override
    public ValueOutputList childrenList(final String key) {
        final ListTag listTag = new ListTag();
        this.output.put(key, listTag);
        return new ListWrapper(key, this.problemReporter, this.ops, listTag);
    }
    
    @Override
    public <T> TypedOutputList<T> list(final String key, final Codec<T> elementCodec) {
        final ListTag listTag = new ListTag();
        this.output.put(key, listTag);
        return new TypedListWrapper<T>(this.problemReporter, key, this.ops, elementCodec, listTag);
    }
    
    @Override
    public void discard(final String key) {
        this.output.remove(key);
    }
    
    @Override
    public boolean isEmpty() {
        return this.output.isEmpty();
    }
    
    public CompoundTag buildResult() {
        return this.output;
    }
    
    record EncodeToFieldFailedProblem(String name, Object value, DataResult.Error<?> error) implements ProblemReporter.Problem {
        @Override
        public String description() {
            return "Failed to encode value '" + String.valueOf(this.value) + "' to field '" + this.name + "': " + this.error.message();
        }
    }
    
    record EncodeToListFailedProblem(String name, Object value, DataResult.Error<?> error) implements ProblemReporter.Problem {
        @Override
        public String description() {
            return "Failed to append value '" + String.valueOf(this.value) + "' to list '" + this.name + "': " + this.error.message();
        }
    }
    
    record EncodeToMapFailedProblem(Object value, DataResult.Error<?> error) implements ProblemReporter.Problem {
        @Override
        public String description() {
            return "Failed to merge value '" + String.valueOf(this.value) + "' to an object: " + this.error.message();
        }
    }
    
    static class ListWrapper implements ValueOutputList
    {
        private final String fieldName;
        private final ProblemReporter problemReporter;
        private final DynamicOps<Tag> ops;
        private final ListTag output;
        
        ListWrapper(final String fieldName, final ProblemReporter problemReporter, final DynamicOps<Tag> ops, final ListTag output) {
            this.fieldName = fieldName;
            this.problemReporter = problemReporter;
            this.ops = ops;
            this.output = output;
        }
        
        @Override
        public ValueOutput addChild() {
            final int size = this.output.size();
            final CompoundTag compoundTag = new CompoundTag();
            ((AbstractList<CompoundTag>)this.output).add(compoundTag);
            return new TagValueOutput(this.problemReporter.forChild(new ProblemReporter.IndexedFieldPathElement(this.fieldName, size)), this.ops, compoundTag);
        }
        
        @Override
        public void discardLast() {
            this.output.removeLast();
        }
        
        @Override
        public boolean isEmpty() {
            return this.output.isEmpty();
        }
    }
    
    static class TypedListWrapper<T> implements TypedOutputList<T>
    {
        private final ProblemReporter problemReporter;
        private final String name;
        private final DynamicOps<Tag> ops;
        private final Codec<T> codec;
        private final ListTag output;
        
        TypedListWrapper(final ProblemReporter problemReporter, final String name, final DynamicOps<Tag> ops, final Codec<T> codec, final ListTag output) {
            this.problemReporter = problemReporter;
            this.name = name;
            this.ops = ops;
            this.codec = codec;
            this.output = output;
        }
        
        @Override
        public void add(final T element) {
            final DataResult<Tag> encodeStart = this.codec.encodeStart(this.ops, element);
            Objects.requireNonNull(encodeStart);
            final DataResult.Error<Tag> error2 = (DataResult.Error<Tag>)encodeStart;
            switch (/* invokedynamic(!) */ProcyonInvokeDynamicHelper_44.invoke(error2, false)) {
                case 0: {
                    final DataResult.Success<Tag> success = (DataResult.Success<Tag>)error2;
                    this.output.add(success.value());
                    break;
                }
                case 1: {
                    final DataResult.Error<Tag> error = error2;
                    this.problemReporter.report(new EncodeToListFailedProblem(this.name, element, error));
                    final Optional<Tag> partialValue = error.partialValue();
                    final ListTag output = this.output;
                    Objects.requireNonNull(output);
                    partialValue.ifPresent(output::add);
                    break;
                }
                default: {
                    throw new MatchException(null, null);
                }
            }
        }
        
        @Override
        public boolean isEmpty() {
            return this.output.isEmpty();
        }
        
        // This helper class was generated by Procyon to approximate the behavior of an
        // 'invokedynamic' instruction that it doesn't know how to interpret.
        private static final class ProcyonInvokeDynamicHelper_44
        {
            private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
            private static MethodHandle handle;
            private static volatile int fence;
            
            private static MethodHandle handle() {
                final MethodHandle handle = ProcyonInvokeDynamicHelper_44.handle;
                if (handle != null)
                    return handle;
                return ProcyonInvokeDynamicHelper_44.ensureHandle();
            }
            
            private static MethodHandle ensureHandle() {
                ProcyonInvokeDynamicHelper_44.fence = 0;
                MethodHandle handle = ProcyonInvokeDynamicHelper_44.handle;
                if (handle == null) {
                    MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_44.LOOKUP;
                    try {
                        handle = ((CallSite)SwitchBootstraps.typeSwitch(lookup, "typeSwitch", MethodType.methodType(int.class, Object.class, int.class), DataResult.Success.class, DataResult.Error.class)).dynamicInvoker();
                    }
                    catch (Throwable t) {
                        throw new UndeclaredThrowableException(t);
                    }
                    ProcyonInvokeDynamicHelper_44.fence = 1;
                    ProcyonInvokeDynamicHelper_44.handle = handle;
                    ProcyonInvokeDynamicHelper_44.fence = 0;
                }
                return handle;
            }
            
            private static int invoke(Object p0, int p1) {
                try {
                    return ProcyonInvokeDynamicHelper_44.handle().invokeExact(p0, p1);
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
            }
        }
    }
    
    // This helper class was generated by Procyon to approximate the behavior of an
    // 'invokedynamic' instruction that it doesn't know how to interpret.
    private static final class ProcyonInvokeDynamicHelper_42
    {
        private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
        private static MethodHandle handle;
        private static volatile int fence;
        
        private static MethodHandle handle() {
            final MethodHandle handle = ProcyonInvokeDynamicHelper_42.handle;
            if (handle != null)
                return handle;
            return ProcyonInvokeDynamicHelper_42.ensureHandle();
        }
        
        private static MethodHandle ensureHandle() {
            ProcyonInvokeDynamicHelper_42.fence = 0;
            MethodHandle handle = ProcyonInvokeDynamicHelper_42.handle;
            if (handle == null) {
                MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_42.LOOKUP;
                try {
                    handle = ((CallSite)SwitchBootstraps.typeSwitch(lookup, "typeSwitch", MethodType.methodType(int.class, Object.class, int.class), DataResult.Success.class, DataResult.Error.class)).dynamicInvoker();
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
                ProcyonInvokeDynamicHelper_42.fence = 1;
                ProcyonInvokeDynamicHelper_42.handle = handle;
                ProcyonInvokeDynamicHelper_42.fence = 0;
            }
            return handle;
        }
        
        private static int invoke(Object p0, int p1) {
            try {
                return ProcyonInvokeDynamicHelper_42.handle().invokeExact(p0, p1);
            }
            catch (Throwable t) {
                throw new UndeclaredThrowableException(t);
            }
        }
    }
    
    // This helper class was generated by Procyon to approximate the behavior of an
    // 'invokedynamic' instruction that it doesn't know how to interpret.
    private static final class ProcyonInvokeDynamicHelper_43
    {
        private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
        private static MethodHandle handle;
        private static volatile int fence;
        
        private static MethodHandle handle() {
            final MethodHandle handle = ProcyonInvokeDynamicHelper_43.handle;
            if (handle != null)
                return handle;
            return ProcyonInvokeDynamicHelper_43.ensureHandle();
        }
        
        private static MethodHandle ensureHandle() {
            ProcyonInvokeDynamicHelper_43.fence = 0;
            MethodHandle handle = ProcyonInvokeDynamicHelper_43.handle;
            if (handle == null) {
                MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_43.LOOKUP;
                try {
                    handle = ((CallSite)SwitchBootstraps.typeSwitch(lookup, "typeSwitch", MethodType.methodType(int.class, Object.class, int.class), DataResult.Success.class, DataResult.Error.class)).dynamicInvoker();
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
                ProcyonInvokeDynamicHelper_43.fence = 1;
                ProcyonInvokeDynamicHelper_43.handle = handle;
                ProcyonInvokeDynamicHelper_43.fence = 0;
            }
            return handle;
        }
        
        private static int invoke(Object p0, int p1) {
            try {
                return ProcyonInvokeDynamicHelper_43.handle().invokeExact(p0, p1);
            }
            catch (Throwable t) {
                throw new UndeclaredThrowableException(t);
            }
        }
    }
}
