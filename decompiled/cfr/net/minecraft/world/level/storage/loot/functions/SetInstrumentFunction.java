/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Instrument;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.InstrumentComponent;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctions;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class SetInstrumentFunction
extends LootItemConditionalFunction {
    public static final MapCodec<SetInstrumentFunction> CODEC = RecordCodecBuilder.mapCodec(instance -> SetInstrumentFunction.commonFields(instance).and(((MapCodec)TagKey.hashedCodec(Registries.INSTRUMENT).fieldOf("options")).forGetter(setInstrumentFunction -> setInstrumentFunction.options)).apply((Applicative<SetInstrumentFunction, ?>)instance, SetInstrumentFunction::new));
    private final TagKey<Instrument> options;
    private static transient /* synthetic */ String IrgzkNceEu = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SetInstrumentFunction(List<LootItemCondition> predicates, TagKey<Instrument> options) {
        super(predicates);
        this.options = options;
    }

    public LootItemFunctionType<SetInstrumentFunction> getType() {
        return LootItemFunctions.SET_INSTRUMENT;
    }

    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        HolderLookup.RegistryLookup registry = context.getLevel().registryAccess().lookupOrThrow(Registries.INSTRUMENT);
        Optional<Holder<Instrument>> randomElementOf = registry.getRandomElementOf(this.options, context.getRandom());
        if (randomElementOf.isPresent()) {
            stack.set(DataComponents.INSTRUMENT, new InstrumentComponent(randomElementOf.get()));
        }
        return stack;
    }

    public static LootItemConditionalFunction.Builder<?> setInstrumentOptions(TagKey<Instrument> instrumentOptions) {
        return SetInstrumentFunction.simpleBuilder(list -> new SetInstrumentFunction((List<LootItemCondition>)list, instrumentOptions));
    }
}

