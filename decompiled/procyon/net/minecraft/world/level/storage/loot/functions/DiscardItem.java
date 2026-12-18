// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Function;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.List;
import com.mojang.serialization.MapCodec;

public class DiscardItem extends LootItemConditionalFunction
{
    public static final MapCodec<DiscardItem> CODEC;
    
    protected DiscardItem(final List<LootItemCondition> predicates) {
        super(predicates);
    }
    
    @Override
    public LootItemFunctionType<DiscardItem> getType() {
        return LootItemFunctions.DISCARD;
    }
    
    @Override
    protected ItemStack run(final ItemStack stack, final LootContext context) {
        return ItemStack.EMPTY;
    }
    
    public static Builder<?> discardItem() {
        return LootItemConditionalFunction.simpleBuilder((Function<List<LootItemCondition>, LootItemFunction>)DiscardItem::new);
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> LootItemConditionalFunction.commonFields((RecordCodecBuilder.Instance<LootItemConditionalFunction>)instance).apply(instance, DiscardItem::new));
    }
}
