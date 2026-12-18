// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import java.util.Optional;
import net.minecraft.world.level.Level;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import com.mojang.serialization.Codec;

public class ChangeDimensionTrigger extends SimpleCriterionTrigger<TriggerInstance>
{
    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }
    
    public void trigger(final ServerPlayer player, final ResourceKey<Level> fromLevel, final ResourceKey<Level> toLevel) {
        this.trigger(player, instance -> instance.matches(fromLevel, toLevel));
    }
    
    record TriggerInstance(Optional<ContextAwarePredicate> player, Optional<ResourceKey<Level>> from, Optional<ResourceKey<Level>> to) implements SimpleInstance {
        public static final Codec<TriggerInstance> CODEC;
        
        public static Criterion<TriggerInstance> changedDimension() {
            return CriteriaTriggers.CHANGED_DIMENSION.createCriterion(new TriggerInstance(Optional.empty(), Optional.empty(), Optional.empty()));
        }
        
        public static Criterion<TriggerInstance> changedDimension(final ResourceKey<Level> from, final ResourceKey<Level> to) {
            return CriteriaTriggers.CHANGED_DIMENSION.createCriterion(new TriggerInstance(Optional.empty(), Optional.of(from), Optional.of(to)));
        }
        
        public static Criterion<TriggerInstance> changedDimensionTo(final ResourceKey<Level> to) {
            return CriteriaTriggers.CHANGED_DIMENSION.createCriterion(new TriggerInstance(Optional.empty(), Optional.empty(), Optional.of(to)));
        }
        
        public static Criterion<TriggerInstance> changedDimensionFrom(final ResourceKey<Level> from) {
            return CriteriaTriggers.CHANGED_DIMENSION.createCriterion(new TriggerInstance(Optional.empty(), Optional.of(from), Optional.empty()));
        }
        
        public boolean matches(final ResourceKey<Level> fromLevel, final ResourceKey<Level> toLevel) {
            return (!this.from.isPresent() || this.from.get() == fromLevel) && (!this.to.isPresent() || this.to.get() == toLevel);
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player), ResourceKey.codec((ResourceKey<? extends Registry<Object>>)Registries.DIMENSION).optionalFieldOf("from").forGetter(TriggerInstance::from), ResourceKey.codec((ResourceKey<? extends Registry<Object>>)Registries.DIMENSION).optionalFieldOf("to").forGetter(TriggerInstance::to)).apply(instance, TriggerInstance::new));
        }
    }
}
