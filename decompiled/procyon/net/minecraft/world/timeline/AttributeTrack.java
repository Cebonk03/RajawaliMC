// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.timeline;

import com.mojang.serialization.DataResult;
import java.util.function.LongSupplier;
import java.util.Optional;
import com.mojang.serialization.MapCodec;
import java.util.function.Function;
import net.minecraft.util.Util;
import com.mojang.serialization.Codec;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.util.KeyframeTrack;
import net.minecraft.world.attribute.modifier.AttributeModifier;

record AttributeTrack<Value, Argument>(AttributeModifier<Value, Argument> modifier, KeyframeTrack<Argument> argumentTrack) {
    public static <Value> Codec<AttributeTrack<Value, ?>> createCodec(final EnvironmentAttribute<Value> attribute) {
        final MapCodec<AttributeModifier<Value, ?>> mapCodec = attribute.type().modifierCodec().optionalFieldOf("modifier", (AttributeModifier<Value, ?>)AttributeModifier.override());
        return mapCodec.dispatch((Function<? super AttributeTrack<Value, ?>, ? extends AttributeModifier<Value, ?>>)AttributeTrack::modifier, (Function<? super AttributeModifier<Value, ?>, ? extends MapCodec<? extends AttributeTrack<Value, ?>>>)Util.memoize(attributeModifier -> createCodecWithModifier(attribute, (AttributeModifier<Object, Object>)attributeModifier)));
    }
    
    private static <Value, Argument> MapCodec<AttributeTrack<Value, Argument>> createCodecWithModifier(final EnvironmentAttribute<Value> attribute, final AttributeModifier<Value, Argument> modifier) {
        return KeyframeTrack.mapCodec(modifier.argumentCodec(attribute)).xmap(keyframeTrack -> new AttributeTrack(modifier, keyframeTrack), (Function<? super AttributeTrack<Value, Argument>, ? extends KeyframeTrack<Argument>>)AttributeTrack::argumentTrack);
    }
    
    public AttributeTrackSampler<Value, Argument> bakeSampler(final EnvironmentAttribute<Value> attribute, final Optional<Integer> periodTicks, final LongSupplier dayTimeGetter) {
        return new AttributeTrackSampler<Value, Argument>(periodTicks, this.modifier, this.argumentTrack, this.modifier.argumentKeyframeLerp(attribute), dayTimeGetter);
    }
    
    public static DataResult<AttributeTrack<?, ?>> validatePeriod(final AttributeTrack<?, ?> track, final int periodTicks) {
        return KeyframeTrack.validatePeriod(track.argumentTrack(), periodTicks).map(keyframeTrack -> track);
    }
}
