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
import java.util.function.Predicate;
import java.util.ListIterator;
import com.google.common.collect.AbstractIterator;
import java.util.Iterator;
import com.google.common.collect.Streams;
import java.util.stream.Stream;
import com.mojang.serialization.MapLike;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.TagType;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.DataResult;
import java.util.Objects;
import java.util.Optional;
import com.mojang.serialization.Codec;
import java.util.List;
import net.minecraft.nbt.Tag;
import com.mojang.serialization.DynamicOps;
import net.minecraft.nbt.NbtOps;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.MinecraftServer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;

public class TagValueInput implements ValueInput
{
    private final ProblemReporter problemReporter;
    private final ValueInputContextHelper context;
    public final CompoundTag input;
    
    private TagValueInput(final ProblemReporter problemReporter, final ValueInputContextHelper context, final CompoundTag input) {
        this.problemReporter = problemReporter;
        this.context = context;
        this.input = input;
    }
    
    public static ValueInput createGlobal(final ProblemReporter problemReporter, final CompoundTag compoundTag) {
        return create(problemReporter, MinecraftServer.getServer().registryAccess(), compoundTag);
    }
    
    public static ValueInput create(final ProblemReporter problemReporter, final HolderLookup.Provider lookup, final CompoundTag input) {
        return new TagValueInput(problemReporter, new ValueInputContextHelper(lookup, NbtOps.INSTANCE), input);
    }
    
    public static ValueInputList create(final ProblemReporter problemReporter, final HolderLookup.Provider lookup, final List<CompoundTag> input) {
        return new CompoundListWrapper(problemReporter, new ValueInputContextHelper(lookup, NbtOps.INSTANCE), input);
    }
    
    @Override
    public <T> Optional<T> read(final String key, final Codec<T> codec) {
        final Tag tag = this.input.get(key);
        if (tag == null) {
            return Optional.empty();
        }
        final DataResult<T> parse = codec.parse(this.context.ops(), tag);
        Objects.requireNonNull(parse);
        final DataResult.Error<T> error2 = (DataResult.Error<T>)parse;
        return switch (/* invokedynamic(!) */ProcyonInvokeDynamicHelper_55.invoke(error2, false)) {
            case 0 -> {
                final DataResult.Success<T> success = (DataResult.Success<T>)error2;
                yield Optional.of(success.value());
            }
            case 1 -> {
                final DataResult.Error<T> error = error2;
                this.problemReporter.report(new DecodeFromFieldFailedProblem(key, tag, error));
                yield error.partialValue();
            }
            default -> throw new MatchException(null, null);
        };
    }
    
    @Override
    public <T> Optional<T> read(final MapCodec<T> codec) {
        final DynamicOps<Tag> dynamicOps = this.context.ops();
        final DataResult<T> flatMap = dynamicOps.getMap(this.input).flatMap(mapLike -> codec.decode(dynamicOps, mapLike));
        Objects.requireNonNull(flatMap);
        final DataResult.Error<T> error2 = (DataResult.Error<T>)flatMap;
        return switch (/* invokedynamic(!) */ProcyonInvokeDynamicHelper_56.invoke(error2, false)) {
            case 0 -> {
                final DataResult.Success<T> success = (DataResult.Success<T>)error2;
                yield Optional.of(success.value());
            }
            case 1 -> {
                final DataResult.Error<T> error = error2;
                this.problemReporter.report(new DecodeFromMapFailedProblem(error));
                yield error.partialValue();
            }
            default -> throw new MatchException(null, null);
        };
    }
    
    private <T extends Tag> T getOptionalTypedTag(final String key, final TagType<T> type) {
        final Tag tag = this.input.get(key);
        if (tag == null) {
            return null;
        }
        final TagType<?> type2 = tag.getType();
        if (type2 != type) {
            this.problemReporter.report(new UnexpectedTypeProblem(key, type, type2));
            return null;
        }
        return (T)tag;
    }
    
    private NumericTag getNumericTag(final String key) {
        final Tag tag = this.input.get(key);
        if (tag == null) {
            return null;
        }
        if (tag instanceof final NumericTag numericTag) {
            return numericTag;
        }
        this.problemReporter.report(new UnexpectedNonNumberProblem(key, tag.getType()));
        return null;
    }
    
