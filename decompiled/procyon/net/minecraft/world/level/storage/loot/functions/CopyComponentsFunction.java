// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.Products;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.stream.Stream;
import java.util.Collection;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.context.ContextKey;
import java.util.Set;
import net.minecraft.util.Util;
import java.util.Objects;
import java.util.ArrayList;
import java.util.function.Function;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.function.Predicate;
import net.minecraft.core.component.DataComponentType;
import java.util.List;
import java.util.Optional;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.level.storage.loot.LootContextArg;
import com.mojang.serialization.Codec;

public class CopyComponentsFunction extends LootItemConditionalFunction
{
    private static final Codec<LootContextArg<DataComponentGetter>> GETTER_CODEC;
    public static final MapCodec<CopyComponentsFunction> CODEC;
    private final LootContextArg<DataComponentGetter> source;
    private final Optional<List<DataComponentType<?>>> include;
    private final Optional<List<DataComponentType<?>>> exclude;
    private final Predicate<DataComponentType<?>> bakedPredicate;
    
    CopyComponentsFunction(final List<LootItemCondition> predicates, final LootContextArg<DataComponentGetter> source, final Optional<List<DataComponentType<?>>> include, final Optional<List<DataComponentType<?>>> exclude) {
        super(predicates);
        this.source = source;
        this.include = include.map((Function<? super List<DataComponentType<?>>, ? extends List<DataComponentType<?>>>)List::copyOf);
        this.exclude = exclude.map((Function<? super List<DataComponentType<?>>, ? extends List<DataComponentType<?>>>)List::copyOf);
        final List<Predicate<DataComponentType<?>>> list = new ArrayList<Predicate<DataComponentType<?>>>(2);
        exclude.ifPresent(list1 -> list.add(dataComponentType -> !list1.contains(dataComponentType)));
        include.ifPresent(list1 -> {
            Objects.requireNonNull(list1);
            list.add(list1::contains);
            return;
        });
        this.bakedPredicate = Util.allOf((List<? extends Predicate<? super DataComponentType<?>>>)list);
    }
    
    @Override
    public LootItemFunctionType<CopyComponentsFunction> getType() {
        return LootItemFunctions.COPY_COMPONENTS;
    }
    
    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return Set.of(this.source.contextParam());
    }
    
    public ItemStack run(final ItemStack stack, final LootContext context) {
        final DataComponentGetter dataComponentGetter = this.source.get(context);
        if (dataComponentGetter != null) {
            if (dataComponentGetter instanceof final DataComponentMap dataComponentMap) {
                stack.applyComponents(dataComponentMap.filter(this.bakedPredicate));
            }
            else {
                final Collection<DataComponentType<?>> collection = this.exclude.orElse(List.of());
                this.include.map((Function<? super List<DataComponentType<?>>, ? extends Stream<Object>>)Collection::stream).orElse(BuiltInRegistries.DATA_COMPONENT_TYPE.listElements().map((Function<? super Holder.Reference<Object>, ?>)Holder::value)).forEach(dataComponentType -> {
                    if (!collection.contains(dataComponentType)) {
                        final TypedDataComponent<?> typed = dataComponentGetter.getTyped((DataComponentType<?>)dataComponentType);
                        if (typed != null) {
                            stack.set(typed);
                        }
                    }
                    return;
                });
            }
        }
        return stack;
    }
    
    public static Builder copyComponentsFromEntity(final ContextKey<? extends Entity> contextParam) {
        return new Builder(new DirectSource<Object>(contextParam));
    }
    
    public static Builder copyComponentsFromBlockEntity(final ContextKey<? extends BlockEntity> contextParam) {
        return new Builder(new BlockEntitySource(contextParam));
    }
    
    static {
        GETTER_CODEC = LootContextArg.createArgCodec(argCodecBuilder -> argCodecBuilder.anyEntity(DirectSource::new).anyBlockEntity(BlockEntitySource::new).anyItemStack(DirectSource::new));
        CODEC = RecordCodecBuilder.mapCodec(instance -> LootItemConditionalFunction.commonFields((RecordCodecBuilder.Instance<LootItemConditionalFunction>)instance).and((Products.P3<RecordCodecBuilder.Mu<LootItemConditionalFunction>, LootContextArg, Optional, Optional>)instance.group(CopyComponentsFunction.GETTER_CODEC.fieldOf("source").forGetter(copyComponentsFunction -> copyComponentsFunction.source), DataComponentType.CODEC.listOf().optionalFieldOf("include").forGetter(copyComponentsFunction -> copyComponentsFunction.include), DataComponentType.CODEC.listOf().optionalFieldOf("exclude").forGetter(copyComponentsFunction -> copyComponentsFunction.exclude))).apply(instance, CopyComponentsFunction::new));
    }
    
    record BlockEntitySource(ContextKey<? extends BlockEntity> contextParam) implements LootContextArg.Getter<BlockEntity, DataComponentGetter> {
        @Override
        public DataComponentGetter get(final BlockEntity value) {
            return value.collectComponents();
        }
    }
    
    public static class Builder extends LootItemConditionalFunction.Builder<Builder>
    {
        private final LootContextArg<DataComponentGetter> source;
        private Optional<ImmutableList.Builder<DataComponentType<?>>> include;
        private Optional<ImmutableList.Builder<DataComponentType<?>>> exclude;
        
        Builder(final LootContextArg<DataComponentGetter> source) {
            this.include = Optional.empty();
            this.exclude = Optional.empty();
            this.source = source;
        }
        
        public Builder include(final DataComponentType<?> include) {
            if (this.include.isEmpty()) {
                this.include = Optional.of(ImmutableList.builder());
            }
            this.include.get().add(include);
            return this;
        }
        
        public Builder exclude(final DataComponentType<?> exclude) {
            if (this.exclude.isEmpty()) {
                this.exclude = Optional.of(ImmutableList.builder());
            }
            this.exclude.get().add(exclude);
            return this;
        }
        
        @Override
        protected Builder getThis() {
            return this;
        }
        
        @Override
        public LootItemFunction build() {
            return new CopyComponentsFunction(this.getConditions(), this.source, this.include.map((Function<? super ImmutableList.Builder<DataComponentType<?>>, ? extends List<DataComponentType<?>>>)ImmutableList.Builder::build), this.exclude.map((Function<? super ImmutableList.Builder<DataComponentType<?>>, ? extends List<DataComponentType<?>>>)ImmutableList.Builder::build));
        }
    }
    
    record DirectSource<T extends DataComponentGetter>(ContextKey<? extends T> contextParam) implements LootContextArg.Getter<T, DataComponentGetter> {
        @Override
        public DataComponentGetter get(final T value) {
            return value;
        }
    }
}
