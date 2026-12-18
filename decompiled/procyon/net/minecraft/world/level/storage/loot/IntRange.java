// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Function;
import com.mojang.datafixers.util.Either;
import java.util.Objects;
import java.util.OptionalInt;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.util.Mth;
import java.util.Optional;
import com.google.common.collect.ImmutableSet;
import net.minecraft.util.context.ContextKey;
import java.util.Set;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import com.mojang.serialization.Codec;

public class IntRange
{
    private static final Codec<IntRange> RECORD_CODEC;
    public static final Codec<IntRange> CODEC;
    private final NumberProvider min;
    private final NumberProvider max;
    private final IntLimiter limiter;
    private final IntChecker predicate;
    
    public Set<ContextKey<?>> getReferencedContextParams() {
        final ImmutableSet.Builder<ContextKey<?>> builder = ImmutableSet.builder();
        if (this.min != null) {
            builder.addAll(this.min.getReferencedContextParams());
        }
        if (this.max != null) {
            builder.addAll(this.max.getReferencedContextParams());
        }
        return builder.build();
    }
    
    private IntRange(final Optional<NumberProvider> min, final Optional<NumberProvider> max) {
        this(min.orElse(null), max.orElse(null));
    }
    
    private IntRange(final NumberProvider min, final NumberProvider max) {
        this.min = min;
        this.max = max;
        if (min == null) {
            if (max == null) {
                this.limiter = ((lootContext, value) -> value);
                this.predicate = ((lootContext, value) -> true);
            }
            else {
                this.limiter = ((lootContext, value) -> Math.min(max.getInt(lootContext), value));
                this.predicate = ((lootContext, value) -> value <= max.getInt(lootContext));
            }
        }
        else if (max == null) {
            this.limiter = ((lootContext, value) -> Math.max(min.getInt(lootContext), value));
            this.predicate = ((lootContext, value) -> value >= min.getInt(lootContext));
        }
        else {
            this.limiter = ((lootContext, value) -> Mth.clamp(value, min.getInt(lootContext), max.getInt(lootContext)));
            this.predicate = ((lootContext, value) -> value >= min.getInt(lootContext) && value <= max.getInt(lootContext));
        }
    }
    
    public static IntRange exact(final int exactValue) {
        final ConstantValue constantValue = ConstantValue.exactly((float)exactValue);
        return new IntRange((Optional<NumberProvider>)Optional.of(constantValue), (Optional<NumberProvider>)Optional.of(constantValue));
    }
    
    public static IntRange range(final int min, final int max) {
        return new IntRange((Optional<NumberProvider>)Optional.of(ConstantValue.exactly((float)min)), (Optional<NumberProvider>)Optional.of(ConstantValue.exactly((float)max)));
    }
    
    public static IntRange lowerBound(final int min) {
        return new IntRange((Optional<NumberProvider>)Optional.of(ConstantValue.exactly((float)min)), Optional.empty());
    }
    
    public static IntRange upperBound(final int max) {
        return new IntRange(Optional.empty(), (Optional<NumberProvider>)Optional.of(ConstantValue.exactly((float)max)));
    }
    
    public int clamp(final LootContext lootContext, final int value) {
        return this.limiter.apply(lootContext, value);
    }
    
    public boolean test(final LootContext lootContext, final int value) {
        return this.predicate.test(lootContext, value);
    }
    
    private OptionalInt unpackExact() {
        if (Objects.equals(this.min, this.max)) {
            final NumberProvider min = this.min;
            if (min instanceof final ConstantValue constantValue) {
                if (Math.floor(constantValue.value()) == constantValue.value()) {
                    return OptionalInt.of((int)constantValue.value());
                }
            }
        }
        return OptionalInt.empty();
    }
    
    static {
        RECORD_CODEC = RecordCodecBuilder.create(instance -> instance.group(NumberProviders.CODEC.optionalFieldOf("min").forGetter(intRange -> Optional.ofNullable(intRange.min)), NumberProviders.CODEC.optionalFieldOf("max").forGetter(intRange -> Optional.ofNullable(intRange.max))).apply(instance, IntRange::new));
        CODEC = Codec.either(Codec.INT, IntRange.RECORD_CODEC).xmap(either -> either.map(IntRange::exact, Function.identity()), intRange -> {
            final OptionalInt optionalInt = intRange.unpackExact();
            return optionalInt.isPresent() ? Either.left(optionalInt.getAsInt()) : Either.right(intRange);
        });
    }
    
    @FunctionalInterface
    interface IntLimiter
    {
        int apply(final LootContext p0, final int p1);
    }
    
    @FunctionalInterface
    interface IntChecker
    {
        boolean test(final LootContext p0, final int p1);
    }
}
