/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage;

import com.google.common.collect.AbstractIterator;
import com.google.common.collect.Streams;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import java.lang.runtime.SwitchBootstraps;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueInputContextHelper;
import org.jspecify.annotations.Nullable;

public class TagValueInput
implements ValueInput {
    private final ProblemReporter problemReporter;
    private final ValueInputContextHelper context;
    public final CompoundTag input;
    private static transient /* synthetic */ String DEvxNTATPZ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private TagValueInput(ProblemReporter problemReporter, ValueInputContextHelper context, CompoundTag input) {
        this.problemReporter = problemReporter;
        this.context = context;
        this.input = input;
    }

    public static ValueInput createGlobal(ProblemReporter problemReporter, CompoundTag compoundTag) {
        return TagValueInput.create(problemReporter, (HolderLookup.Provider)MinecraftServer.getServer().registryAccess(), compoundTag);
    }

    public static ValueInput create(ProblemReporter problemReporter, HolderLookup.Provider lookup, CompoundTag input) {
        return new TagValueInput(problemReporter, new ValueInputContextHelper(lookup, NbtOps.INSTANCE), input);
    }

    public static ValueInput.ValueInputList create(ProblemReporter problemReporter, HolderLookup.Provider lookup, List<CompoundTag> input) {
        return new CompoundListWrapper(problemReporter, new ValueInputContextHelper(lookup, NbtOps.INSTANCE), input);
    }

    @Override
    public <T> Optional<T> read(String key, Codec<T> codec) {
        Tag tag = this.input.get(key);
        if (tag == null) {
            return Optional.empty();
        }
        DataResult dataResult = codec.parse(this.context.ops(), tag);
        Objects.requireNonNull(dataResult);
        DataResult dataResult2 = dataResult;
        int n = 0;
        return switch (SwitchBootstraps.typeSwitch("typeSwitch", new Object[]{DataResult.Success.class, DataResult.Error.class}, dataResult2, n)) {
            case 0 -> {
                DataResult.Success success = (DataResult.Success)dataResult2;
                yield Optional.of(success.value());
            }
            case 1 -> {
                DataResult.Error error = (DataResult.Error)dataResult2;
                this.problemReporter.report(new DecodeFromFieldFailedProblem(key, tag, error));
                yield error.partialValue();
            }
            default -> throw new MatchException(null, null);
        };
    }

    @Override
    public <T> Optional<T> read(MapCodec<T> codec) {
        DynamicOps<Tag> dynamicOps = this.context.ops();
        DataResult dataResult = dynamicOps.getMap(this.input).flatMap(mapLike -> codec.decode(dynamicOps, mapLike));
        Objects.requireNonNull(dataResult);
        DataResult dataResult2 = dataResult;
        int n = 0;
        return switch (SwitchBootstraps.typeSwitch("typeSwitch", new Object[]{DataResult.Success.class, DataResult.Error.class}, dataResult2, n)) {
            case 0 -> {
                DataResult.Success success = (DataResult.Success)dataResult2;
                yield Optional.of(success.value());
            }
            case 1 -> {
                DataResult.Error error = (DataResult.Error)dataResult2;
                this.problemReporter.report(new DecodeFromMapFailedProblem(error));
                yield error.partialValue();
            }
            default -> throw new MatchException(null, null);
        };
    }

    private <T extends Tag> @Nullable T getOptionalTypedTag(String key, TagType<T> type) {
        Tag tag = this.input.get(key);
        if (tag == null) {
            return null;
        }
        TagType<?> type1 = tag.getType();
        if (type1 != type) {
            this.problemReporter.report(new UnexpectedTypeProblem(key, type, type1));
            return null;
        }
        return (T)tag;
    }

    private @Nullable NumericTag getNumericTag(String key) {
        Tag tag = this.input.get(key);
        if (tag == null) {
            return null;
        }
        if (tag instanceof NumericTag) {
            NumericTag numericTag = (NumericTag)tag;
            return numericTag;
        }
        this.problemReporter.report(new UnexpectedNonNumberProblem(key, tag.getType()));
        return null;
    }

    @Override
    public Optional<ValueInput> child(String key) {
        CompoundTag compoundTag = this.getOptionalTypedTag(key, CompoundTag.TYPE);
        return compoundTag != null ? Optional.of(this.wrapChild(key, compoundTag)) : Optional.empty();
    }

    @Override
    public ValueInput childOrEmpty(String key) {
        CompoundTag compoundTag = this.getOptionalTypedTag(key, CompoundTag.TYPE);
        return compoundTag != null ? this.wrapChild(key, compoundTag) : this.context.empty();
    }

    @Override
    public Optional<ValueInput.ValueInputList> childrenList(String key) {
        ListTag listTag = this.getOptionalTypedTag(key, ListTag.TYPE);
        return listTag != null ? Optional.of(this.wrapList(key, this.context, listTag)) : Optional.empty();
    }

    @Override
    public ValueInput.ValueInputList childrenListOrEmpty(String key) {
        ListTag listTag = this.getOptionalTypedTag(key, ListTag.TYPE);
        return listTag != null ? this.wrapList(key, this.context, listTag) : this.context.emptyList();
    }

    @Override
    public <T> Optional<ValueInput.TypedInputList<T>> list(String key, Codec<T> elementCodec) {
        ListTag listTag = this.getOptionalTypedTag(key, ListTag.TYPE);
        return listTag != null ? Optional.of(this.wrapTypedList(key, listTag, elementCodec)) : Optional.empty();
    }

    @Override
    public <T> ValueInput.TypedInputList<T> listOrEmpty(String key, Codec<T> elementCodec) {
        ListTag listTag = this.getOptionalTypedTag(key, ListTag.TYPE);
        return listTag != null ? this.wrapTypedList(key, listTag, elementCodec) : this.context.emptyTypedList();
    }

    @Override
    public boolean getBooleanOr(String key, boolean defaultValue) {
        NumericTag numericTag = this.getNumericTag(key);
        return numericTag != null ? numericTag.byteValue() != 0 : defaultValue;
    }

    @Override
    public byte getByteOr(String key, byte defaultValue) {
        NumericTag numericTag = this.getNumericTag(key);
        return numericTag != null ? numericTag.byteValue() : defaultValue;
    }

    @Override
    public int getShortOr(String key, short defaultValue) {
        NumericTag numericTag = this.getNumericTag(key);
        return numericTag != null ? numericTag.shortValue() : defaultValue;
    }

    @Override
    public Optional<Integer> getInt(String key) {
        NumericTag numericTag = this.getNumericTag(key);
        return numericTag != null ? Optional.of(numericTag.intValue()) : Optional.empty();
    }

    @Override
    public int getIntOr(String key, int defaultValue) {
        NumericTag numericTag = this.getNumericTag(key);
        return numericTag != null ? numericTag.intValue() : defaultValue;
    }

    @Override
    public long getLongOr(String key, long defaultValue) {
        NumericTag numericTag = this.getNumericTag(key);
        return numericTag != null ? numericTag.longValue() : defaultValue;
    }

    @Override
    public Optional<Long> getLong(String key) {
        NumericTag numericTag = this.getNumericTag(key);
        return numericTag != null ? Optional.of(numericTag.longValue()) : Optional.empty();
    }

    @Override
    public float getFloatOr(String key, float defaultValue) {
        NumericTag numericTag = this.getNumericTag(key);
        return numericTag != null ? numericTag.floatValue() : defaultValue;
    }

    @Override
    public double getDoubleOr(String key, double defaultValue) {
        NumericTag numericTag = this.getNumericTag(key);
        return numericTag != null ? numericTag.doubleValue() : defaultValue;
    }

    @Override
    public Optional<String> getString(String key) {
        StringTag stringTag = this.getOptionalTypedTag(key, StringTag.TYPE);
        return stringTag != null ? Optional.of(stringTag.value()) : Optional.empty();
    }

    @Override
    public String getStringOr(String key, String defaultValue) {
        StringTag stringTag = this.getOptionalTypedTag(key, StringTag.TYPE);
        return stringTag != null ? stringTag.value() : defaultValue;
    }

    @Override
    public Optional<int[]> getIntArray(String key) {
        IntArrayTag intArrayTag = this.getOptionalTypedTag(key, IntArrayTag.TYPE);
        return intArrayTag != null ? Optional.of(intArrayTag.getAsIntArray()) : Optional.empty();
    }

    @Override
    public HolderLookup.Provider lookup() {
        return this.context.lookup();
    }

    private ValueInput wrapChild(String key, CompoundTag tag) {
        return tag.isEmpty() ? this.context.empty() : new TagValueInput(this.problemReporter.forChild(new ProblemReporter.FieldPathElement(key)), this.context, tag);
    }

    static ValueInput wrapChild(ProblemReporter problemReporter, ValueInputContextHelper context, CompoundTag tag) {
        return tag.isEmpty() ? context.empty() : new TagValueInput(problemReporter, context, tag);
    }

    private ValueInput.ValueInputList wrapList(String key, ValueInputContextHelper context, ListTag tag) {
        return tag.isEmpty() ? context.emptyList() : new ListWrapper(this.problemReporter, key, context, tag);
    }

    private <T> ValueInput.TypedInputList<T> wrapTypedList(String key, ListTag tag, Codec<T> codec) {
        return tag.isEmpty() ? this.context.emptyTypedList() : new TypedListWrapper<T>(this.problemReporter, key, this.context, codec, tag);
    }

    static class CompoundListWrapper
    implements ValueInput.ValueInputList {
        private final ProblemReporter problemReporter;
        private final ValueInputContextHelper context;
        private final List<CompoundTag> list;
        private static transient /* synthetic */ String azaMqTNHdz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public CompoundListWrapper(ProblemReporter problemReporter, ValueInputContextHelper context, List<CompoundTag> list) {
            this.problemReporter = problemReporter;
            this.context = context;
            this.list = list;
        }

        ValueInput wrapChild(int index, CompoundTag tag) {
            return TagValueInput.wrapChild(this.problemReporter.forChild(new ProblemReporter.IndexedPathElement(index)), this.context, tag);
        }

        @Override
        public boolean isEmpty() {
            return this.list.isEmpty();
        }

        @Override
        public Stream<ValueInput> stream() {
            return Streams.mapWithIndex(this.list.stream(), (compoundTag, l) -> this.wrapChild((int)l, (CompoundTag)compoundTag));
        }

        @Override
        public Iterator<ValueInput> iterator() {
            final ListIterator<CompoundTag> listIterator = this.list.listIterator();
            return new AbstractIterator<ValueInput>(){
                private static transient /* synthetic */ String KodeFbUUxW = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

                @Override
                protected @Nullable ValueInput computeNext() {
                    if (listIterator.hasNext()) {
                        int i = listIterator.nextIndex();
                        CompoundTag compoundTag = (CompoundTag)listIterator.next();
                        return this.wrapChild(i, compoundTag);
                    }
                    return (ValueInput)this.endOfData();
                }
            };
        }
    }

    public record DecodeFromFieldFailedProblem(String name, Tag tag, DataResult.Error<?> error) implements ProblemReporter.Problem
    {
        private static transient /* synthetic */ String uJxznDQevd = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public String description() {
            return "Failed to decode value '" + String.valueOf(this.tag) + "' from field '" + this.name + "': " + this.error.message();
        }
    }

    public record DecodeFromMapFailedProblem(DataResult.Error<?> error) implements ProblemReporter.Problem
    {
        private static transient /* synthetic */ String cfGOUFCkwM = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public String description() {
            return "Failed to decode from map: " + this.error.message();
        }
    }

    public record UnexpectedTypeProblem(String name, TagType<?> expected, TagType<?> actual) implements ProblemReporter.Problem
    {
        private static transient /* synthetic */ String pDyuPHIZkl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public String description() {
            return "Expected field '" + this.name + "' to contain value of type " + this.expected.getName() + ", but got " + this.actual.getName();
        }
    }

    public record UnexpectedNonNumberProblem(String name, TagType<?> actual) implements ProblemReporter.Problem
    {
        private static transient /* synthetic */ String npJnTnbxQt = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public String description() {
            return "Expected field '" + this.name + "' to contain number, but got " + this.actual.getName();
        }
    }

    static class ListWrapper
    implements ValueInput.ValueInputList {
        private final ProblemReporter problemReporter;
        private final String name;
        final ValueInputContextHelper context;
        private final ListTag list;
        private static transient /* synthetic */ String SIQfhFYLUu = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        ListWrapper(ProblemReporter problemReporter, String name, ValueInputContextHelper context, ListTag list) {
            this.problemReporter = problemReporter;
            this.name = name;
            this.context = context;
            this.list = list;
        }

        @Override
        public boolean isEmpty() {
            return this.list.isEmpty();
        }

        ProblemReporter reporterForChild(int index) {
            return this.problemReporter.forChild(new ProblemReporter.IndexedFieldPathElement(this.name, index));
        }

        void reportIndexUnwrapProblem(int index, Tag tag) {
            this.problemReporter.report(new UnexpectedListElementTypeProblem(this.name, index, CompoundTag.TYPE, tag.getType()));
        }

        @Override
        public Stream<ValueInput> stream() {
            return Streams.mapWithIndex(this.list.stream(), (tag, l) -> {
                if (tag instanceof CompoundTag) {
                    CompoundTag compoundTag = (CompoundTag)tag;
                    return TagValueInput.wrapChild(this.reporterForChild((int)l), this.context, compoundTag);
                }
                this.reportIndexUnwrapProblem((int)l, (Tag)tag);
                return null;
            }).filter(Objects::nonNull);
        }

        @Override
        public Iterator<ValueInput> iterator() {
            final Iterator iterator = this.list.iterator();
            return new AbstractIterator<ValueInput>(){
                private int index;
                private static transient /* synthetic */ String MNXJyVNBcn = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

                @Override
                protected @Nullable ValueInput computeNext() {
                    while (iterator.hasNext()) {
                        int i;
                        Tag tag = (Tag)iterator.next();
                        ++this.index;
                        if (tag instanceof CompoundTag) {
                            CompoundTag compoundTag = (CompoundTag)tag;
                            return TagValueInput.wrapChild(this.reporterForChild(i), context, compoundTag);
                        }
                        this.reportIndexUnwrapProblem(i, tag);
                    }
                    return (ValueInput)this.endOfData();
                }
            };
        }
    }

    static class TypedListWrapper<T>
    implements ValueInput.TypedInputList<T> {
        private final ProblemReporter problemReporter;
        private final String name;
        final ValueInputContextHelper context;
        final Codec<T> codec;
        private final ListTag list;
        private static transient /* synthetic */ String TWGhwkxOaA = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        TypedListWrapper(ProblemReporter problemReporter, String name, ValueInputContextHelper context, Codec<T> codec, ListTag list) {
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

        void reportIndexUnwrapProblem(int index, Tag tag, DataResult.Error<?> error) {
            this.problemReporter.report(new DecodeFromListFailedProblem(this.name, index, tag, error));
        }

        @Override
        public Stream<T> stream() {
            return Streams.mapWithIndex(this.list.stream(), (tag, l) -> {
                DataResult dataResult = this.codec.parse(this.context.ops(), tag);
                Objects.requireNonNull(dataResult);
                DataResult selector0$temp = dataResult;
                int index$1 = 0;
                return switch (SwitchBootstraps.typeSwitch("typeSwitch", new Object[]{DataResult.Success.class, DataResult.Error.class}, selector0$temp, index$1)) {
                    case 0 -> {
                        DataResult.Success success = (DataResult.Success)selector0$temp;
                        yield success.value();
                    }
                    case 1 -> {
                        DataResult.Error error = (DataResult.Error)selector0$temp;
                        this.reportIndexUnwrapProblem((int)l, (Tag)tag, error);
                        yield error.partialValue().orElse(null);
                    }
                    default -> throw new MatchException(null, null);
                };
            }).filter(Objects::nonNull);
        }

        @Override
        public Iterator<T> iterator() {
            final ListIterator listIterator = this.list.listIterator();
            return new AbstractIterator<T>(){
                private static transient /* synthetic */ String thAPIllKCP = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

                @Override
                protected @Nullable T computeNext() {
                    while (listIterator.hasNext()) {
                        DataResult dataResult;
                        int i = listIterator.nextIndex();
                        Tag tag = (Tag)listIterator.next();
                        Objects.requireNonNull(codec.parse(context.ops(), tag));
                        int n = 0;
                        switch (SwitchBootstraps.typeSwitch("typeSwitch", new Object[]{DataResult.Success.class, DataResult.Error.class}, dataResult, n)) {
                            case 0: {
                                DataResult.Success success = (DataResult.Success)dataResult;
                                return success.value();
                            }
                            case 1: {
                                DataResult.Error error = (DataResult.Error)dataResult;
                                this.reportIndexUnwrapProblem(i, tag, error);
                                if (!error.partialValue().isPresent()) break;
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
    }

    public record UnexpectedListElementTypeProblem(String name, int index, TagType<?> expected, TagType<?> actual) implements ProblemReporter.Problem
    {
        private static transient /* synthetic */ String tAloLZuCEo = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public String description() {
            return "Expected list '" + this.name + "' to contain at index " + this.index + " value of type " + this.expected.getName() + ", but got " + this.actual.getName();
        }
    }

    public record DecodeFromListFailedProblem(String name, int index, Tag tag, DataResult.Error<?> error) implements ProblemReporter.Problem
    {
        private static transient /* synthetic */ String KrOadvYAgD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public String description() {
            return "Failed to decode value '" + String.valueOf(this.tag) + "' from field '" + this.name + "' at index " + this.index + "': " + this.error.message();
        }
    }
}

