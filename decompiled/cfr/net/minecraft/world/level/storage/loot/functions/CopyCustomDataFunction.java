/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctions;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.nbt.ContextNbtProvider;
import net.minecraft.world.level.storage.loot.providers.nbt.NbtProvider;
import net.minecraft.world.level.storage.loot.providers.nbt.NbtProviders;
import org.apache.commons.lang3.mutable.MutableObject;

public class CopyCustomDataFunction
extends LootItemConditionalFunction {
    public static final MapCodec<CopyCustomDataFunction> CODEC = RecordCodecBuilder.mapCodec(instance -> CopyCustomDataFunction.commonFields(instance).and(instance.group(((MapCodec)NbtProviders.CODEC.fieldOf("source")).forGetter(function -> function.source), ((MapCodec)CopyOperation.CODEC.listOf().fieldOf("ops")).forGetter(function -> function.operations))).apply((Applicative<CopyCustomDataFunction, ?>)instance, CopyCustomDataFunction::new));
    private final NbtProvider source;
    private final List<CopyOperation> operations;
    private static transient /* synthetic */ String bUmPRDbRmD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    CopyCustomDataFunction(List<LootItemCondition> predicates, NbtProvider source, List<CopyOperation> operations) {
        super(predicates);
        this.source = source;
        this.operations = List.copyOf(operations);
    }

    public LootItemFunctionType<CopyCustomDataFunction> getType() {
        return LootItemFunctions.COPY_CUSTOM_DATA;
    }

    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return this.source.getReferencedContextParams();
    }

    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        Tag tag = this.source.get(context);
        if (tag == null) {
            return stack;
        }
        MutableObject mutableObject = new MutableObject();
        Supplier<Tag> supplier = () -> {
            if (mutableObject.get() == null) {
                mutableObject.setValue(stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag());
            }
            return (Tag)mutableObject.get();
        };
        this.operations.forEach(operation -> operation.apply(supplier, tag));
        CompoundTag compoundTag = (CompoundTag)mutableObject.get();
        if (compoundTag != null) {
            CustomData.set(DataComponents.CUSTOM_DATA, stack, compoundTag);
        }
        return stack;
    }

    @Deprecated
    public static Builder copyData(NbtProvider source) {
        return new Builder(source);
    }

    public static Builder copyData(LootContext.EntityTarget target) {
        return new Builder(ContextNbtProvider.forContextEntity(target));
    }

    public static class Builder
    extends LootItemConditionalFunction.Builder<Builder> {
        private final NbtProvider source;
        private final List<CopyOperation> ops = Lists.newArrayList();
        private static transient /* synthetic */ String CbHgNjzSWv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        Builder(NbtProvider source) {
            this.source = source;
        }

        public Builder copy(String sourceKey, String destinationKey, MergeStrategy mergeStrategy) {
            try {
                this.ops.add(new CopyOperation(NbtPathArgument.NbtPath.of(sourceKey), NbtPathArgument.NbtPath.of(destinationKey), mergeStrategy));
                return this;
            }
            catch (CommandSyntaxException var5) {
                throw new IllegalArgumentException(var5);
            }
        }

        public Builder copy(String sourceKey, String destinationKey) {
            return this.copy(sourceKey, destinationKey, MergeStrategy.REPLACE);
        }

        @Override
        protected Builder getThis() {
            return this;
        }

        @Override
        public LootItemFunction build() {
            return new CopyCustomDataFunction(this.getConditions(), this.source, this.ops);
        }
    }

    record CopyOperation(NbtPathArgument.NbtPath sourcePath, NbtPathArgument.NbtPath targetPath, MergeStrategy op) {
        public static final Codec<CopyOperation> CODEC = RecordCodecBuilder.create(instance -> instance.group(((MapCodec)NbtPathArgument.NbtPath.CODEC.fieldOf("source")).forGetter(CopyOperation::sourcePath), ((MapCodec)NbtPathArgument.NbtPath.CODEC.fieldOf("target")).forGetter(CopyOperation::targetPath), ((MapCodec)MergeStrategy.CODEC.fieldOf("op")).forGetter(CopyOperation::op)).apply((Applicative<CopyOperation, ?>)instance, CopyOperation::new));
        private static transient /* synthetic */ String ufRYvzuvVq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public void apply(Supplier<Tag> sourceTag, Tag tag) {
            try {
                List<Tag> list = this.sourcePath.get(tag);
                if (!list.isEmpty()) {
                    this.op.merge(sourceTag.get(), this.targetPath, list);
                }
            }
            catch (CommandSyntaxException commandSyntaxException) {
                // empty catch block
            }
        }
    }

    public static enum MergeStrategy implements StringRepresentable
    {
        REPLACE("replace"){

            @Override
            public void merge(Tag tag, NbtPathArgument.NbtPath path, List<Tag> currentData) throws CommandSyntaxException {
                path.set(tag, Iterables.getLast(currentData));
            }
        }
        ,
        APPEND("append"){

            @Override
            public void merge(Tag tag, NbtPathArgument.NbtPath path, List<Tag> currentData) throws CommandSyntaxException {
                List<Tag> list = path.getOrCreate(tag, ListTag::new);
                list.forEach(tag1 -> {
                    if (tag1 instanceof ListTag) {
                        currentData.forEach(tag2 -> ((ListTag)tag1).add(tag2.copy()));
                    }
                });
            }
        }
        ,
        MERGE("merge"){

            @Override
            public void merge(Tag tag, NbtPathArgument.NbtPath path, List<Tag> currentData) throws CommandSyntaxException {
                List<Tag> list = path.getOrCreate(tag, CompoundTag::new);
                list.forEach(tag1 -> {
                    if (tag1 instanceof CompoundTag) {
                        currentData.forEach(tag2 -> {
                            if (tag2 instanceof CompoundTag) {
                                ((CompoundTag)tag1).merge((CompoundTag)tag2);
                            }
                        });
                    }
                });
            }
        };

        public static final Codec<MergeStrategy> CODEC;
        private final String name;

        public abstract void merge(Tag var1, NbtPathArgument.NbtPath var2, List<Tag> var3) throws CommandSyntaxException;

        private MergeStrategy(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }

        static {
            CODEC = StringRepresentable.fromEnum(MergeStrategy::values);
        }
    }
}

