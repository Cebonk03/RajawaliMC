// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.List;
import net.minecraft.core.component.DataComponentPatch;
import com.mojang.serialization.MapCodec;

public class SetComponentsFunction extends LootItemConditionalFunction
{
    public static final MapCodec<SetComponentsFunction> CODEC;
    private final DataComponentPatch components;
    
    private SetComponentsFunction(final List<LootItemCondition> predicates, final DataComponentPatch components) {
        super(predicates);
        this.components = components;
    }
    
    @Override
    public LootItemFunctionType<SetComponentsFunction> getType() {
        return LootItemFunctions.SET_COMPONENTS;
    }
    
    public ItemStack run(final ItemStack stack, final LootContext context) {
        stack.applyComponentsAndValidate(this.components);
        return stack;
    }
    
    public static <T> Builder<?> setComponent(final DataComponentType<T> component, final T value) {
        return LootItemConditionalFunction.simpleBuilder(list -> new SetComponentsFunction(list, DataComponentPatch.builder().set(component, value).build()));
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> LootItemConditionalFunction.commonFields((RecordCodecBuilder.Instance<LootItemConditionalFunction>)instance).and((App<RecordCodecBuilder.Mu<LootItemConditionalFunction>, DataComponentPatch>)DataComponentPatch.CODEC.fieldOf("components").forGetter(setComponentsFunction -> setComponentsFunction.components)).apply(instance, SetComponentsFunction::new));
    }
}
