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
import com.mojang.serialization.MapCodec;
import java.util.Optional;

record WeatherCheck(Optional<Boolean> isRaining, Optional<Boolean> isThundering) implements LootItemCondition {
    public static final MapCodec<WeatherCheck> CODEC;
    
    @Override
    public LootItemConditionType getType() {
        return LootItemConditions.WEATHER_CHECK;
    }
    
    @Override
    public boolean test(final LootContext context) {
        final ServerLevel level = context.getLevel();
        return (!this.isRaining.isPresent() || this.isRaining.get() == level.isRaining()) && (!this.isThundering.isPresent() || this.isThundering.get() == level.isThundering());
    }
    
    public static Builder weather() {
        return new Builder();
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.BOOL.optionalFieldOf("raining").forGetter(WeatherCheck::isRaining), Codec.BOOL.optionalFieldOf("thundering").forGetter(WeatherCheck::isThundering)).apply(instance, WeatherCheck::new));
    }
    
    public static class Builder implements LootItemCondition.Builder
    {
        private Optional<Boolean> isRaining;
        private Optional<Boolean> isThundering;
        
        public Builder() {
            this.isRaining = Optional.empty();
            this.isThundering = Optional.empty();
        }
        
        public Builder setRaining(final boolean isRaining) {
            this.isRaining = Optional.of(isRaining);
            return this;
        }
        
        public Builder setThundering(final boolean isThundering) {
            this.isThundering = Optional.of(isThundering);
            return this;
        }
        
        @Override
        public WeatherCheck build() {
            return new WeatherCheck(this.isRaining, this.isThundering);
        }
    }
}
