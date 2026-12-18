// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.predicates;

import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.util.context.ContextKey;
import java.util.Set;
import com.mojang.serialization.MapCodec;
import net.minecraft.advancements.criterion.DamageSourcePredicate;
import java.util.Optional;

record DamageSourceCondition(Optional<DamageSourcePredicate> predicate) implements LootItemCondition {
    public static final MapCodec<DamageSourceCondition> CODEC;
    
    @Override
    public LootItemConditionType getType() {
        return LootItemConditions.DAMAGE_SOURCE_PROPERTIES;
    }
    
    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return (Set<ContextKey<?>>)Set.of(LootContextParams.ORIGIN, (ContextKey<Vec3>)LootContextParams.DAMAGE_SOURCE);
    }
    
    @Override
    public boolean test(final LootContext context) {
        final DamageSource damageSource = context.getOptionalParameter(LootContextParams.DAMAGE_SOURCE);
        final Vec3 vec3 = context.getOptionalParameter(LootContextParams.ORIGIN);
        return vec3 != null && damageSource != null && (this.predicate.isEmpty() || this.predicate.get().matches(context.getLevel(), vec3, damageSource));
    }
    
    public static Builder hasDamageSource(final DamageSourcePredicate.Builder builder) {
        return () -> new DamageSourceCondition(Optional.of(builder.build()));
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(DamageSourcePredicate.CODEC.optionalFieldOf("predicate").forGetter(DamageSourceCondition::predicate)).apply(instance, DamageSourceCondition::new));
    }
}
