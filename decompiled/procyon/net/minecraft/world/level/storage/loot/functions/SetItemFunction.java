// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.core.Holder;
import com.mojang.serialization.MapCodec;

public class SetItemFunction extends LootItemConditionalFunction
{
    public static final MapCodec<SetItemFunction> CODEC;
    private final Holder<Item> item;
    
    private SetItemFunction(final List<LootItemCondition> predicates, final Holder<Item> item) {
        super(predicates);
        this.item = item;
    }
    
    @Override
    public LootItemFunctionType<SetItemFunction> getType() {
        return LootItemFunctions.SET_ITEM;
    }
    
    public ItemStack run(final ItemStack stack, final LootContext context) {
        return stack.transmuteCopy(this.item.value());
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> LootItemConditionalFunction.commonFields((RecordCodecBuilder.Instance<LootItemConditionalFunction>)instance).and((App<RecordCodecBuilder.Mu<LootItemConditionalFunction>, Holder<Item>>)Item.CODEC.fieldOf("item").forGetter(setItemFunction -> setItemFunction.item)).apply(instance, SetItemFunction::new));
    }
}