    @Override
    public Optional<ValueInput> child(final String key) {
        final CompoundTag compoundTag = this.getOptionalTypedTag(key, CompoundTag.TYPE);
        return (compoundTag != null) ? Optional.of(this.wrapChild(key, compoundTag)) : Optional.empty();
    }
    
    @Override
    public ValueInput childOrEmpty(final String key) {
        final CompoundTag compoundTag = this.getOptionalTypedTag(key, CompoundTag.TYPE);
        return (compoundTag != null) ? this.wrapChild(key, compoundTag) : this.context.empty();
    }
    
    @Override
    public Optional<ValueInputList> childrenList(final String key) {
        final ListTag listTag = this.getOptionalTypedTag(key, ListTag.TYPE);
        return (listTag != null) ? Optional.of(this.wrapList(key, this.context, listTag)) : Optional.empty();
    }
    
    @Override
    public ValueInputList childrenListOrEmpty(final String key) {
        final ListTag listTag = this.getOptionalTypedTag(key, ListTag.TYPE);
        return (listTag != null) ? this.wrapList(key, this.context, listTag) : this.context.emptyList();
    }
    
    @Override
    public <T> Optional<TypedInputList<T>> list(final String key, final Codec<T> elementCodec) {
        final ListTag listTag = this.getOptionalTypedTag(key, ListTag.TYPE);
        return (listTag != null) ? Optional.of(this.wrapTypedList(key, listTag, elementCodec)) : Optional.empty();
    }
    
    @Override
    public <T> TypedInputList<T> listOrEmpty(final String key, final Codec<T> elementCodec) {
        final ListTag listTag = this.getOptionalTypedTag(key, ListTag.TYPE);
        return (listTag != null) ? this.wrapTypedList(key, listTag, elementCodec) : this.context.emptyTypedList();
    }
    
    @Override
    public boolean getBooleanOr(final String key, final boolean defaultValue) {
        final NumericTag numericTag = this.getNumericTag(key);
        return (numericTag != null) ? (numericTag.byteValue() != 0) : defaultValue;
    }
    
    @Override
    public byte getByteOr(final String key, final byte defaultValue) {
        final NumericTag numericTag = this.getNumericTag(key);
        return (numericTag != null) ? numericTag.byteValue() : defaultValue;
    }
    
    @Override
    public int getShortOr(final String key, final short defaultValue) {
        final NumericTag numericTag = this.getNumericTag(key);
        return (numericTag != null) ? numericTag.shortValue() : defaultValue;
    }
    
    @Override
    public Optional<Integer> getInt(final String key) {
        final NumericTag numericTag = this.getNumericTag(key);
        return (numericTag != null) ? Optional.of(numericTag.intValue()) : Optional.empty();
    }
    
    @Override
    public int getIntOr(final String key, final int defaultValue) {
        final NumericTag numericTag = this.getNumericTag(key);
        return (numericTag != null) ? numericTag.intValue() : defaultValue;
    }
    
    @Override
    public long getLongOr(final String key, final long defaultValue) {
        final NumericTag numericTag = this.getNumericTag(key);
        return (numericTag != null) ? numericTag.longValue() : defaultValue;
    }
    
    @Override
    public Optional<Long> getLong(final String key) {
        final NumericTag numericTag = this.getNumericTag(key);
        return (numericTag != null) ? Optional.of(numericTag.longValue()) : Optional.empty();
    }
    
    @Override
    public float getFloatOr(final String key, final float defaultValue) {
        final NumericTag numericTag = this.getNumericTag(key);
        return (numericTag != null) ? numericTag.floatValue() : defaultValue;
    }
    
    @Override
    public double getDoubleOr(final String key, final double defaultValue) {
        final NumericTag numericTag = this.getNumericTag(key);
        return (numericTag != null) ? numericTag.doubleValue() : defaultValue;
    }
    
    @Override
    public Optional<String> getString(final String key) {
        final StringTag stringTag = this.getOptionalTypedTag(key, StringTag.TYPE);
        return (stringTag != null) ? Optional.of(stringTag.value()) : Optional.empty();
    }
    
    @Override
    public String getStringOr(final String key, final String defaultValue) {
        final StringTag stringTag = this.getOptionalTypedTag(key, StringTag.TYPE);
        return (stringTag != null) ? stringTag.value() : defaultValue;
    }
    
