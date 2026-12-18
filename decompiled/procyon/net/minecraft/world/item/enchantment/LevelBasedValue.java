// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.enchantment;

import java.util.function.BiFunction;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.DataResult;
import net.minecraft.util.Mth;
import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.datafixers.kinds.App;
import com.mojang.datafixers.util.Either;
import java.util.List;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import com.mojang.serialization.Codec;

public interface LevelBasedValue
{
    public static final Codec<LevelBasedValue> DISPATCH_CODEC = BuiltInRegistries.ENCHANTMENT_LEVEL_BASED_VALUE_TYPE.byNameCodec().dispatch((Function<? super LevelBasedValue, ? extends MapCodec<? extends LevelBasedValue>>)LevelBasedValue::codec, mapCodec -> mapCodec);
    public static final Codec<LevelBasedValue> CODEC = Codec.either(Constant.CODEC, LevelBasedValue.DISPATCH_CODEC).xmap(either -> either.map(constant -> constant, levelBasedValue -> levelBasedValue), levelBasedValue -> {
        App<Either.Mu<R>, L> app;
        if (levelBasedValue instanceof final Constant constant2) {
            app = (App<Either.Mu<R>, L>)Either.left(constant2);
        }
        else {
            app = (App<Either.Mu<R>, L>)Either.right(levelBasedValue);
        }
        return app;
    });
    
    default MapCodec<? extends LevelBasedValue> bootstrap(final Registry<MapCodec<? extends LevelBasedValue>> registry) {
        Registry.register(registry, "clamped", Clamped.CODEC);
        Registry.register(registry, "fraction", Fraction.CODEC);
        Registry.register(registry, "levels_squared", LevelsSquared.CODEC);
        Registry.register(registry, "linear", Linear.CODEC);
        Registry.register(registry, "exponent", Exponent.CODEC);
        return Registry.register(registry, "lookup", Lookup.CODEC);
    }
    
    default Constant constant(final float value) {
        return new Constant(value);
    }
    
    default Linear perLevel(final float base, final float perLevelAfterFirst) {
        return new Linear(base, perLevelAfterFirst);
    }
    
    default Linear perLevel(final float perLevel) {
        return perLevel(perLevel, perLevel);
    }
    
    default Lookup lookup(final List<Float> values, final LevelBasedValue fallback) {
        return new Lookup(values, fallback);
    }
    
    float calculate(final int p0);
    
    MapCodec<? extends LevelBasedValue> codec();
    
    record Clamped(LevelBasedValue value, float min, float max) implements LevelBasedValue {
        public static final MapCodec<Clamped> CODEC;
        
        @Override
        public float calculate(final int level) {
            return Mth.clamp(this.value.calculate(level), this.min, this.max);
        }
        
        @Override
        public MapCodec<Clamped> codec() {
            return Clamped.CODEC;
        }
        
        static {
            CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(LevelBasedValue.CODEC.fieldOf("value").forGetter(Clamped::value), Codec.FLOAT.fieldOf("min").forGetter(Clamped::min), Codec.FLOAT.fieldOf("max").forGetter(Clamped::max)).apply(instance, Clamped::new)).validate(value -> (value.max <= value.min) ? DataResult.error(() -> "Max must be larger than min, min: " + value.min + ", max: " + value.max) : DataResult.success(value));
        }
    }
    
    record Constant(float value) implements LevelBasedValue {
        public static final Codec<Constant> CODEC;
        public static final MapCodec<Constant> TYPED_CODEC;
        
        @Override
        public float calculate(final int level) {
            return this.value;
        }
        
        @Override
        public MapCodec<Constant> codec() {
            return Constant.TYPED_CODEC;
        }
        
        static {
            CODEC = Codec.FLOAT.xmap((Function<? super Object, ? extends Constant>)Constant::new, (Function<? super Constant, ?>)Constant::value);
            TYPED_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.FLOAT.fieldOf("value").forGetter(Constant::value)).apply(instance, Constant::new));
        }
    }
    
    record Exponent(LevelBasedValue base, LevelBasedValue power) implements LevelBasedValue {
        public static final MapCodec<Exponent> CODEC;
        
        @Override
        public float calculate(final int level) {
            return (float)Math.pow(this.base.calculate(level), this.power.calculate(level));
        }
        
        @Override
        public MapCodec<Exponent> codec() {
            return Exponent.CODEC;
        }
        
        static {
            CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(LevelBasedValue.CODEC.fieldOf("base").forGetter(Exponent::base), LevelBasedValue.CODEC.fieldOf("power").forGetter(Exponent::power)).apply(instance, Exponent::new));
        }
    }
    
    record Fraction(LevelBasedValue numerator, LevelBasedValue denominator) implements LevelBasedValue {
        public static final MapCodec<Fraction> CODEC;
        
        @Override
        public float calculate(final int level) {
            final float f = this.denominator.calculate(level);
            return (f == 0.0f) ? 0.0f : (this.numerator.calculate(level) / f);
        }
        
        @Override
        public MapCodec<Fraction> codec() {
            return Fraction.CODEC;
        }
        
        static {
            CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(LevelBasedValue.CODEC.fieldOf("numerator").forGetter(Fraction::numerator), LevelBasedValue.CODEC.fieldOf("denominator").forGetter(Fraction::denominator)).apply(instance, Fraction::new));
        }
    }
    
    record LevelsSquared(float added) implements LevelBasedValue {
        public static final MapCodec<LevelsSquared> CODEC;
        
        @Override
        public float calculate(final int level) {
            return Mth.square(level) + this.added;
        }
        
        @Override
        public MapCodec<LevelsSquared> codec() {
            return LevelsSquared.CODEC;
        }
        
        static {
            CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.FLOAT.fieldOf("added").forGetter(LevelsSquared::added)).apply(instance, LevelsSquared::new));
        }
    }
    
    record Linear(float base, float perLevelAboveFirst) implements LevelBasedValue {
        public static final MapCodec<Linear> CODEC;
        
        @Override
        public float calculate(final int level) {
            return this.base + this.perLevelAboveFirst * (level - 1);
        }
        
        @Override
        public MapCodec<Linear> codec() {
            return Linear.CODEC;
        }
        
        static {
            CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.FLOAT.fieldOf("base").forGetter(Linear::base), Codec.FLOAT.fieldOf("per_level_above_first").forGetter(Linear::perLevelAboveFirst)).apply(instance, Linear::new));
        }
    }
    
    record Lookup(List<Float> values, LevelBasedValue fallback) implements LevelBasedValue {
        public static final MapCodec<Lookup> CODEC;
        
        @Override
        public float calculate(final int level) {
            return (level <= this.values.size()) ? this.values.get(level - 1) : this.fallback.calculate(level);
        }
        
        @Override
        public MapCodec<Lookup> codec() {
            return Lookup.CODEC;
        }
        
        static {
            CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.FLOAT.listOf().fieldOf("values").forGetter(Lookup::values), LevelBasedValue.CODEC.fieldOf("fallback").forGetter(Lookup::fallback)).apply(instance, Lookup::new));
        }
    }
}
