// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.Products;
import com.mojang.serialization.Codec;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.level.block.state.BlockState;
import java.util.stream.Stream;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.function.Predicate;
import java.util.function.Function;
import net.minecraft.world.level.block.state.StateDefinition;
import java.util.Objects;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.List;
import net.minecraft.world.level.block.state.properties.Property;
import java.util.Set;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.Holder;
import com.mojang.serialization.MapCodec;

public class CopyBlockState extends LootItemConditionalFunction
{
    public static final MapCodec<CopyBlockState> CODEC;
    private final Holder<Block> block;
    private final Set<Property<?>> properties;
    
    CopyBlockState(final List<LootItemCondition> predicates, final Holder<Block> block, final Set<Property<?>> properties) {
        super(predicates);
        this.block = block;
        this.properties = properties;
    }
    
    private CopyBlockState(final List<LootItemCondition> predicates, final Holder<Block> block, final List<String> properties) {
        final Stream<Object> stream = properties.stream();
        final StateDefinition<Block, BlockState> stateDefinition = block.value().getStateDefinition();
        Objects.requireNonNull(stateDefinition);
        this(predicates, block, (Set<Property<?>>)stream.map((Function<? super Object, ?>)stateDefinition::getProperty).filter(Objects::nonNull).collect((Collector<? super Object, ?, Set<Object>>)Collectors.toSet()));
    }
    
    @Override
    public LootItemFunctionType<CopyBlockState> getType() {
        return LootItemFunctions.COPY_STATE;
    }
    
    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return (Set<ContextKey<?>>)Set.of(LootContextParams.BLOCK_STATE);
    }
    
    @Override
    protected ItemStack run(final ItemStack stack, final LootContext context) {
        final BlockState blockState = context.getOptionalParameter(LootContextParams.BLOCK_STATE);
        if (blockState != null) {
            stack.update(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY, blockItemStateProperties -> {
                this.properties.iterator();
                final Iterator iterator;
                while (iterator.hasNext()) {
                    final Property<?> property = iterator.next();
                    if (blockState.hasProperty(property)) {
                        blockItemStateProperties = blockItemStateProperties.with(property, blockState);
                    }
                }
                return blockItemStateProperties;
            });
        }
        return stack;
    }
    
    public static Builder copyState(final Block block) {
        return new Builder(block);
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> LootItemConditionalFunction.commonFields((RecordCodecBuilder.Instance<LootItemConditionalFunction>)instance).and((Products.P2<RecordCodecBuilder.Mu<LootItemConditionalFunction>, Holder, List>)instance.group(BuiltInRegistries.BLOCK.holderByNameCodec().fieldOf("block").forGetter(copyBlockState -> copyBlockState.block), Codec.STRING.listOf().fieldOf("properties").forGetter(copyBlockState -> copyBlockState.properties.stream().map((Function<? super Object, ?>)Property::getName).toList()))).apply(instance, CopyBlockState::new));
    }
    
    public static class Builder extends LootItemConditionalFunction.Builder<Builder>
    {
        private final Holder<Block> block;
        private final ImmutableSet.Builder<Property<?>> properties;
        
        Builder(final Block block) {
            this.properties = ImmutableSet.builder();
            this.block = block.builtInRegistryHolder();
        }
        
        public Builder copy(final Property<?> property) {
            if (!this.block.value().getStateDefinition().getProperties().contains(property)) {
                throw new IllegalStateException("Property " + String.valueOf(property) + " is not present on block " + String.valueOf(this.block));
            }
            this.properties.add(property);
            return this;
        }
        
        @Override
        protected Builder getThis() {
            return this;
        }
        
        @Override
        public LootItemFunction build() {
            return new CopyBlockState(this.getConditions(), this.block, this.properties.build());
        }
    }
}
