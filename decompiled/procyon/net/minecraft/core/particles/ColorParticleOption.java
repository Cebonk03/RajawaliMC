// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core.particles;

import net.minecraft.util.ARGB;
import net.minecraft.network.codec.ByteBufCodecs;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import com.mojang.serialization.MapCodec;

public class ColorParticleOption implements ParticleOptions
{
    private final ParticleType<ColorParticleOption> type;
    private final int color;
    
    public static MapCodec<ColorParticleOption> codec(final ParticleType<ColorParticleOption> particleType) {
        return ExtraCodecs.ARGB_COLOR_CODEC.xmap(integer -> new ColorParticleOption(particleType, integer), colorParticleOption -> colorParticleOption.color).fieldOf("color");
    }
    
    public static StreamCodec<? super ByteBuf, ColorParticleOption> streamCodec(final ParticleType<ColorParticleOption> type) {
        return ByteBufCodecs.INT.map(integer -> new ColorParticleOption(type, integer), colorParticleOption -> colorParticleOption.color);
    }
    
    private ColorParticleOption(final ParticleType<ColorParticleOption> type, final int color) {
        this.type = type;
        this.color = color;
    }
    
    @Override
    public ParticleType<ColorParticleOption> getType() {
        return this.type;
    }
    
    public float getRed() {
        return ARGB.red(this.color) / 255.0f;
    }
    
    public float getGreen() {
        return ARGB.green(this.color) / 255.0f;
    }
    
    public float getBlue() {
        return ARGB.blue(this.color) / 255.0f;
    }
    
    public float getAlpha() {
        return ARGB.alpha(this.color) / 255.0f;
    }
    
    public static ColorParticleOption create(final ParticleType<ColorParticleOption> type, final int color) {
        return new ColorParticleOption(type, color);
    }
    
    public static ColorParticleOption create(final ParticleType<ColorParticleOption> type, final float red, final float green, final float blue) {
        return create(type, ARGB.colorFromFloat(1.0f, red, green, blue));
    }
}