    @Override
    public Optional<int[]> getIntArray(final String key) {
        final IntArrayTag intArrayTag = this.getOptionalTypedTag(key, IntArrayTag.TYPE);
        return (intArrayTag != null) ? Optional.of(intArrayTag.getAsIntArray()) : Optional.empty();
    }
    
    @Override
    public HolderLookup.Provider lookup() {
        return this.context.lookup();
    }
    
    private ValueInput wrapChild(final String key, final CompoundTag tag) {
        return tag.isEmpty() ? this.context.empty() : new TagValueInput(this.problemReporter.forChild(new ProblemReporter.FieldPathElement(key)), this.context, tag);
    }
    
    static ValueInput wrapChild(final ProblemReporter problemReporter, final ValueInputContextHelper context, final CompoundTag tag) {
        return tag.isEmpty() ? context.empty() : new TagValueInput(problemReporter, context, tag);
    }
    
    private ValueInputList wrapList(final String key, final ValueInputContextHelper context, final ListTag tag) {
        return tag.isEmpty() ? context.emptyList() : new ListWrapper(this.problemReporter, key, context, tag);
    }
    
    private <T> TypedInputList<T> wrapTypedList(final String key, final ListTag tag, final Codec<T> codec) {
        return tag.isEmpty() ? this.context.emptyTypedList() : new TypedListWrapper<T>(this.problemReporter, key, this.context, codec, tag);
    }
    
    static class CompoundListWrapper implements ValueInputList
    {
        private final ProblemReporter problemReporter;
        private final ValueInputContextHelper context;
        private final List<CompoundTag> list;
        
        public CompoundListWrapper(final ProblemReporter problemReporter, final ValueInputContextHelper context, final List<CompoundTag> list) {
            this.problemReporter = problemReporter;
            this.context = context;
            this.list = list;
        }
        
        ValueInput wrapChild(final int index, final CompoundTag tag) {
            return TagValueInput.wrapChild(this.problemReporter.forChild(new ProblemReporter.IndexedPathElement(index)), this.context, tag);
        }
        
        @Override
        public boolean isEmpty() {
            return this.list.isEmpty();
        }
        
        @Override
        public Stream<ValueInput> stream() {
            return Streams.mapWithIndex((Stream)this.list.stream(), (compoundTag, l) -> this.wrapChild((int)l, compoundTag));
        }
        
        @Override
        public Iterator<ValueInput> iterator() {
            final ListIterator<CompoundTag> listIterator = this.list.listIterator();
            return new AbstractIterator<ValueInput>() {
                @Override
                protected ValueInput computeNext() {
                    if (listIterator.hasNext()) {
                        final int i = listIterator.nextIndex();
                        final CompoundTag compoundTag = listIterator.next();
                        return CompoundListWrapper.this.wrapChild(i, compoundTag);
                    }
                    return this.endOfData();
                }
            };
        }
    }
    
    record DecodeFromFieldFailedProblem(String name, Tag tag, DataResult.Error<?> error) implements ProblemReporter.Problem {
        @Override
        public String description() {
            return "Failed to decode value '" + String.valueOf(this.tag) + "' from field '" + this.name + "': " + this.error.message();
        }
    }
    
    record DecodeFromListFailedProblem(String name, int index, Tag tag, DataResult.Error<?> error) implements ProblemReporter.Problem {
        @Override
        public String description() {
            return "Failed to decode value '" + String.valueOf(this.tag) + "' from field '" + this.name + "' at index " + this.index + "': " + this.error.message();
        }
    }
    
    record DecodeFromMapFailedProblem(DataResult.Error<?> error) implements ProblemReporter.Problem {
        @Override
        public String description() {
            return "Failed to decode from map: " + this.error.message();
        }
    }
    
    static class ListWrapper implements ValueInputList
    {
        private final ProblemReporter problemReporter;
        private final String name;
        final ValueInputContextHelper context;
        private final ListTag list;
        
        ListWrapper(final ProblemReporter problemReporter, final String name, final ValueInputContextHelper context, final ListTag list) {
            this.problemReporter = problemReporter;
            this.name = name;
            this.context = context;
            this.list = list;
        }
        
        @Override
        public boolean isEmpty() {
            return this.list.isEmpty();
        }
        
        ProblemReporter reporterForChild(final int index) {
            return this.problemReporter.forChild(new ProblemReporter.IndexedFieldPathElement(this.name, index));
        }
        
