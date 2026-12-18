// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import com.google.common.collect.ImmutableMap;
import java.util.function.Function;
import java.util.Iterator;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import com.mojang.serialization.Codec;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.core.Holder;
import java.util.Map;

record MobEffectsPredicate(Map<Holder<MobEffect>, MobEffectInstancePredicate> effectMap) {
    public static final Codec<MobEffectsPredicate> CODEC;
    
    public boolean matches(final Entity entity) {
        if (entity instanceof final LivingEntity livingEntity) {
            if (this.matches(livingEntity.getActiveEffectsMap())) {
                return true;
            }
        }
        return false;
    }
    
    public boolean matches(final LivingEntity entity) {
        return this.matches(entity.getActiveEffectsMap());
    }
    
    public boolean matches(final Map<Holder<MobEffect>, MobEffectInstance> effects) {
        for (final Map.Entry<Holder<MobEffect>, MobEffectInstancePredicate> entry : this.effectMap.entrySet()) {
            final MobEffectInstance mobEffectInstance = effects.get(entry.getKey());
            if (!entry.getValue().matches(mobEffectInstance)) {
                return false;
            }
        }
        return true;
    }
    
    static {
        CODEC = Codec.unboundedMap(MobEffect.CODEC, MobEffectInstancePredicate.CODEC).xmap((Function<? super Object, ? extends MobEffectsPredicate>)MobEffectsPredicate::new, (Function<? super MobEffectsPredicate, ?>)MobEffectsPredicate::effectMap);
    }
    
    public static class Builder
    {
        private final ImmutableMap.Builder<Holder<MobEffect>, MobEffectInstancePredicate> effectMap;
        
        public Builder() {
            this.effectMap = ImmutableMap.builder();
        }
        
        public static Builder effects() {
            return new Builder();
        }
        
        public Builder and(final Holder<MobEffect> effect) {
            this.effectMap.put(effect, new MobEffectInstancePredicate());
            return this;
        }
        
        public Builder and(final Holder<MobEffect> effect, final MobEffectInstancePredicate predicate) {
            this.effectMap.put(effect, predicate);
            return this;
        }
        
        public Optional<MobEffectsPredicate> build() {
            return Optional.of(new MobEffectsPredicate(this.effectMap.build()));
        }
    }
    
    record MobEffectInstancePredicate(MinMaxBounds.Ints amplifier, MinMaxBounds.Ints duration, Optional<Boolean> ambient, Optional<Boolean> visible) {
        public static final Codec<MobEffectInstancePredicate> CODEC;
        
        public MobEffectInstancePredicate {
            this(MinMaxBounds.Ints.ANY, MinMaxBounds.Ints.ANY, Optional.empty(), Optional.empty());
        }
        
        public boolean matches(final MobEffectInstance effect) {
            return effect != null && this.amplifier.matches(effect.getAmplifier()) && this.duration.matches(effect.getDuration()) && (!this.ambient.isPresent() || this.ambient.get() == effect.isAmbient()) && (!this.visible.isPresent() || this.visible.get() == effect.isVisible());
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(MinMaxBounds.Ints.CODEC.optionalFieldOf("amplifier", MinMaxBounds.Ints.ANY).forGetter(MobEffectInstancePredicate::amplifier), MinMaxBounds.Ints.CODEC.optionalFieldOf("duration", MinMaxBounds.Ints.ANY).forGetter(MobEffectInstancePredicate::duration), Codec.BOOL.optionalFieldOf("ambient").forGetter(MobEffectInstancePredicate::ambient), Codec.BOOL.optionalFieldOf("visible").forGetter(MobEffectInstancePredicate::visible)).apply(instance, MobEffectInstancePredicate::new));
        }
    }
}
