// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Function;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.List;
import com.mojang.serialization.MapCodec;

public class ApplyExplosionDecay extends LootItemConditionalFunction
{
    public static final MapCodec<ApplyExplosionDecay> CODEC;
    
    private ApplyExplosionDecay(final List<LootItemCondition> predicates) {
        super(predicates);
    }
    
    @Override
    public LootItemFunctionType<ApplyExplosionDecay> getType() {
        return LootItemFunctions.EXPLOSION_DECAY;
    }
    
    public ItemStack run(final ItemStack stack, final LootContext context) {
        final Float _float = context.getOptionalParameter(LootContextParams.EXPLOSION_RADIUS);
        if (_float != null) {
            final RandomSource random = context.getRandom();
            final float f = 1.0f / _float;
            final int count = stack.getCount();
            int i = 0;
            for (int i2 = 0; i2 < count; ++i2) {
                if (random.nextFloat() <= f) {
                    ++i;
                }
            }
            stack.setCount(i);
        }
        return stack;
    }
    
    public static Builder<?> explosionDecay() {
        return LootItemConditionalFunction.simpleBuilder((Function<List<LootItemCondition>, LootItemFunction>)ApplyExplosionDecay::new);
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> LootItemConditionalFunction.commonFields((RecordCodecBuilder.Instance<LootItemConditionalFunction>)instance).apply(instance, ApplyExplosionDecay::new));
    }
}
