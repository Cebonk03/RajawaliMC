// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.stream.Stream;
import java.util.function.Predicate;
import java.util.Objects;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import java.util.Optional;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.entity.Entity;
import java.util.List;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.server.level.ServerPlayer;
import com.mojang.serialization.Codec;

public class LightningStrikeTrigger extends SimpleCriterionTrigger<TriggerInstance>
{
    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }
    
    public void trigger(final ServerPlayer player, final LightningBolt lightning, final List<Entity> nearbyEntities) {
        final List<LootContext> list = nearbyEntities.stream().map(entity -> EntityPredicate.createContext(player, entity)).collect((Collector<? super Object, ?, List<LootContext>>)Collectors.toList());
        final LootContext lootContext = EntityPredicate.createContext(player, lightning);
        this.trigger(player, instance -> instance.matches(lootContext, list));
    }
    
    record TriggerInstance(Optional<ContextAwarePredicate> player, Optional<ContextAwarePredicate> lightning, Optional<ContextAwarePredicate> bystander) implements SimpleInstance {
        public static final Codec<TriggerInstance> CODEC;
        
        public static Criterion<TriggerInstance> lightningStrike(final Optional<EntityPredicate> lightning, final Optional<EntityPredicate> bystander) {
            return CriteriaTriggers.LIGHTNING_STRIKE.createCriterion(new TriggerInstance(Optional.empty(), EntityPredicate.wrap(lightning), EntityPredicate.wrap(bystander)));
        }
        
        public boolean matches(final LootContext playerContext, final List<LootContext> entityContexts) {
            if (!this.lightning.isPresent() || this.lightning.get().matches(playerContext)) {
                if (this.bystander.isPresent()) {
                    final Stream<Object> stream = entityContexts.stream();
                    final ContextAwarePredicate obj = this.bystander.get();
                    Objects.requireNonNull(obj);
                    if (stream.noneMatch((Predicate<? super Object>)obj::matches)) {
                        return false;
                    }
                }
                return true;
            }
            return false;
        }
        
        @Override
        public void validate(final CriterionValidator validator) {
            super.validate(validator);
            validator.validateEntity(this.lightning, "lightning");
            validator.validateEntity(this.bystander, "bystander");
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player), EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("lightning").forGetter(TriggerInstance::lightning), EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("bystander").forGetter(TriggerInstance::bystander)).apply(instance, TriggerInstance::new));
        }
    }
}