        void reportIndexUnwrapProblem(final int index, final Tag tag) {
            this.problemReporter.report(new UnexpectedListElementTypeProblem(this.name, index, CompoundTag.TYPE, tag.getType()));
        }
        
        @Override
        public Stream<ValueInput> stream() {
            return Streams.mapWithIndex((Stream)this.list.stream(), (tag, l) -> {
                if (tag instanceof final CompoundTag compoundTag) {
                    return TagValueInput.wrapChild(this.reporterForChild((int)l), this.context, compoundTag);
                }
                this.reportIndexUnwrapProblem((int)l, tag);
                return null;
            }).filter(Objects::nonNull);
        }
        
        @Override
        public Iterator<ValueInput> iterator() {
            final Iterator<Tag> iterator = this.list.iterator();
            return new AbstractIterator<ValueInput>() {
                private int index;
                
                @Override
                protected ValueInput computeNext() {
                    while (iterator.hasNext()) {
                        final Tag tag = iterator.next();
                        final int i = this.index++;
                        if (tag instanceof final CompoundTag compoundTag) {
                            return TagValueInput.wrapChild(ListWrapper.this.reporterForChild(i), ListWrapper.this.context, compoundTag);
                        }
                        ListWrapper.this.reportIndexUnwrapProblem(i, tag);
                    }
                    return this.endOfData();
                }
            };
        }
    }
    
    static class TypedListWrapper<T> implements TypedInputList<T>
    {
        private final ProblemReporter problemReporter;
        private final String name;
        final ValueInputContextHelper context;
        final Codec<T> codec;
        private final ListTag list;
        
        TypedListWrapper(final ProblemReporter problemReporter, final String name, final ValueInputContextHelper context, final Codec<T> codec, final ListTag list) {
            this.problemReporter = problemReporter;
            this.name = name;
            this.context = context;
            this.codec = codec;
            this.list = list;
        }
        
        @Override
        public boolean isEmpty() {
            return this.list.isEmpty();
        }
        
        void reportIndexUnwrapProblem(final int index, final Tag tag, final DataResult.Error<?> error) {
            this.problemReporter.report(new DecodeFromListFailedProblem(this.name, index, tag, error));
        }
        
        @Override
        public Stream<T> stream() {
            return Streams.mapWithIndex((Stream)this.list.stream(), (tag, l) -> {
                final DataResult<Object> parse = this.codec.parse(this.context.ops(), tag);
                Objects.requireNonNull(parse);
                final DataResult selector0$temp = parse;
                final int index$1 = 0;
                return switch (/* invokedynamic(!) */ProcyonInvokeDynamicHelper_57.invoke(selector0$temp, index$1)) {
                    case 0 -> {
                        final DataResult.Success<T> success = (DataResult.Success<T>)selector0$temp;
                        yield success.value();
                    }
                    case 1 -> {
                        final DataResult.Error<T> error = (DataResult.Error<T>)selector0$temp;
                        this.reportIndexUnwrapProblem((int)l, tag, error);
                        yield error.partialValue().orElse(null);
                    }
                    default -> throw new MatchException(null, null);
                };
            }).filter(Objects::nonNull);
        }
        
        @Override
        public Iterator<T> iterator() {
            final ListIterator<Tag> listIterator = this.list.listIterator();
            return new AbstractIterator<T>() {
                @Override
                protected T computeNext() {
                    while (listIterator.hasNext()) {
                        final int i = listIterator.nextIndex();
                        final Tag tag = listIterator.next();
                        final DataResult<T> parse = TypedListWrapper.this.codec.parse(TypedListWrapper.this.context.ops(), tag);
                        Objects.requireNonNull(parse);
                        final DataResult.Error<T> error2 = (DataResult.Error<T>)parse;
                        switch (/* invokedynamic(!) */ProcyonInvokeDynamicHelper_58.invoke(error2, false)) {
                            case 0: {
                                final DataResult.Success<T> success = (DataResult.Success<T>)error2;
                                return success.value();
                            }
                            case 1: {
                                final DataResult.Error<T> error = error2;
                                TypedListWrapper.this.reportIndexUnwrapProblem(i, tag, error);
                                if (!error.partialValue().isPresent()) {
                                    continue;
                                }
                                return error.partialValue().get();
                            }
                            default: {
                                throw new MatchException(null, null);
                            }
                        }
                    }
                    return this.endOfData();
                }
            };
        }
        
