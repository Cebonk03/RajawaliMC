// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.world.item.component.InstrumentComponent;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.List;
import net.minecraft.world.item.Instrument;
import net.minecraft.tags.TagKey;
import com.mojang.serialization.MapCodec;

public class SetInstrumentFunction extends LootItemConditionalFunction
{
    public static final MapCodec<SetInstrumentFunction> CODEC;
    private final TagKey<Instrument> options;
    
    private SetInstrumentFunction(final List<LootItemCondition> predicates, final TagKey<Instrument> options) {
        super(predicates);
        this.options = options;
    }
    
    @Override
    public LootItemFunctionType<SetInstrumentFunction> getType() {
        return LootItemFunctions.SET_INSTRUMENT;
    }
    
    public ItemStack run(final ItemStack stack, final LootContext context) {
        final Registry<Instrument> registry = context.getLevel().registryAccess().lookupOrThrow((ResourceKey<? extends Registry<? extends Instrument>>)Registries.INSTRUMENT);
        final Optional<Holder<Instrument>> randomElementOf = registry.getRandomElementOf(this.options, context.getRandom());
        if (randomElementOf.isPresent()) {
            stack.set(DataComponents.INSTRUMENT, new InstrumentComponent(randomElementOf.get()));
        }
        return stack;
    }
    
    public static Builder<?> setInstrumentOptions(final TagKey<Instrument> instrumentOptions) {
        return LootItemConditionalFunction.simpleBuilder(list -> new SetInstrumentFunction(list, instrumentOptions));
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> LootItemConditionalFunction.commonFields((RecordCodecBuilder.Instance<LootItemConditionalFunction>)instance).and((App<RecordCodecBuilder.Mu<LootItemConditionalFunction>, TagKey<Object>>)TagKey.hashedCodec((ResourceKey<? extends Registry<Object>>)Registries.INSTRUMENT).fieldOf("options").forGetter(setInstrumentFunction -> setInstrumentFunction.options)).apply(instance, SetInstrumentFunction::new));
    }
}
