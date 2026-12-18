// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.Products;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Supplier;
import java.util.Objects;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.List;
import net.minecraft.world.item.component.FireworkExplosion;
import java.util.Optional;
import net.minecraft.world.item.component.Fireworks;
import com.mojang.serialization.MapCodec;

public class SetFireworksFunction extends LootItemConditionalFunction
{
    public static final MapCodec<SetFireworksFunction> CODEC;
    public static final Fireworks DEFAULT_VALUE;
    private final Optional<ListOperation.StandAlone<FireworkExplosion>> explosions;
    private final Optional<Integer> flightDuration;
    
    protected SetFireworksFunction(final List<LootItemCondition> predicates, final Optional<ListOperation.StandAlone<FireworkExplosion>> explosions, final Optional<Integer> flightDuration) {
        super(predicates);
        this.explosions = explosions;
        this.flightDuration = flightDuration;
    }
    
    @Override
    protected ItemStack run(final ItemStack stack, final LootContext context) {
        stack.update(DataComponents.FIREWORKS, SetFireworksFunction.DEFAULT_VALUE, this::apply);
        return stack;
    }
    
    private Fireworks apply(final Fireworks fireworks) {
        final Optional<Integer> flightDuration = this.flightDuration;
        Objects.requireNonNull(fireworks);
        return new Fireworks(flightDuration.orElseGet(fireworks::flightDuration), this.explosions.map(standAlone -> standAlone.apply(fireworks.explosions())).orElse(fireworks.explosions()));
    }
    
    @Override
    public LootItemFunctionType<SetFireworksFunction> getType() {
        return LootItemFunctions.SET_FIREWORKS;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> LootItemConditionalFunction.commonFields((RecordCodecBuilder.Instance<LootItemConditionalFunction>)instance).and((Products.P2<RecordCodecBuilder.Mu<LootItemConditionalFunction>, Optional, Optional>)instance.group(ListOperation.StandAlone.codec(FireworkExplosion.CODEC, 256).optionalFieldOf("explosions").forGetter(setFireworksFunction -> setFireworksFunction.explosions), ExtraCodecs.UNSIGNED_BYTE.optionalFieldOf("flight_duration").forGetter(setFireworksFunction -> setFireworksFunction.flightDuration))).apply(instance, SetFireworksFunction::new));
        DEFAULT_VALUE = new Fireworks(0, List.of());
    }
}
