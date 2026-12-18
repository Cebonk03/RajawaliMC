// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.predicates;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.util.context.ContextKey;
import java.util.Set;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.storage.loot.IntRange;
import java.util.Optional;

record TimeCheck(Optional<Long> period, IntRange value) implements LootItemCondition {
    public static final MapCodec<TimeCheck> CODEC;
    
    @Override
    public LootItemConditionType getType() {
        return LootItemConditions.TIME_CHECK;
    }
    
    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return this.value.getReferencedContextParams();
    }
    
    @Override
    public boolean test(final LootContext context) {
        final ServerLevel level = context.getLevel();
        long dayTime = level.getDayTime();
        if (this.period.isPresent()) {
            dayTime %= this.period.get();
        }
        return this.value.test(context, (int)dayTime);
    }
    
    public static Builder time(final IntRange timeRange) {
        return new Builder(timeRange);
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.LONG.optionalFieldOf("period").forGetter(TimeCheck::period), IntRange.CODEC.fieldOf("value").forGetter(TimeCheck::value)).apply(instance, TimeCheck::new));
    }
    
    public static class Builder implements LootItemCondition.Builder
    {
        private Optional<Long> period;
        private final IntRange value;
        
        public Builder(final IntRange value) {
            this.period = Optional.empty();
            this.value = value;
        }
        
        public Builder setPeriod(final long period) {
            this.period = Optional.of(period);
            return this;
        }
        
        @Override
        public TimeCheck build() {
            return new TimeCheck(this.period, this.value);
        }
    }
}
