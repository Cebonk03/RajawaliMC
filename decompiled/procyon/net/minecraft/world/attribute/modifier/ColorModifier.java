// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.attribute.modifier;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Function;
import com.mojang.datafixers.util.Either;
import net.minecraft.util.Mth;
import net.minecraft.world.attribute.LerpFunction;
import net.minecraft.util.ExtraCodecs;
import com.mojang.serialization.Codec;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.util.ARGB;

public interface ColorModifier<Argument> extends AttributeModifier<Integer, Argument>
{
    public static final ColorModifier<Integer> ALPHA_BLEND = new ColorModifier<Integer>() {
        @Override
        public Integer apply(final Integer subject, final Integer argument) {
            return ARGB.alphaBlend(subject, argument);
        }
        
        @Override
        public Codec<Integer> argumentCodec(final EnvironmentAttribute<Integer> attribute) {
            return ExtraCodecs.STRING_ARGB_COLOR;
        }
        
        @Override
        public LerpFunction<Integer> argumentKeyframeLerp(final EnvironmentAttribute<Integer> attribute) {
            return LerpFunction.ofColor();
        }
    };
    public static final ColorModifier<Integer> ADD = ARGB::addRgb;
    public static final ColorModifier<Integer> SUBTRACT = ARGB::subtractRgb;
    public static final ColorModifier<Integer> MULTIPLY_RGB = ARGB::multiply;
    public static final ColorModifier<Integer> MULTIPLY_ARGB = ARGB::multiply;
    public static final ColorModifier<BlendToGray> BLEND_TO_GRAY = new ColorModifier<BlendToGray>() {
        @Override
        public Integer apply(final Integer subject, final BlendToGray argument) {
            final int i = ARGB.scaleRGB(ARGB.greyscale(subject), argument.brightness);
            return ARGB.srgbLerp(argument.factor, subject, i);
        }
        
        @Override
        public Codec<BlendToGray> argumentCodec(final EnvironmentAttribute<Integer> attribute) {
            return BlendToGray.CODEC;
        }
        
        @Override
        public LerpFunction<BlendToGray> argumentKeyframeLerp(final EnvironmentAttribute<Integer> attribute) {
            return (delta, start, end) -> new BlendToGray(Mth.lerp(delta, start.brightness, end.brightness), Mth.lerp(delta, start.factor, end.factor));
        }
    };
    
    @FunctionalInterface
    public interface ArgbModifier extends ColorModifier<Integer>
    {
        default Codec<Integer> argumentCodec(final EnvironmentAttribute<Integer> attribute) {
            return Codec.either(ExtraCodecs.STRING_ARGB_COLOR, ExtraCodecs.RGB_COLOR_CODEC).xmap((Function<? super Either<Integer, Integer>, ? extends Integer>)Either::unwrap, integer -> (ARGB.alpha(integer) == 255) ? Either.right(integer) : Either.left(integer));
        }
        
        default LerpFunction<Integer> argumentKeyframeLerp(final EnvironmentAttribute<Integer> attribute) {
            return LerpFunction.ofColor();
        }
    }
    
    record BlendToGray(float brightness, float factor) {
        public static final Codec<BlendToGray> CODEC;
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.floatRange(0.0f, 1.0f).fieldOf("brightness").forGetter(BlendToGray::brightness), Codec.floatRange(0.0f, 1.0f).fieldOf("factor").forGetter(BlendToGray::factor)).apply(instance, BlendToGray::new));
        }
    }
    
    @FunctionalInterface
    public interface RgbModifier extends ColorModifier<Integer>
    {
        default Codec<Integer> argumentCodec(final EnvironmentAttribute<Integer> attribute) {
            return ExtraCodecs.STRING_RGB_COLOR;
        }
        
        default LerpFunction<Integer> argumentKeyframeLerp(final EnvironmentAttribute<Integer> attribute) {
            return LerpFunction.ofColor();
        }
    }
}
