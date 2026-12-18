// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.predicates;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.util.context.ContextKey;
import java.util.Set;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.advancements.criterion.EntityPredicate;
import java.util.Optional;

record LootItemEntityPropertyCondition(Optional<EntityPredicate> predicate, LootContext.EntityTarget entityTarget) implements LootItemCondition {
    public static final MapCodec<LootItemEntityPropertyCondition> CODEC;
    
    @Override
    public LootItemConditionType getType() {
        return LootItemConditions.ENTITY_PROPERTIES;
    }
    
    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return (Set<ContextKey<?>>)Set.of(LootContextParams.ORIGIN, (ContextKey<Vec3>)this.entityTarget.contextParam());
    }
    
    @Override
    public boolean test(final LootContext context) {
        final Entity entity = context.getOptionalParameter(this.entityTarget.contextParam());
        final Vec3 vec3 = context.getOptionalParameter(LootContextParams.ORIGIN);
        return this.predicate.isEmpty() || this.predicate.get().matches(context.getLevel(), vec3, entity);
    }
    
    public static Builder entityPresent(final LootContext.EntityTarget target) {
        return hasProperties(target, EntityPredicate.Builder.entity());
    }
    
    public static Builder hasProperties(final LootContext.EntityTarget target, final EntityPredicate.Builder predicateBuilder) {
        return () -> new LootItemEntityPropertyCondition(Optional.of(predicateBuilder.build()), target);
    }
    
    public static Builder hasProperties(final LootContext.EntityTarget target, final EntityPredicate entityPredicate) {
        return () -> new LootItemEntityPropertyCondition(Optional.of(entityPredicate), target);
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(EntityPredicate.CODEC.optionalFieldOf("predicate").forGetter(LootItemEntityPropertyCondition::predicate), LootContext.EntityTarget.CODEC.fieldOf("entity").forGetter(LootItemEntityPropertyCondition::entityTarget)).apply(instance, LootItemEntityPropertyCondition::new));
    }
}
