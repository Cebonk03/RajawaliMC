// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.component.OminousBottleAmplifier;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Mth;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.context.ContextKey;
import java.util.Set;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.List;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import com.mojang.serialization.MapCodec;

public class SetOminousBottleAmplifierFunction extends LootItemConditionalFunction
{
    static final MapCodec<SetOminousBottleAmplifierFunction> CODEC;
    private final NumberProvider amplifierGenerator;
    
    private SetOminousBottleAmplifierFunction(final List<LootItemCondition> predicates, final NumberProvider amplifierGenerator) {
        super(predicates);
        this.amplifierGenerator = amplifierGenerator;
    }
    
    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return this.amplifierGenerator.getReferencedContextParams();
    }
    
    @Override
    public LootItemFunctionType<SetOminousBottleAmplifierFunction> getType() {
        return LootItemFunctions.SET_OMINOUS_BOTTLE_AMPLIFIER;
    }
    
    public ItemStack run(final ItemStack stack, final LootContext context) {
        final int i = Mth.clamp(this.amplifierGenerator.getInt(context), 0, 4);
        stack.set(DataComponents.OMINOUS_BOTTLE_AMPLIFIER, new OminousBottleAmplifier(i));
        return stack;
    }
    
    public NumberProvider amplifier() {
        return this.amplifierGenerator;
    }
    
    public static Builder<?> setAmplifier(final NumberProvider amplifier) {
        return LootItemConditionalFunction.simpleBuilder(list -> new SetOminousBottleAmplifierFunction(list, amplifier));
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> LootItemConditionalFunction.commonFields((RecordCodecBuilder.Instance<LootItemConditionalFunction>)instance).and((App<RecordCodecBuilder.Mu<LootItemConditionalFunction>, NumberProvider>)NumberProviders.CODEC.fieldOf("amplifier").forGetter(setOminousBottleAmplifierFunction -> setOminousBottleAmplifierFunction.amplifierGenerator)).apply(instance, SetOminousBottleAmplifierFunction::new));
    }
}
