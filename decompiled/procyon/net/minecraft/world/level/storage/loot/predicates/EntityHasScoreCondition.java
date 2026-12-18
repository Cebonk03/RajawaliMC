// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.predicates;

import com.google.common.collect.ImmutableMap;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ScoreHolder;
import java.util.Iterator;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.entity.Entity;
import java.util.stream.Collector;
import com.google.common.collect.ImmutableSet;
import java.util.stream.Stream;
import net.minecraft.util.context.ContextKey;
import java.util.Set;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.IntRange;
import java.util.Map;

record EntityHasScoreCondition(Map<String, IntRange> scores, LootContext.EntityTarget entityTarget) implements LootItemCondition {
    public static final MapCodec<EntityHasScoreCondition> CODEC;
    
    @Override
    public LootItemConditionType getType() {
        return LootItemConditions.ENTITY_SCORES;
    }
    
    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return Stream.concat((Stream<?>)Stream.of(this.entityTarget.contextParam()), this.scores.values().stream().flatMap(intRange -> intRange.getReferencedContextParams().stream())).collect((Collector<? super Object, ?, Set<ContextKey<?>>>)ImmutableSet.toImmutableSet());
    }
    
    @Override
    public boolean test(final LootContext context) {
        final Entity entity = context.getOptionalParameter(this.entityTarget.contextParam());
        if (entity == null) {
            return false;
        }
        final Scoreboard scoreboard = context.getLevel().getScoreboard();
        for (final Map.Entry<String, IntRange> entry : this.scores.entrySet()) {
            if (!this.hasScore(context, entity, scoreboard, entry.getKey(), entry.getValue())) {
                return false;
            }
        }
        return true;
    }
    
    protected boolean hasScore(final LootContext lootContext, final Entity targetEntity, final Scoreboard scoreboard, final String objectiveName, final IntRange scoreRange) {
        final Objective objective = scoreboard.getObjective(objectiveName);
        if (objective == null) {
            return false;
        }
        final ReadOnlyScoreInfo playerScoreInfo = scoreboard.getPlayerScoreInfo(targetEntity, objective);
        return playerScoreInfo != null && scoreRange.test(lootContext, playerScoreInfo.value());
    }
    
    public static Builder hasScores(final LootContext.EntityTarget entityTarget) {
        return new Builder(entityTarget);
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.unboundedMap(Codec.STRING, IntRange.CODEC).fieldOf("scores").forGetter(EntityHasScoreCondition::scores), LootContext.EntityTarget.CODEC.fieldOf("entity").forGetter(EntityHasScoreCondition::entityTarget)).apply(instance, EntityHasScoreCondition::new));
    }
    
    public static class Builder implements LootItemCondition.Builder
    {
        private final ImmutableMap.Builder<String, IntRange> scores;
        private final LootContext.EntityTarget entityTarget;
        
        public Builder(final LootContext.EntityTarget entityTarget) {
            this.scores = ImmutableMap.builder();
            this.entityTarget = entityTarget;
        }
        
        public Builder withScore(final String objectiveName, final IntRange scoreRange) {
            this.scores.put(objectiveName, scoreRange);
            return this;
        }
        
        @Override
        public LootItemCondition build() {
            return new EntityHasScoreCondition(this.scores.build(), this.entityTarget);
        }
    }
}
