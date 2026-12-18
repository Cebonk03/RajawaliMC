// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core.particles;

import net.minecraft.network.codec.ByteBufCodecs;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.ARGB;
import org.joml.Vector3f;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.MapCodec;

public class DustColorTransitionOptions extends ScalableParticleOptionsBase
{
    public static final int SCULK_PARTICLE_COLOR = 3790560;
    public static final DustColorTransitionOptions SCULK_TO_REDSTONE;
    public static final MapCodec<DustColorTransitionOptions> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, DustColorTransitionOptions> STREAM_CODEC;
    private final int fromColor;
    private final int toColor;
    
    public DustColorTransitionOptions(final int fromColor, final int toColor, final float scale) {
        super(scale);
        this.fromColor = fromColor;
        this.toColor = toColor;
    }
    
    public Vector3f getFromColor() {
        return ARGB.vector3fFromRGB24(this.fromColor);
    }
    
    public Vector3f getToColor() {
        return ARGB.vector3fFromRGB24(this.toColor);
    }
    
    @Override
    public ParticleType<DustColorTransitionOptions> getType() {
        return ParticleTypes.DUST_COLOR_TRANSITION;
    }
    
    static {
        SCULK_TO_REDSTONE = new DustColorTransitionOptions(3790560, 16711680, 1.0f);
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ExtraCodecs.RGB_COLOR_CODEC.fieldOf("from_color").forGetter(dustColorTransitionOptions -> dustColorTransitionOptions.fromColor), ExtraCodecs.RGB_COLOR_CODEC.fieldOf("to_color").forGetter(dustColorTransitionOptions -> dustColorTransitionOptions.toColor), ScalableParticleOptionsBase.SCALE.fieldOf("scale").forGetter(ScalableParticleOptionsBase::getScale)).apply(instance, DustColorTransitionOptions::new));
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Integer>)ByteBufCodecs.INT, dustColorTransitionOptions -> dustColorTransitionOptions.fromColor, (StreamCodec<? super RegistryFriendlyByteBuf, Integer>)ByteBufCodecs.INT, dustColorTransitionOptions -> dustColorTransitionOptions.toColor, (StreamCodec<? super RegistryFriendlyByteBuf, Float>)ByteBufCodecs.FLOAT, ScalableParticleOptionsBase::getScale, DustColorTransitionOptions::new);
    }
}
