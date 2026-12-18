// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.functions;

import net.minecraft.nbt.ListTag;
import com.google.common.collect.Iterables;
import net.minecraft.util.StringRepresentable;
import com.mojang.datafixers.util.Function3;
import com.mojang.serialization.Codec;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.arguments.NbtPathArgument;
import com.google.common.collect.Lists;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.Products;
import net.minecraft.world.level.storage.loot.providers.nbt.NbtProviders;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.storage.loot.providers.nbt.ContextNbtProvider;
import net.minecraft.nbt.Tag;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.nbt.CompoundTag;
import org.apache.commons.lang3.mutable.MutableObject;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.context.ContextKey;
import java.util.Set;
import java.util.Collection;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.List;
import net.minecraft.world.level.storage.loot.providers.nbt.NbtProvider;
import com.mojang.serialization.MapCodec;

public class CopyCustomDataFunction extends LootItemConditionalFunction
{
    public static final MapCodec<CopyCustomDataFunction> CODEC;
    private final NbtProvider source;
    private final List<CopyOperation> operations;
    
    CopyCustomDataFunction(final List<LootItemCondition> predicates, final NbtProvider source, final List<CopyOperation> operations) {
        super(predicates);
        this.source = source;
        this.operations = List.copyOf((Collection<? extends CopyOperation>)operations);
    }
    
    @Override
    public LootItemFunctionType<CopyCustomDataFunction> getType() {
        return LootItemFunctions.COPY_CUSTOM_DATA;
    }
    
    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return this.source.getReferencedContextParams();
    }
    
    public ItemStack run(final ItemStack stack, final LootContext context) {
        final Tag tag = this.source.get(context);
        if (tag == null) {
            return stack;
        }
        final MutableObject<CompoundTag> mutableObject = new MutableObject<CompoundTag>();
        final Supplier<Tag> supplier = (Supplier<Tag>)(() -> {
            if (mutableObject.get() == null) {
                mutableObject.setValue(stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag());
            }
            return (Object)mutableObject.get();
        });
        this.operations.forEach(operation -> operation.apply(supplier, tag));
        final CompoundTag compoundTag = mutableObject.get();
        if (compoundTag != null) {
            CustomData.set(DataComponents.CUSTOM_DATA, stack, compoundTag);
        }
        return stack;
    }
    
    @Deprecated
    public static Builder copyData(final NbtProvider source) {
        return new Builder(source);
    }
    
    public static Builder copyData(final LootContext.EntityTarget target) {
        return new Builder(ContextNbtProvider.forContextEntity(target));
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> LootItemConditionalFunction.commonFields((RecordCodecBuilder.Instance<LootItemConditionalFunction>)instance).and((Products.P2<RecordCodecBuilder.Mu<LootItemConditionalFunction>, NbtProvider, List>)instance.group(NbtProviders.CODEC.fieldOf("source").forGetter(function -> function.source), CopyOperation.CODEC.listOf().fieldOf("ops").forGetter(function -> function.operations))).apply(instance, CopyCustomDataFunction::new));
    }
    
    public static class Builder extends LootItemConditionalFunction.Builder<Builder>
    {
        private final NbtProvider source;
        private final List<CopyOperation> ops;
        
        Builder(final NbtProvider source) {
            this.ops = (List<CopyOperation>)Lists.newArrayList();
            this.source = source;
        }
        
        public Builder copy(final String sourceKey, final String destinationKey, final MergeStrategy mergeStrategy) {
            try {
                this.ops.add(new CopyOperation(NbtPathArgument.NbtPath.of(sourceKey), NbtPathArgument.NbtPath.of(destinationKey), mergeStrategy));
                return this;
            }
            catch (final CommandSyntaxException var5) {
                throw new IllegalArgumentException(var5);
            }
        }
        
        public Builder copy(final String sourceKey, final String destinationKey) {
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
        public static final Codec<CopyOperation> CODEC;
        
        public void apply(final Supplier<Tag> sourceTag, final Tag tag) {
            try {
                final List<Tag> list = this.sourcePath.get(tag);
                if (!list.isEmpty()) {
                    this.op.merge(sourceTag.get(), this.targetPath, list);
                }
            }
            catch (final CommandSyntaxException ex) {}
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(NbtPathArgument.NbtPath.CODEC.fieldOf("source").forGetter(CopyOperation::sourcePath), NbtPathArgument.NbtPath.CODEC.fieldOf("target").forGetter(CopyOperation::targetPath), MergeStrategy.CODEC.fieldOf("op").forGetter(CopyOperation::op)).apply(instance, CopyOperation::new));
        }
    }
    
    public enum MergeStrategy implements StringRepresentable permits CopyCustomDataFunction$MergeStrategy$1, CopyCustomDataFunction$MergeStrategy$2, CopyCustomDataFunction$MergeStrategy$3
    {
        REPLACE("replace") {
            @Override
            public void merge(final Tag tag, final NbtPathArgument.NbtPath path, final List<Tag> currentData) throws CommandSyntaxException {
                path.set(tag, Iterables.getLast(currentData));
            }
        }, 
        APPEND("append") {
            @Override
            public void merge(final Tag tag, final NbtPathArgument.NbtPath path, final List<Tag> currentData) throws CommandSyntaxException {
                final List<Tag> list = path.getOrCreate(tag, (Supplier<Tag>)ListTag::new);
                list.forEach(tag1 -> {
                    if (tag1 instanceof final ListTag listTag) {
                        currentData.forEach(tag2 -> listTag.add(tag2.copy()));
                    }
                });
            }
        }, 
        MERGE("merge") {
            @Override
            public void merge(final Tag tag, final NbtPathArgument.NbtPath path, final List<Tag> currentData) throws CommandSyntaxException {
                final List<Tag> list = path.getOrCreate(tag, (Supplier<Tag>)CompoundTag::new);
                list.forEach(tag1 -> {
                    if (tag1 instanceof final CompoundTag compoundTag2) {
                        currentData.forEach(tag2 -> {
                            if (tag2 instanceof final CompoundTag compoundTag) {
                                compoundTag2.merge(compoundTag);
                            }
                        });
                    }
                });
            }
        };
        
        public static final Codec<MergeStrategy> CODEC;
        private final String name;
        
        public abstract void merge(final Tag p0, final NbtPathArgument.NbtPath p1, final List<Tag> p2) throws CommandSyntaxException;
        
        private MergeStrategy(final String name) {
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
