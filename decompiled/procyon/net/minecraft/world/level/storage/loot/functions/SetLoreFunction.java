// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.Products;
import net.minecraft.network.chat.ComponentSerialization;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.UnaryOperator;
import java.util.function.Function;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import java.util.function.Supplier;
import net.minecraft.util.context.ContextKey;
import java.util.Set;
import java.util.Collection;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.LootContext;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import java.util.List;
import com.mojang.serialization.MapCodec;

public class SetLoreFunction extends LootItemConditionalFunction
{
    public static final MapCodec<SetLoreFunction> CODEC;
    private final List<Component> lore;
    private final ListOperation mode;
    private final Optional<LootContext.EntityTarget> resolutionContext;
    
    public SetLoreFunction(final List<LootItemCondition> predicates, final List<Component> lore, final ListOperation mode, final Optional<LootContext.EntityTarget> resolutionContext) {
        super(predicates);
        this.lore = List.copyOf((Collection<? extends Component>)lore);
        this.mode = mode;
        this.resolutionContext = resolutionContext;
    }
    
    @Override
    public LootItemFunctionType<SetLoreFunction> getType() {
        return LootItemFunctions.SET_LORE;
    }
    
    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return this.resolutionContext.map(entityTarget -> Set.of(entityTarget.contextParam())).orElseGet(Set::of);
    }
    
    public ItemStack run(final ItemStack stack, final LootContext context) {
        stack.update(DataComponents.LORE, ItemLore.EMPTY, itemLore -> new ItemLore(this.updateLore(itemLore, context)));
        return stack;
    }
    
    private List<Component> updateLore(final ItemLore itemLore, final LootContext context) {
        if (itemLore == null && this.lore.isEmpty()) {
            return List.of();
        }
        final UnaryOperator<Component> unaryOperator = SetNameFunction.createResolver(context, this.resolutionContext.orElse(null));
        final List<Component> list = this.lore.stream().map((Function<? super Object, ? extends Component>)unaryOperator).toList();
        return this.mode.apply(itemLore.lines(), list, 256);
    }
    
    public static Builder setLore() {
        return new Builder();
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> LootItemConditionalFunction.commonFields((RecordCodecBuilder.Instance<LootItemConditionalFunction>)instance).and((Products.P3<RecordCodecBuilder.Mu<LootItemConditionalFunction>, List, ListOperation, Optional>)instance.group(ComponentSerialization.CODEC.sizeLimitedListOf(256).fieldOf("lore").forGetter(setLoreFunction -> setLoreFunction.lore), ListOperation.codec(256).forGetter(setLoreFunction -> setLoreFunction.mode), LootContext.EntityTarget.CODEC.optionalFieldOf("entity").forGetter(setLoreFunction -> setLoreFunction.resolutionContext))).apply(instance, SetLoreFunction::new));
    }
    
    public static class Builder extends LootItemConditionalFunction.Builder<Builder>
    {
        private Optional<LootContext.EntityTarget> resolutionContext;
        private final ImmutableList.Builder<Component> lore;
        private ListOperation mode;
        
        public Builder() {
            this.resolutionContext = Optional.empty();
            this.lore = ImmutableList.builder();
            this.mode = ListOperation.Append.INSTANCE;
        }
        
        public Builder setMode(final ListOperation mode) {
            this.mode = mode;
            return this;
        }
        
        public Builder setResolutionContext(final LootContext.EntityTarget resolutionContext) {
            this.resolutionContext = Optional.of(resolutionContext);
            return this;
        }
        
        public Builder addLine(final Component line) {
            this.lore.add(line);
            return this;
        }
        
        @Override
        protected Builder getThis() {
            return this;
        }
        
        @Override
        public LootItemFunction build() {
            return new SetLoreFunction(this.getConditions(), this.lore.build(), this.mode, this.resolutionContext);
        }
    }
}
