// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.List;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.core.Holder;
import com.mojang.serialization.MapCodec;

public class SetPotionFunction extends LootItemConditionalFunction
{
    public static final MapCodec<SetPotionFunction> CODEC;
    private final Holder<Potion> potion;
    
    private SetPotionFunction(final List<LootItemCondition> predicates, final Holder<Potion> potion) {
        super(predicates);
        this.potion = potion;
    }
    
    @Override
    public LootItemFunctionType<SetPotionFunction> getType() {
        return LootItemFunctions.SET_POTION;
    }
    
    public ItemStack run(final ItemStack stack, final LootContext context) {
        stack.update(DataComponents.POTION_CONTENTS, PotionContents.EMPTY, this.potion, PotionContents::withPotion);
        return stack;
    }
    
    public static Builder<?> setPotion(final Holder<Potion> potion) {
        return LootItemConditionalFunction.simpleBuilder(list -> new SetPotionFunction(list, potion));
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> LootItemConditionalFunction.commonFields((RecordCodecBuilder.Instance<LootItemConditionalFunction>)instance).and((App<RecordCodecBuilder.Mu<LootItemConditionalFunction>, Holder<Potion>>)Potion.CODEC.fieldOf("id").forGetter(setPotionFunction -> setPotionFunction.potion)).apply(instance, SetPotionFunction::new));
    }
}
