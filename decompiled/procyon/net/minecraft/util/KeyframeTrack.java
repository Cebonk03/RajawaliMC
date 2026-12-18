// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import com.google.common.collect.ImmutableList;
import net.minecraft.world.attribute.LerpFunction;
import java.util.Optional;
import java.util.Iterator;
import com.google.common.collect.Comparators;
import java.util.Comparator;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.Codec;
import java.util.List;

record KeyframeTrack<T>(List<Keyframe<T>> keyframes, EasingType easingType) {
    public KeyframeTrack {
        if (keyframes.isEmpty()) {
            throw new IllegalArgumentException("Track has no keyframes");
        }
    }
    
    public static <T> MapCodec<KeyframeTrack<T>> mapCodec(final Codec<T> valueCodec) {
        final Codec<List<Keyframe<T>>> codec = Keyframe.codec(valueCodec).listOf().validate(KeyframeTrack::validateKeyframes);
        return RecordCodecBuilder.mapCodec(instance -> instance.group(codec.fieldOf("keyframes").forGetter(KeyframeTrack::keyframes), EasingType.CODEC.optionalFieldOf("ease", EasingType.LINEAR).forGetter(KeyframeTrack::easingType)).apply(instance, KeyframeTrack::new));
    }
    
    static <T> DataResult<List<Keyframe<T>>> validateKeyframes(final List<Keyframe<T>> keyframes) {
        if (keyframes.isEmpty()) {
            return DataResult.error(() -> "Keyframes must not be empty");
        }
        if (!Comparators.isInOrder(keyframes, Comparator.comparingInt(Keyframe::ticks))) {
            return DataResult.error(() -> "Keyframes must be ordered by ticks field");
        }
        if (keyframes.size() > 1) {
            int i = 0;
            int ticks = keyframes.getLast().ticks();
            for (final Keyframe<T> keyframe : keyframes) {
                if (keyframe.ticks() == ticks) {
                    if (++i > 2) {
                        return DataResult.error(() -> "More than 2 keyframes on same tick: " + keyframe.ticks());
                    }
                }
                else {
                    i = 0;
                }
                ticks = keyframe.ticks();
            }
        }
        return DataResult.success(keyframes);
    }
    
    public static DataResult<KeyframeTrack<?>> validatePeriod(final KeyframeTrack<?> track, final int periodTicks) {
        for (final Keyframe<?> keyframe : track.keyframes()) {
            final int ticks = keyframe.ticks();
            if (ticks < 0 || ticks > periodTicks) {
                return DataResult.error(() -> "Keyframe at tick " + keyframe.ticks() + " must be in range [0; " + periodTicks);
            }
        }
        return DataResult.success(track);
    }
    
    public KeyframeTrackSampler<T> bakeSampler(final Optional<Integer> periodTicks, final LerpFunction<T> lerp) {
        return new KeyframeTrackSampler<T>(this, periodTicks, lerp);
    }
    
    public static class Builder<T>
    {
        private final ImmutableList.Builder<Keyframe<T>> keyframes;
        private EasingType easing;
        
        public Builder() {
            this.keyframes = ImmutableList.builder();
            this.easing = EasingType.LINEAR;
        }
        
        public Builder<T> addKeyframe(final int ticks, final T value) {
            this.keyframes.add(new Keyframe<T>(ticks, value));
            return this;
        }
        
        public Builder<T> setEasing(final EasingType easing) {
            this.easing = easing;
            return this;
        }
        
        public KeyframeTrack<T> build() {
            final List<Keyframe<T>> list = KeyframeTrack.validateKeyframes(this.keyframes.build()).getOrThrow();
            return new KeyframeTrack<T>(list, this.easing);
        }
    }
}
