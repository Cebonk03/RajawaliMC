// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.context.ContextKey;
import java.util.Set;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.List;
import net.minecraft.world.level.storage.loot.IntRange;
import com.mojang.serialization.MapCodec;

public class LimitCount extends LootItemConditionalFunction
{
    public static final MapCodec<LimitCount> CODEC;
    private final IntRange limiter;
    
    private LimitCount(final List<LootItemCondition> predicates, final IntRange limiter) {
        super(predicates);
        this.limiter = limiter;
    }
    
    @Override
    public LootItemFunctionType<LimitCount> getType() {
        return LootItemFunctions.LIMIT_COUNT;
    }
    
    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return this.limiter.getReferencedContextParams();
    }
    
    public ItemStack run(final ItemStack stack, final LootContext context) {
        final int i = this.limiter.clamp(context, stack.getCount());
        stack.setCount(i);
        return stack;
    }
    
    public static Builder<?> limitCount(final IntRange countLimit) {
        return LootItemConditionalFunction.simpleBuilder(list -> new LimitCount(list, countLimit));
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> LootItemConditionalFunction.commonFields((RecordCodecBuilder.Instance<LootItemConditionalFunction>)instance).and((App<RecordCodecBuilder.Mu<LootItemConditionalFunction>, IntRange>)IntRange.CODEC.fieldOf("limit").forGetter(limitCount -> limitCount.limiter)).apply(instance, LimitCount::new));
    }
}
