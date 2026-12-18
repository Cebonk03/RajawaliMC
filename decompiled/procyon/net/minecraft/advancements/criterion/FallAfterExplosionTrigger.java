// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import java.util.Optional;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerPlayer;
import com.mojang.serialization.Codec;

public class FallAfterExplosionTrigger extends SimpleCriterionTrigger<TriggerInstance>
{
    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }
    
    public void trigger(final ServerPlayer player, final Vec3 pos, final Entity entity) {
        final Vec3 vec3 = player.position();
        final LootContext lootContext = (entity != null) ? EntityPredicate.createContext(player, entity) : null;
        this.trigger(player, triggerInstance -> triggerInstance.matches(player.level(), pos, vec3, lootContext));
    }
    
    record TriggerInstance(Optional<ContextAwarePredicate> player, Optional<LocationPredicate> startPosition, Optional<DistancePredicate> distance, Optional<ContextAwarePredicate> cause) implements SimpleInstance {
        public static final Codec<TriggerInstance> CODEC;
        
        public static Criterion<TriggerInstance> fallAfterExplosion(final DistancePredicate distance, final EntityPredicate.Builder cause) {
            return CriteriaTriggers.FALL_AFTER_EXPLOSION.createCriterion(new TriggerInstance(Optional.empty(), Optional.empty(), Optional.of(distance), Optional.of(EntityPredicate.wrap(cause))));
        }
        
        @Override
        public void validate(final CriterionValidator validator) {
            super.validate(validator);
            validator.validateEntity(this.cause(), "cause");
        }
        
        public boolean matches(final ServerLevel level, final Vec3 startPosition, final Vec3 endPosition, final LootContext context) {
            return (!this.startPosition.isPresent() || this.startPosition.get().matches(level, startPosition.x, startPosition.y, startPosition.z)) && (!this.distance.isPresent() || this.distance.get().matches(startPosition.x, startPosition.y, startPosition.z, endPosition.x, endPosition.y, endPosition.z)) && (!this.cause.isPresent() || (context != null && this.cause.get().matches(context)));
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player), LocationPredicate.CODEC.optionalFieldOf("start_position").forGetter(TriggerInstance::startPosition), DistancePredicate.CODEC.optionalFieldOf("distance").forGetter(TriggerInstance::distance), EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("cause").forGetter(TriggerInstance::cause)).apply(instance, TriggerInstance::new));
        }
    }
}
