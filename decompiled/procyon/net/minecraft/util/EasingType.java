// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import java.util.List;
import com.mojang.serialization.DataResult;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Function;
import com.mojang.datafixers.kinds.App;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;

public interface EasingType
{
    public static final ExtraCodecs.LateBoundIdMapper<String, EasingType> SIMPLE_REGISTRY = new ExtraCodecs.LateBoundIdMapper<String, EasingType>();
    public static final Codec<EasingType> CODEC = Codec.either(EasingType.SIMPLE_REGISTRY.codec(Codec.STRING), CubicBezier.CODEC).xmap((Function<? super Either<EasingType, CubicBezier>, ? extends EasingType>)Either::unwrap, easingType -> {
        App<Either.Mu<R>, L> app;
        if (easingType instanceof final CubicBezier cubicBezier) {
            app = (App<Either.Mu<R>, L>)Either.right(cubicBezier);
        }
        else {
            app = (App<Either.Mu<R>, L>)Either.left(easingType);
        }
        return app;
    });
    public static final EasingType CONSTANT = registerSimple("constant", x -> 0.0f);
    public static final EasingType LINEAR = registerSimple("linear", x -> x);
    public static final EasingType IN_BACK = registerSimple("in_back", Ease::inBack);
    public static final EasingType IN_BOUNCE = registerSimple("in_bounce", Ease::inBounce);
    public static final EasingType IN_CIRC = registerSimple("in_circ", Ease::inCirc);
    public static final EasingType IN_CUBIC = registerSimple("in_cubic", Ease::inCubic);
    public static final EasingType IN_ELASTIC = registerSimple("in_elastic", Ease::inElastic);
    public static final EasingType IN_EXPO = registerSimple("in_expo", Ease::inExpo);
    public static final EasingType IN_QUAD = registerSimple("in_quad", Ease::inQuad);
    public static final EasingType IN_QUART = registerSimple("in_quart", Ease::inQuart);
    public static final EasingType IN_QUINT = registerSimple("in_quint", Ease::inQuint);
    public static final EasingType IN_SINE = registerSimple("in_sine", Ease::inSine);
    public static final EasingType IN_OUT_BACK = registerSimple("in_out_back", Ease::inOutBack);
    public static final EasingType IN_OUT_BOUNCE = registerSimple("in_out_bounce", Ease::inOutBounce);
    public static final EasingType IN_OUT_CIRC = registerSimple("in_out_circ", Ease::inOutCirc);
    public static final EasingType IN_OUT_CUBIC = registerSimple("in_out_cubic", Ease::inOutCubic);
    public static final EasingType IN_OUT_ELASTIC = registerSimple("in_out_elastic", Ease::inOutElastic);
    public static final EasingType IN_OUT_EXPO = registerSimple("in_out_expo", Ease::inOutExpo);
    public static final EasingType IN_OUT_QUAD = registerSimple("in_out_quad", Ease::inOutQuad);
    public static final EasingType IN_OUT_QUART = registerSimple("in_out_quart", Ease::inOutQuart);
    public static final EasingType IN_OUT_QUINT = registerSimple("in_out_quint", Ease::inOutQuint);
    public static final EasingType IN_OUT_SINE = registerSimple("in_out_sine", Ease::inOutSine);
    public static final EasingType OUT_BACK = registerSimple("out_back", Ease::outBack);
    public static final EasingType OUT_BOUNCE = registerSimple("out_bounce", Ease::outBounce);
    public static final EasingType OUT_CIRC = registerSimple("out_circ", Ease::outCirc);
    public static final EasingType OUT_CUBIC = registerSimple("out_cubic", Ease::outCubic);
    public static final EasingType OUT_ELASTIC = registerSimple("out_elastic", Ease::outElastic);
    public static final EasingType OUT_EXPO = registerSimple("out_expo", Ease::outExpo);
    public static final EasingType OUT_QUAD = registerSimple("out_quad", Ease::outQuad);
    public static final EasingType OUT_QUART = registerSimple("out_quart", Ease::outQuart);
    public static final EasingType OUT_QUINT = registerSimple("out_quint", Ease::outQuint);
    public static final EasingType OUT_SINE = registerSimple("out_sine", Ease::outSine);
    
