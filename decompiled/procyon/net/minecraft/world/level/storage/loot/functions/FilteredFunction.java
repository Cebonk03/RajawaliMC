// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.Products;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.List;
import java.util.Optional;
import net.minecraft.advancements.criterion.ItemPredicate;
import com.mojang.serialization.MapCodec;

public class FilteredFunction extends LootItemConditionalFunction
{
    public static final MapCodec<FilteredFunction> CODEC;
    private final ItemPredicate filter;
    private final Optional<LootItemFunction> onPass;
    private final Optional<LootItemFunction> onFail;
    
    FilteredFunction(final List<LootItemCondition> predicates, final ItemPredicate filter, final Optional<LootItemFunction> onPass, final Optional<LootItemFunction> onFail) {
        super(predicates);
        this.filter = filter;
        this.onPass = onPass;
        this.onFail = onFail;
    }
    
    @Override
    public LootItemFunctionType<FilteredFunction> getType() {
        return LootItemFunctions.FILTERED;
    }
    
    public ItemStack run(final ItemStack stack, final LootContext context) {
        final Optional<LootItemFunction> optional = this.filter.test(stack) ? this.onPass : this.onFail;
        return optional.isPresent() ? optional.get().apply(stack, context) : stack;
    }
    
    @Override
    public void validate(final ValidationContext context) {
        super.validate(context);
        this.onPass.ifPresent(lootItemFunction -> lootItemFunction.validate(context.forChild(new ProblemReporter.FieldPathElement("on_pass"))));
        this.onFail.ifPresent(lootItemFunction -> lootItemFunction.validate(context.forChild(new ProblemReporter.FieldPathElement("on_fail"))));
    }
    
    public static Builder filtered(final ItemPredicate itemPredicate) {
        return new Builder(itemPredicate);
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> LootItemConditionalFunction.commonFields((RecordCodecBuilder.Instance<LootItemConditionalFunction>)instance).and((Products.P3<RecordCodecBuilder.Mu<LootItemConditionalFunction>, ItemPredicate, Optional, Optional>)instance.group(ItemPredicate.CODEC.fieldOf("item_filter").forGetter(filteredFunction -> filteredFunction.filter), LootItemFunctions.ROOT_CODEC.optionalFieldOf("on_pass").forGetter(filteredFunction -> filteredFunction.onPass), LootItemFunctions.ROOT_CODEC.optionalFieldOf("on_fail").forGetter(filteredFunction -> filteredFunction.onFail))).apply(instance, FilteredFunction::new));
    }
    
    public static class Builder extends LootItemConditionalFunction.Builder<Builder>
    {
        private final ItemPredicate itemPredicate;
        private Optional<LootItemFunction> onPass;
        private Optional<LootItemFunction> onFail;
        
        Builder(final ItemPredicate itemPredicate) {
            this.onPass = Optional.empty();
            this.onFail = Optional.empty();
            this.itemPredicate = itemPredicate;
        }
        
        @Override
        protected Builder getThis() {
            return this;
        }
        
        public Builder onPass(final Optional<LootItemFunction> onPass) {
            this.onPass = onPass;
            return this;
        }
        
        public Builder onFail(final Optional<LootItemFunction> onFail) {
            this.onFail = onFail;
            return this;
        }
        
        @Override
        public LootItemFunction build() {
            return new FilteredFunction(this.getConditions(), this.itemPredicate, this.onPass, this.onFail);
        }
    }
}
