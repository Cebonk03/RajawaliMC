// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.attribute.modifier;

import net.minecraft.world.attribute.LerpFunction;
import com.mojang.serialization.Codec;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.util.Mth;

public interface FloatModifier<Argument> extends AttributeModifier<Float, Argument>
{
    public static final FloatModifier<FloatWithAlpha> ALPHA_BLEND = new FloatModifier<FloatWithAlpha>() {
        @Override
        public Float apply(final Float subject, final FloatWithAlpha argument) {
            return Mth.lerp(argument.alpha(), subject, argument.value());
        }
        
        @Override
        public Codec<FloatWithAlpha> argumentCodec(final EnvironmentAttribute<Float> attribute) {
            return FloatWithAlpha.CODEC;
        }
        
        @Override
        public LerpFunction<FloatWithAlpha> argumentKeyframeLerp(final EnvironmentAttribute<Float> attribute) {
            return (delta, start, end) -> new FloatWithAlpha(Mth.lerp(delta, start.value(), end.value()), Mth.lerp(delta, start.alpha(), end.alpha()));
        }
    };
    public static final FloatModifier<Float> ADD = Float::sum;
    public static final FloatModifier<Float> SUBTRACT = (_float, _float1) -> _float - _float1;
    public static final FloatModifier<Float> MULTIPLY = (_float, _float1) -> _float * _float1;
    public static final FloatModifier<Float> MINIMUM = Math::min;
    public static final FloatModifier<Float> MAXIMUM = Math::max;
    
    @FunctionalInterface
    public interface Simple extends FloatModifier<Float>
    {
        default Codec<Float> argumentCodec(final EnvironmentAttribute<Float> attribute) {
            return Codec.FLOAT;
        }
        
        default LerpFunction<Float> argumentKeyframeLerp(final EnvironmentAttribute<Float> attribute) {
            return LerpFunction.ofFloat();
        }
    }
}
