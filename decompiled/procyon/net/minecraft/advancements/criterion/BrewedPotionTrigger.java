// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import java.util.Optional;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import com.mojang.serialization.Codec;

public class BrewedPotionTrigger extends SimpleCriterionTrigger<TriggerInstance>
{
    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }
    
    public void trigger(final ServerPlayer player, final Holder<Potion> potion) {
        this.trigger(player, trigger -> trigger.matches(potion));
    }
    
    record TriggerInstance(Optional<ContextAwarePredicate> player, Optional<Holder<Potion>> potion) implements SimpleInstance {
        public static final Codec<TriggerInstance> CODEC;
        
        public static Criterion<TriggerInstance> brewedPotion() {
            return CriteriaTriggers.BREWED_POTION.createCriterion(new TriggerInstance(Optional.empty(), Optional.empty()));
        }
        
        public boolean matches(final Holder<Potion> potion) {
            return !this.potion.isPresent() || this.potion.get().equals(potion);
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player), Potion.CODEC.optionalFieldOf("potion").forGetter(TriggerInstance::potion)).apply(instance, TriggerInstance::new));
        }
    }
}
