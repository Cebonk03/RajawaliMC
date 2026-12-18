// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import com.mojang.serialization.Codec;

public class UsedEnderEyeTrigger extends SimpleCriterionTrigger<TriggerInstance>
{
    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }
    
    public void trigger(final ServerPlayer player, final BlockPos pos) {
        final double d = player.getX() - pos.getX();
        final double d2 = player.getZ() - pos.getZ();
        final double d3 = d * d + d2 * d2;
        this.trigger(player, instance -> instance.matches(d2));
    }
    
    record TriggerInstance(Optional<ContextAwarePredicate> player, MinMaxBounds.Doubles distance) implements SimpleInstance {
        public static final Codec<TriggerInstance> CODEC;
        
        public boolean matches(final double distanceSq) {
            return this.distance.matchesSqr(distanceSq);
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player), MinMaxBounds.Doubles.CODEC.optionalFieldOf("distance", MinMaxBounds.Doubles.ANY).forGetter(TriggerInstance::distance)).apply(instance, TriggerInstance::new));
        }
    }
}