    default EasingType registerSimple(final String id, final EasingType easing) {
        EasingType.SIMPLE_REGISTRY.put(id, easing);
        return easing;
    }
    
    default EasingType cubicBezier(final float x1, final float y1, final float x2, final float y2) {
        return new CubicBezier(new CubicBezierControls(x1, y1, x2, y2));
    }
    
    default EasingType symmetricCubicBezier(final float x1, final float y1) {
        return cubicBezier(x1, y1, 1.0f - x1, 1.0f - y1);
    }
    
    float apply(final float p0);
    
    public static final class CubicBezier implements EasingType
    {
        public static final Codec<CubicBezier> CODEC;
        private static final int NEWTON_RAPHSON_ITERATIONS = 4;
        private final CubicBezierControls controls;
        private final CubicCurve xCurve;
        private final CubicCurve yCurve;
        
        public CubicBezier(final CubicBezierControls controls) {
            this.controls = controls;
            this.xCurve = curveFromControls(controls.x1, controls.x2);
            this.yCurve = curveFromControls(controls.y1, controls.y2);
        }
        
        private static CubicCurve curveFromControls(final float v1, final float v2) {
            return new CubicCurve(3.0f * v1 - 3.0f * v2 + 1.0f, -6.0f * v1 + 3.0f * v2, 3.0f * v1);
        }
        
        @Override
        public float apply(final float x) {
            float f = x;
            for (int i = 0; i < 4; ++i) {
                final float f2 = this.xCurve.sampleGradient(f);
                if (f2 < 1.0E-5f) {
                    break;
                }
                final float f3 = this.xCurve.sample(f) - x;
                f -= f3 / f2;
            }
            return this.yCurve.sample(f);
        }
        
        @Override
        public boolean equals(final Object other) {
            if (other instanceof final CubicBezier cubicBezier) {
                if (this.controls.equals(cubicBezier.controls)) {
                    return true;
                }
            }
            return false;
        }
        
        @Override
        public int hashCode() {
            return this.controls.hashCode();
        }
        
        @Override
        public String toString() {
            return "CubicBezier(" + this.controls.x1 + ", " + this.controls.y1 + ", " + this.controls.x2 + ", " + this.controls.y2;
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(CubicBezierControls.CODEC.fieldOf("cubic_bezier").forGetter(cubicBezier -> cubicBezier.controls)).apply(instance, CubicBezier::new));
        }
        
        record CubicCurve(float a, float b, float c) {
            public float sample(final float t) {
                return ((this.a * t + this.b) * t + this.c) * t;
            }
            
            public float sampleGradient(final float t) {
                return (3.0f * this.a * t + 2.0f * this.b) * t + this.c;
            }
        }
    }
    
    record CubicBezierControls(float x1, float y1, float x2, float y2) {
        public static final Codec<CubicBezierControls> CODEC;
        
        private DataResult<CubicBezierControls> validate() {
            if (this.x1 < 0.0f || this.x1 > 1.0f) {
                return DataResult.error(() -> "x1 must be in range [0; 1]");
            }
            return (this.x2 >= 0.0f && this.x2 <= 1.0f) ? DataResult.success(this) : DataResult.error(() -> "x2 must be in range [0; 1]");
        }
        
        static {
            CODEC = Codec.FLOAT.listOf(4, 4).xmap(list -> new CubicBezierControls(list.get(0), list.get(1), list.get(2), list.get(3)), cubicBezierControls -> List.of(cubicBezierControls.x1, cubicBezierControls.y1, cubicBezierControls.x2, cubicBezierControls.y2)).validate(CubicBezierControls::validate);
        }
    }
}
