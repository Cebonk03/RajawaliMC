// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core.particles;

import com.mojang.serialization.DataResult;
import net.minecraft.util.Mth;
import com.mojang.serialization.Codec;

public abstract class ScalableParticleOptionsBase implements ParticleOptions
{
    public static final float MIN_SCALE = 0.01f;
    public static final float MAX_SCALE = 4.0f;
    protected static final Codec<Float> SCALE;
    private final float scale;
    
    public ScalableParticleOptionsBase(final float scale) {
        this.scale = Mth.clamp(scale, 0.01f, 4.0f);
    }
    
    public float getScale() {
        return this.scale;
    }
    
    static {
        SCALE = Codec.FLOAT.validate(scale -> (scale >= 0.01f && scale <= 4.0f) ? DataResult.success(scale) : DataResult.error(() -> "Value must be within range [0.01;4.0]: " + scale));
    }
}
