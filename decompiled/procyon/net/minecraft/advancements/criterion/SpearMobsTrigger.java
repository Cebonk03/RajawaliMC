// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import java.util.Optional;
import net.minecraft.server.level.ServerPlayer;
import com.mojang.serialization.Codec;

public class SpearMobsTrigger extends SimpleCriterionTrigger<TriggerInstance>
{
    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }
    
    public void trigger(final ServerPlayer player, final int count) {
        this.trigger(player, triggerInstance -> triggerInstance.matches(count));
    }
    
    record TriggerInstance(Optional<ContextAwarePredicate> player, Optional<Integer> count) implements SimpleInstance {
        public static final Codec<TriggerInstance> CODEC;
        
        public static Criterion<TriggerInstance> spearMobs(final int count) {
            return CriteriaTriggers.SPEAR_MOBS_TRIGGER.createCriterion(new TriggerInstance(Optional.empty(), Optional.of(count)));
        }
        
        public boolean matches(final int requiredCount) {
            return this.count.isEmpty() || requiredCount >= this.count.get();
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player), ExtraCodecs.POSITIVE_INT.optionalFieldOf("count").forGetter(TriggerInstance::count)).apply(instance, TriggerInstance::new));
        }
    }
}
