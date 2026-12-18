// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.functions;

import java.util.function.BiFunction;
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import com.google.common.collect.ImmutableList;
import java.util.Iterator;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import com.mojang.serialization.DataResult;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.SuspiciousStewEffects;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.util.Util;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.item.ItemStack;
import java.util.stream.Collector;
import com.google.common.collect.ImmutableSet;
import net.minecraft.util.context.ContextKey;
import java.util.Set;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import com.mojang.serialization.MapCodec;
import java.util.List;
import com.mojang.serialization.Codec;

public class SetStewEffectFunction extends LootItemConditionalFunction
{
    private static final Codec<List<EffectEntry>> EFFECTS_LIST;
    public static final MapCodec<SetStewEffectFunction> CODEC;
    private final List<EffectEntry> effects;
    
    SetStewEffectFunction(final List<LootItemCondition> predicates, final List<EffectEntry> effects) {
        super(predicates);
        this.effects = effects;
    }
    
    @Override
    public LootItemFunctionType<SetStewEffectFunction> getType() {
        return LootItemFunctions.SET_STEW_EFFECT;
    }
    
    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return this.effects.stream().flatMap(effectEntry -> effectEntry.duration().getReferencedContextParams().stream()).collect((Collector<? super Object, ?, Set<ContextKey<?>>>)ImmutableSet.toImmutableSet());
    }
    
    public ItemStack run(final ItemStack stack, final LootContext context) {
        if (stack.is(Items.SUSPICIOUS_STEW) && !this.effects.isEmpty()) {
            final EffectEntry effectEntry = Util.getRandom(this.effects, context.getRandom());
            final Holder<MobEffect> holder = effectEntry.effect();
            int _int = effectEntry.duration().getInt(context);
            if (!holder.value().isInstantenous()) {
                _int *= 20;
            }
            final SuspiciousStewEffects.Entry entry = new SuspiciousStewEffects.Entry(holder, _int);
            stack.update(DataComponents.SUSPICIOUS_STEW_EFFECTS, SuspiciousStewEffects.EMPTY, entry, SuspiciousStewEffects::withEffectAdded);
            return stack;
        }
        return stack;
    }
    
    public static Builder stewEffect() {
        return new Builder();
    }
    
    static {
        EFFECTS_LIST = EffectEntry.CODEC.listOf().validate(list -> {
            final ObjectOpenHashSet<Holder<MobEffect>> set = new ObjectOpenHashSet<Holder<MobEffect>>();
            list.iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final EffectEntry effectEntry = iterator.next();
                if (!set.add(effectEntry.effect())) {
                    return DataResult.error(() -> "Encountered duplicate mob effect: '" + String.valueOf(effectEntry.effect()));
                }
            }
            return (DataResult<Object>)DataResult.success(list);
        });
        CODEC = RecordCodecBuilder.mapCodec(instance -> LootItemConditionalFunction.commonFields((RecordCodecBuilder.Instance<LootItemConditionalFunction>)instance).and((App<RecordCodecBuilder.Mu<LootItemConditionalFunction>, List<EffectEntry>>)SetStewEffectFunction.EFFECTS_LIST.optionalFieldOf("effects", List.of()).forGetter(setStewEffectFunction -> setStewEffectFunction.effects)).apply(instance, SetStewEffectFunction::new));
    }
    
    public static class Builder extends LootItemConditionalFunction.Builder<Builder>
    {
        private final ImmutableList.Builder<EffectEntry> effects;
        
        public Builder() {
            this.effects = ImmutableList.builder();
        }
        
        @Override
        protected Builder getThis() {
            return this;
        }
        
        public Builder withEffect(final Holder<MobEffect> effect, final NumberProvider amplifier) {
            this.effects.add(new EffectEntry(effect, amplifier));
            return this;
        }
        
        @Override
        public LootItemFunction build() {
            return new SetStewEffectFunction(this.getConditions(), this.effects.build());
        }
    }
    
    record EffectEntry(Holder<MobEffect> effect, NumberProvider duration) {
        public static final Codec<EffectEntry> CODEC;
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(MobEffect.CODEC.fieldOf("type").forGetter(EffectEntry::effect), NumberProviders.CODEC.fieldOf("duration").forGetter(EffectEntry::duration)).apply(instance, EffectEntry::new));
        }
    }
}
