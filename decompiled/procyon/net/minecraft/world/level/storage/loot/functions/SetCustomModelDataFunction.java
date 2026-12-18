// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.functions;

import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.Products;
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.item.ItemStack;
import java.util.function.Function;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.util.context.ContextKey;
import java.util.Set;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.List;
import java.util.Optional;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import com.mojang.serialization.Codec;

public class SetCustomModelDataFunction extends LootItemConditionalFunction
{
    private static final Codec<NumberProvider> COLOR_PROVIDER_CODEC;
    public static final MapCodec<SetCustomModelDataFunction> CODEC;
    private final Optional<ListOperation.StandAlone<NumberProvider>> floats;
    private final Optional<ListOperation.StandAlone<Boolean>> flags;
    private final Optional<ListOperation.StandAlone<String>> strings;
    private final Optional<ListOperation.StandAlone<NumberProvider>> colors;
    
    public SetCustomModelDataFunction(final List<LootItemCondition> predicates, final Optional<ListOperation.StandAlone<NumberProvider>> floats, final Optional<ListOperation.StandAlone<Boolean>> flags, final Optional<ListOperation.StandAlone<String>> strings, final Optional<ListOperation.StandAlone<NumberProvider>> colors) {
        super(predicates);
        this.floats = floats;
        this.flags = flags;
        this.strings = strings;
        this.colors = colors;
    }
    
    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return Stream.concat((Stream<?>)this.floats.stream(), (Stream<?>)this.colors.stream()).flatMap(standAlone -> standAlone.value().stream()).flatMap(numberProvider -> numberProvider.getReferencedContextParams().stream()).collect((Collector<? super Object, ?, Set<ContextKey<?>>>)Collectors.toSet());
    }
    
    @Override
    public LootItemFunctionType<SetCustomModelDataFunction> getType() {
        return LootItemFunctions.SET_CUSTOM_MODEL_DATA;
    }
    
    private static <T> List<T> apply(final Optional<ListOperation.StandAlone<T>> value, final List<T> list) {
        return value.map(standAlone -> standAlone.apply(list)).orElse(list);
    }
    
    private static <T, E> List<E> apply(final Optional<ListOperation.StandAlone<T>> value, final List<E> list, final Function<T, E> converter) {
        return value.map(standAlone -> {
            final List<Object> list2 = standAlone.value().stream().map(converter).toList();
            return standAlone.operation().apply(list, list2);
        }).orElse(list);
    }
    
    public ItemStack run(final ItemStack stack, final LootContext context) {
        final CustomModelData customModelData = stack.getOrDefault(DataComponents.CUSTOM_MODEL_DATA, CustomModelData.EMPTY);
        stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(apply(this.floats, customModelData.floats(), numberProvider -> numberProvider.getFloat(context)), apply(this.flags, customModelData.flags()), apply(this.strings, customModelData.strings()), apply(this.colors, customModelData.colors(), numberProvider -> numberProvider.getInt(context))));
        return stack;
    }
    
    static {
        COLOR_PROVIDER_CODEC = Codec.withAlternative(NumberProviders.CODEC, ExtraCodecs.RGB_COLOR_CODEC, f -> new ConstantValue(f));
        CODEC = RecordCodecBuilder.mapCodec(instance -> LootItemConditionalFunction.commonFields((RecordCodecBuilder.Instance<LootItemConditionalFunction>)instance).and((Products.P4<RecordCodecBuilder.Mu<LootItemConditionalFunction>, Optional, Optional, Optional, Optional>)instance.group(ListOperation.StandAlone.codec(NumberProviders.CODEC, Integer.MAX_VALUE).optionalFieldOf("floats").forGetter(setCustomModelDataFunction -> setCustomModelDataFunction.floats), ListOperation.StandAlone.codec(Codec.BOOL, Integer.MAX_VALUE).optionalFieldOf("flags").forGetter(setCustomModelDataFunction -> setCustomModelDataFunction.flags), ListOperation.StandAlone.codec(Codec.STRING, Integer.MAX_VALUE).optionalFieldOf("strings").forGetter(setCustomModelDataFunction -> setCustomModelDataFunction.strings), ListOperation.StandAlone.codec(SetCustomModelDataFunction.COLOR_PROVIDER_CODEC, Integer.MAX_VALUE).optionalFieldOf("colors").forGetter(setCustomModelDataFunction -> setCustomModelDataFunction.colors))).apply(instance, SetCustomModelDataFunction::new));
    }
}