        // This helper class was generated by Procyon to approximate the behavior of an
        // 'invokedynamic' instruction that it doesn't know how to interpret.
        private static final class ProcyonInvokeDynamicHelper_57
        {
            private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
            private static MethodHandle handle;
            private static volatile int fence;
            
            private static MethodHandle handle() {
                final MethodHandle handle = ProcyonInvokeDynamicHelper_57.handle;
                if (handle != null)
                    return handle;
                return ProcyonInvokeDynamicHelper_57.ensureHandle();
            }
            
            private static MethodHandle ensureHandle() {
                ProcyonInvokeDynamicHelper_57.fence = 0;
                MethodHandle handle = ProcyonInvokeDynamicHelper_57.handle;
                if (handle == null) {
                    MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_57.LOOKUP;
                    try {
                        handle = ((CallSite)SwitchBootstraps.typeSwitch(lookup, "typeSwitch", MethodType.methodType(int.class, Object.class, int.class), DataResult.Success.class, DataResult.Error.class)).dynamicInvoker();
                    }
                    catch (Throwable t) {
                        throw new UndeclaredThrowableException(t);
                    }
                    ProcyonInvokeDynamicHelper_57.fence = 1;
                    ProcyonInvokeDynamicHelper_57.handle = handle;
                    ProcyonInvokeDynamicHelper_57.fence = 0;
                }
                return handle;
            }
            
            private static int invoke(Object p0, int p1) {
                try {
                    return ProcyonInvokeDynamicHelper_57.handle().invokeExact(p0, p1);
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
            }
        }
        
        // This helper class was generated by Procyon to approximate the behavior of an
        // 'invokedynamic' instruction that it doesn't know how to interpret.
        private static final class ProcyonInvokeDynamicHelper_58
        {
            private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
            private static MethodHandle handle;
            private static volatile int fence;
            
            private static MethodHandle handle() {
                final MethodHandle handle = ProcyonInvokeDynamicHelper_58.handle;
                if (handle != null)
                    return handle;
                return ProcyonInvokeDynamicHelper_58.ensureHandle();
            }
            
            private static MethodHandle ensureHandle() {
                ProcyonInvokeDynamicHelper_58.fence = 0;
                MethodHandle handle = ProcyonInvokeDynamicHelper_58.handle;
                if (handle == null) {
                    MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_58.LOOKUP;
                    try {
                        handle = ((CallSite)SwitchBootstraps.typeSwitch(lookup, "typeSwitch", MethodType.methodType(int.class, Object.class, int.class), DataResult.Success.class, DataResult.Error.class)).dynamicInvoker();
                    }
                    catch (Throwable t) {
                        throw new UndeclaredThrowableException(t);
                    }
                    ProcyonInvokeDynamicHelper_58.fence = 1;
                    ProcyonInvokeDynamicHelper_58.handle = handle;
                    ProcyonInvokeDynamicHelper_58.fence = 0;
                }
                return handle;
            }
            
            private static int invoke(Object p0, int p1) {
                try {
                    return ProcyonInvokeDynamicHelper_58.handle().invokeExact(p0, p1);
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
            }
        }
        
        // This helper class was generated by Procyon to approximate the behavior of an
        // 'invokedynamic' instruction that it doesn't know how to interpret.
        private static final class ProcyonInvokeDynamicHelper_59
        {
            private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
            private static MethodHandle handle;
            private static volatile int fence;
            
            private static MethodHandle handle() {
                final MethodHandle handle = ProcyonInvokeDynamicHelper_59.handle;
                if (handle != null)
                    return handle;
                return ProcyonInvokeDynamicHelper_59.ensureHandle();
            }
            
            private static MethodHandle ensureHandle() {
                ProcyonInvokeDynamicHelper_59.fence = 0;
                MethodHandle handle = ProcyonInvokeDynamicHelper_59.handle;
                if (handle == null) {
                    MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_59.LOOKUP;
                    try {
                        handle = ((CallSite)SwitchBootstraps.typeSwitch(lookup, "typeSwitch", MethodType.methodType(int.class, Object.class, int.class), DataResult.Success.class, DataResult.Error.class)).dynamicInvoker();
                    }
                    catch (Throwable t) {
                        throw new UndeclaredThrowableException(t);
                    }
                    ProcyonInvokeDynamicHelper_59.fence = 1;
                    ProcyonInvokeDynamicHelper_59.handle = handle;
                    ProcyonInvokeDynamicHelper_59.fence = 0;
                }
                return handle;
            }
            
