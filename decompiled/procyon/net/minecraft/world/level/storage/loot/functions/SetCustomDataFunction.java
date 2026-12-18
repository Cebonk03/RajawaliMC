// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.nbt.TagParser;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import com.mojang.serialization.MapCodec;

public class SetCustomDataFunction extends LootItemConditionalFunction
{
    public static final MapCodec<SetCustomDataFunction> CODEC;
    private final CompoundTag tag;
    
    private SetCustomDataFunction(final List<LootItemCondition> predicates, final CompoundTag tag) {
        super(predicates);
        this.tag = tag;
    }
    
    @Override
    public LootItemFunctionType<SetCustomDataFunction> getType() {
        return LootItemFunctions.SET_CUSTOM_DATA;
    }
    
    public ItemStack run(final ItemStack stack, final LootContext context) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, compoundTag -> compoundTag.merge(this.tag));
        return stack;
    }
    
    @Deprecated
    public static Builder<?> setCustomData(final CompoundTag tag) {
        return LootItemConditionalFunction.simpleBuilder(list -> new SetCustomDataFunction(list, tag));
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> LootItemConditionalFunction.commonFields((RecordCodecBuilder.Instance<LootItemConditionalFunction>)instance).and((App<RecordCodecBuilder.Mu<LootItemConditionalFunction>, CompoundTag>)TagParser.LENIENT_CODEC.fieldOf("tag").forGetter(setCustomDataFunction -> setCustomDataFunction.tag)).apply(instance, SetCustomDataFunction::new));
    }
}
