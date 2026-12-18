// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.timeline;

import net.minecraft.world.attribute.LerpFunction;
import net.minecraft.util.KeyframeTrack;
import java.util.Optional;
import java.util.function.LongSupplier;
import net.minecraft.util.KeyframeTrackSampler;
import net.minecraft.world.attribute.modifier.AttributeModifier;
import net.minecraft.world.attribute.EnvironmentAttributeLayer;

public class AttributeTrackSampler<Value, Argument> implements EnvironmentAttributeLayer.TimeBased<Value>
{
    private final AttributeModifier<Value, Argument> modifier;
    private final KeyframeTrackSampler<Argument> argumentSampler;
    private final LongSupplier dayTimeGetter;
    private int cachedTickId;
    private Argument cachedArgument;
    
    public AttributeTrackSampler(final Optional<Integer> periodTicks, final AttributeModifier<Value, Argument> modifier, final KeyframeTrack<Argument> argumentTrack, final LerpFunction<Argument> argumentLerp, final LongSupplier dayTimeGetter) {
        this.modifier = modifier;
        this.dayTimeGetter = dayTimeGetter;
        this.argumentSampler = argumentTrack.bakeSampler(periodTicks, argumentLerp);
    }
    
    @Override
    public Value applyTimeBased(final Value baseValue, final int cacheTickId) {
        if (this.cachedArgument == null || cacheTickId != this.cachedTickId) {
            this.cachedTickId = cacheTickId;
            this.cachedArgument = this.argumentSampler.sample(this.dayTimeGetter.getAsLong());
        }
        return this.modifier.apply(baseValue, this.cachedArgument);
    }
}