            private static int invoke(Object p0, int p1) {
                try {
                    return ProcyonInvokeDynamicHelper_59.handle().invokeExact(p0, p1);
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
            }
        }
    }
    
    record UnexpectedListElementTypeProblem(String name, int index, TagType<?> expected, TagType<?> actual) implements ProblemReporter.Problem {
        @Override
        public String description() {
            return "Expected list '" + this.name + "' to contain at index " + this.index + " value of type " + this.expected.getName() + ", but got " + this.actual.getName();
        }
    }
    
    record UnexpectedNonNumberProblem(String name, TagType<?> actual) implements ProblemReporter.Problem {
        @Override
        public String description() {
            return "Expected field '" + this.name + "' to contain number, but got " + this.actual.getName();
        }
    }
    
    record UnexpectedTypeProblem(String name, TagType<?> expected, TagType<?> actual) implements ProblemReporter.Problem {
        @Override
        public String description() {
            return "Expected field '" + this.name + "' to contain value of type " + this.expected.getName() + ", but got " + this.actual.getName();
        }
    }
    
    // This helper class was generated by Procyon to approximate the behavior of an
    // 'invokedynamic' instruction that it doesn't know how to interpret.
    private static final class ProcyonInvokeDynamicHelper_55
    {
        private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
        private static MethodHandle handle;
        private static volatile int fence;
        
        private static MethodHandle handle() {
            final MethodHandle handle = ProcyonInvokeDynamicHelper_55.handle;
            if (handle != null)
                return handle;
            return ProcyonInvokeDynamicHelper_55.ensureHandle();
        }
        
        private static MethodHandle ensureHandle() {
            ProcyonInvokeDynamicHelper_55.fence = 0;
            MethodHandle handle = ProcyonInvokeDynamicHelper_55.handle;
            if (handle == null) {
                MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_55.LOOKUP;
                try {
                    handle = ((CallSite)SwitchBootstraps.typeSwitch(lookup, "typeSwitch", MethodType.methodType(int.class, Object.class, int.class), DataResult.Success.class, DataResult.Error.class)).dynamicInvoker();
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
                ProcyonInvokeDynamicHelper_55.fence = 1;
                ProcyonInvokeDynamicHelper_55.handle = handle;
                ProcyonInvokeDynamicHelper_55.fence = 0;
            }
            return handle;
        }
        
        private static int invoke(Object p0, int p1) {
            try {
                return ProcyonInvokeDynamicHelper_55.handle().invokeExact(p0, p1);
            }
            catch (Throwable t) {
                throw new UndeclaredThrowableException(t);
            }
        }
    }
    
    // This helper class was generated by Procyon to approximate the behavior of an
    // 'invokedynamic' instruction that it doesn't know how to interpret.
    private static final class ProcyonInvokeDynamicHelper_56
    {
        private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
        private static MethodHandle handle;
        private static volatile int fence;
        
        private static MethodHandle handle() {
            final MethodHandle handle = ProcyonInvokeDynamicHelper_56.handle;
            if (handle != null)
                return handle;
            return ProcyonInvokeDynamicHelper_56.ensureHandle();
        }
        
        private static MethodHandle ensureHandle() {
            ProcyonInvokeDynamicHelper_56.fence = 0;
            MethodHandle handle = ProcyonInvokeDynamicHelper_56.handle;
            if (handle == null) {
                MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_56.LOOKUP;
                try {
                    handle = ((CallSite)SwitchBootstraps.typeSwitch(lookup, "typeSwitch", MethodType.methodType(int.class, Object.class, int.class), DataResult.Success.class, DataResult.Error.class)).dynamicInvoker();
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
                ProcyonInvokeDynamicHelper_56.fence = 1;
                ProcyonInvokeDynamicHelper_56.handle = handle;
                ProcyonInvokeDynamicHelper_56.fence = 0;
            }
            return handle;
        }
        
        private static int invoke(Object p0, int p1) {
            try {
                return ProcyonInvokeDynamicHelper_56.handle().invokeExact(p0, p1);
            }
            catch (Throwable t) {
                throw new UndeclaredThrowableException(t);
            }
        }
    }
}
