/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import java.lang.runtime.SwitchBootstraps;
import java.util.Objects;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

public class TagValueOutput
implements ValueOutput {
    private final ProblemReporter problemReporter;
    private final DynamicOps<Tag> ops;
    public final CompoundTag output;
    private static transient /* synthetic */ String YNaJdyaKWV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    TagValueOutput(ProblemReporter problemReporter, DynamicOps<Tag> ops, CompoundTag output) {
        this.problemReporter = problemReporter;
        this.ops = ops;
        this.output = output;
    }

    public static TagValueOutput createWrappingGlobal(ProblemReporter problemReporter, CompoundTag output) {
        return new TagValueOutput(problemReporter, NbtOps.INSTANCE, output);
    }

    public static TagValueOutput createWrappingWithContext(ProblemReporter problemReporter, HolderLookup.Provider lookup, CompoundTag output) {
        return new TagValueOutput(problemReporter, lookup.createSerializationContext(NbtOps.INSTANCE), output);
    }

    public static TagValueOutput createWithContext(ProblemReporter problemReporter, HolderLookup.Provider lookup) {
        return new TagValueOutput(problemReporter, lookup.createSerializationContext(NbtOps.INSTANCE), new CompoundTag());
    }

    public static TagValueOutput createWithoutContext(ProblemReporter problemReporter) {
        return new TagValueOutput(problemReporter, NbtOps.INSTANCE, new CompoundTag());
    }

    @Override
    public <T> void store(String key, Codec<T> codec, T value) {
        DataResult<Tag> dataResult = codec.encodeStart(this.ops, (Tag)value);
        Objects.requireNonNull(dataResult);
        DataResult<Tag> dataResult2 = dataResult;
        int n = 0;
        switch (SwitchBootstraps.typeSwitch("typeSwitch", new Object[]{DataResult.Success.class, DataResult.Error.class}, dataResult2, n)) {
            case 0: {
                DataResult.Success success = (DataResult.Success)dataResult2;
                this.output.put(key, (Tag)success.value());
                break;
            }
            case 1: {
                DataResult.Error error = (DataResult.Error)dataResult2;
                this.problemReporter.report(new EncodeToFieldFailedProblem(key, value, error));
                error.partialValue().ifPresent(tag -> this.output.put(key, (Tag)tag));
                break;
            }
            default: {
                throw new MatchException(null, null);
            }
        }
    }

    @Override
    public <T> void storeNullable(String key, Codec<T> codec, @Nullable T value) {
        if (value != null) {
            this.store(key, codec, value);
        }
    }

    @Override
    public <T> void store(MapCodec<T> codec, T value) {
        DataResult<Tag> dataResult = codec.encoder().encodeStart(this.ops, value);
        Objects.requireNonNull(dataResult);
        DataResult<Tag> dataResult2 = dataResult;
        int n = 0;
        switch (SwitchBootstraps.typeSwitch("typeSwitch", new Object[]{DataResult.Success.class, DataResult.Error.class}, dataResult2, n)) {
            case 0: {
                DataResult.Success success = (DataResult.Success)dataResult2;
                this.output.merge((CompoundTag)success.value());
                break;
            }
            case 1: {
                DataResult.Error error = (DataResult.Error)dataResult2;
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
    public void putBoolean(String key, boolean value) {
        this.output.putBoolean(key, value);
    }

    @Override
    public void putByte(String key, byte value) {
        this.output.putByte(key, value);
    }

    @Override
    public void putShort(String key, short value) {
        this.output.putShort(key, value);
    }

    @Override
    public void putInt(String key, int value) {
        this.output.putInt(key, value);
    }

    @Override
    public void putLong(String key, long value) {
        this.output.putLong(key, value);
    }

    @Override
    public void putFloat(String key, float value) {
        this.output.putFloat(key, value);
    }

    @Override
    public void putDouble(String key, double value) {
        this.output.putDouble(key, value);
    }

    @Override
    public void putString(String key, String value) {
        this.output.putString(key, value);
    }

    @Override
    public void putIntArray(String key, int[] value) {
        this.output.putIntArray(key, value);
    }

    private ProblemReporter reporterForChild(String name) {
        return this.problemReporter.forChild(new ProblemReporter.FieldPathElement(name));
    }

    @Override
    public ValueOutput child(String key) {
        CompoundTag compoundTag = new CompoundTag();
        this.output.put(key, compoundTag);
        return new TagValueOutput(this.reporterForChild(key), this.ops, compoundTag);
    }

    @Override
    public ValueOutput.ValueOutputList childrenList(String key) {
        ListTag listTag = new ListTag();
        this.output.put(key, listTag);
        return new ListWrapper(key, this.problemReporter, this.ops, listTag);
    }

    @Override
    public <T> ValueOutput.TypedOutputList<T> list(String key, Codec<T> elementCodec) {
        ListTag listTag = new ListTag();
        this.output.put(key, listTag);
        return new TypedListWrapper<T>(this.problemReporter, key, this.ops, elementCodec, listTag);
    }

    @Override
    public void discard(String key) {
        this.output.remove(key);
    }

    @Override
    public boolean isEmpty() {
        return this.output.isEmpty();
    }

    public CompoundTag buildResult() {
        return this.output;
    }

    public record EncodeToFieldFailedProblem(String name, Object value, DataResult.Error<?> error) implements ProblemReporter.Problem
    {
        private static transient /* synthetic */ String YDPpSbJMzE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public String description() {
            return "Failed to encode value '" + String.valueOf(this.value) + "' to field '" + this.name + "': " + this.error.message();
        }
    }

    public record EncodeToMapFailedProblem(Object value, DataResult.Error<?> error) implements ProblemReporter.Problem
    {
        private static transient /* synthetic */ String jinnuNnDfm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public String description() {
            return "Failed to merge value '" + String.valueOf(this.value) + "' to an object: " + this.error.message();
        }
    }

    static class ListWrapper
    implements ValueOutput.ValueOutputList {
        private final String fieldName;
        private final ProblemReporter problemReporter;
        private final DynamicOps<Tag> ops;
        private final ListTag output;
        private static transient /* synthetic */ String ReJWfshorE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        ListWrapper(String fieldName, ProblemReporter problemReporter, DynamicOps<Tag> ops, ListTag output) {
            this.fieldName = fieldName;
            this.problemReporter = problemReporter;
            this.ops = ops;
            this.output = output;
        }

        @Override
        public ValueOutput addChild() {
            int size = this.output.size();
            CompoundTag compoundTag = new CompoundTag();
            this.output.add(compoundTag);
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

    static class TypedListWrapper<T>
    implements ValueOutput.TypedOutputList<T> {
        private final ProblemReporter problemReporter;
        private final String name;
        private final DynamicOps<Tag> ops;
        private final Codec<T> codec;
        private final ListTag output;
        private static transient /* synthetic */ String HcMxxEPLOT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        TypedListWrapper(ProblemReporter problemReporter, String name, DynamicOps<Tag> ops, Codec<T> codec, ListTag output) {
            this.problemReporter = problemReporter;
            this.name = name;
            this.ops = ops;
            this.codec = codec;
            this.output = output;
        }

        @Override
        public void add(T element) {
            DataResult<Tag> dataResult = this.codec.encodeStart(this.ops, (Tag)element);
            Objects.requireNonNull(dataResult);
            DataResult<Tag> dataResult2 = dataResult;
            int n = 0;
            switch (SwitchBootstraps.typeSwitch("typeSwitch", new Object[]{DataResult.Success.class, DataResult.Error.class}, dataResult2, n)) {
                case 0: {
                    DataResult.Success success = (DataResult.Success)dataResult2;
                    this.output.add((Tag)success.value());
                    break;
                }
                case 1: {
                    DataResult.Error error = (DataResult.Error)dataResult2;
                    this.problemReporter.report(new EncodeToListFailedProblem(this.name, element, error));
                    error.partialValue().ifPresent(this.output::add);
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
    }

    public record EncodeToListFailedProblem(String name, Object value, DataResult.Error<?> error) implements ProblemReporter.Problem
    {
        private static transient /* synthetic */ String jdldPqadtZ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public String description() {
            return "Failed to append value '" + String.valueOf(this.value) + "' to list '" + this.name + "': " + this.error.message();
        }
    }
}

