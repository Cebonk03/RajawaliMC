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
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.server.level.ServerPlayer;
import com.mojang.serialization.Codec;

public class EntityHurtPlayerTrigger extends SimpleCriterionTrigger<TriggerInstance>
{
    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }
    
    public void trigger(final ServerPlayer player, final DamageSource damageSource, final float dealtDamage, final float takenDamage, final boolean blocked) {
        this.trigger(player, instance -> instance.matches(player, damageSource, dealtDamage, takenDamage, blocked));
    }
    
    record TriggerInstance(Optional<ContextAwarePredicate> player, Optional<DamagePredicate> damage) implements SimpleInstance {
        public static final Codec<TriggerInstance> CODEC;
        
        public static Criterion<TriggerInstance> entityHurtPlayer() {
            return CriteriaTriggers.ENTITY_HURT_PLAYER.createCriterion(new TriggerInstance(Optional.empty(), Optional.empty()));
        }
        
        public static Criterion<TriggerInstance> entityHurtPlayer(final DamagePredicate damage) {
            return CriteriaTriggers.ENTITY_HURT_PLAYER.createCriterion(new TriggerInstance(Optional.empty(), Optional.of(damage)));
        }
        
        public static Criterion<TriggerInstance> entityHurtPlayer(final DamagePredicate.Builder damage) {
            return CriteriaTriggers.ENTITY_HURT_PLAYER.createCriterion(new TriggerInstance(Optional.empty(), Optional.of(damage.build())));
        }
        
        public boolean matches(final ServerPlayer player, final DamageSource damageSource, final float dealtDamage, final float takenDamage, final boolean blocked) {
            return !this.damage.isPresent() || this.damage.get().matches(player, damageSource, dealtDamage, takenDamage, blocked);
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player), DamagePredicate.CODEC.optionalFieldOf("damage").forGetter(TriggerInstance::damage)).apply(instance, TriggerInstance::new));
        }
    }
}
