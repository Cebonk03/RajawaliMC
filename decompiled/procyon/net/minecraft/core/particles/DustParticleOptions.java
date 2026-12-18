// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core.particles;

import net.minecraft.network.codec.ByteBufCodecs;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.ARGB;
import org.joml.Vector3f;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.MapCodec;

public class DustParticleOptions extends ScalableParticleOptionsBase
{
    public static final int REDSTONE_PARTICLE_COLOR = 16711680;
    public static final DustParticleOptions REDSTONE;
    public static final MapCodec<DustParticleOptions> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, DustParticleOptions> STREAM_CODEC;
    private final int color;
    
    public DustParticleOptions(final int color, final float scale) {
        super(scale);
        this.color = color;
    }
    
    @Override
    public ParticleType<DustParticleOptions> getType() {
        return ParticleTypes.DUST;
    }
    
    public Vector3f getColor() {
        return ARGB.vector3fFromRGB24(this.color);
    }
    
    static {
        REDSTONE = new DustParticleOptions(16711680, 1.0f);
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ExtraCodecs.RGB_COLOR_CODEC.fieldOf("color").forGetter(dustParticleOptions -> dustParticleOptions.color), ScalableParticleOptionsBase.SCALE.fieldOf("scale").forGetter(ScalableParticleOptionsBase::getScale)).apply(instance, DustParticleOptions::new));
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Integer>)ByteBufCodecs.INT, dustParticleOptions -> dustParticleOptions.color, (StreamCodec<? super RegistryFriendlyByteBuf, Float>)ByteBufCodecs.FLOAT, ScalableParticleOptionsBase::getScale, DustParticleOptions::new);
    }
}
