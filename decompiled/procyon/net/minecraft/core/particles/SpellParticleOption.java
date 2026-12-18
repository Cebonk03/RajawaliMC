// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core.particles;

import net.minecraft.util.ARGB;
import net.minecraft.network.codec.ByteBufCodecs;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.Codec;
import net.minecraft.util.ExtraCodecs;
import com.mojang.serialization.MapCodec;

public class SpellParticleOption implements ParticleOptions
{
    private final ParticleType<SpellParticleOption> type;
    public final int color;
    private final float power;
    
    public static MapCodec<SpellParticleOption> codec(final ParticleType<SpellParticleOption> type) {
        return RecordCodecBuilder.mapCodec(instance -> instance.group(ExtraCodecs.RGB_COLOR_CODEC.optionalFieldOf("color", -1).forGetter(spellParticleOption -> spellParticleOption.color), Codec.FLOAT.optionalFieldOf("power", 1.0f).forGetter(spellParticleOption -> spellParticleOption.power)).apply(instance, (color, power) -> new SpellParticleOption(type, color, power)));
    }
    
    public static StreamCodec<? super ByteBuf, SpellParticleOption> streamCodec(final ParticleType<SpellParticleOption> type) {
        return StreamCodec.composite((StreamCodec<? super ByteBuf, Integer>)ByteBufCodecs.INT, spellParticleOption -> spellParticleOption.color, (StreamCodec<? super ByteBuf, Float>)ByteBufCodecs.FLOAT, spellParticleOption -> spellParticleOption.power, (color, power) -> new SpellParticleOption(type, color, power));
    }
    
    private SpellParticleOption(final ParticleType<SpellParticleOption> type, final int color, final float power) {
        this.type = type;
        this.color = color;
        this.power = power;
    }
    
    @Override
    public ParticleType<SpellParticleOption> getType() {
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
    
    public float getPower() {
        return this.power;
    }
    
    public static SpellParticleOption create(final ParticleType<SpellParticleOption> type, final int color, final float power) {
        return new SpellParticleOption(type, color, power);
    }
    
    public static SpellParticleOption create(final ParticleType<SpellParticleOption> type, final float red, final float green, final float blue, final float power) {
        return create(type, ARGB.colorFromFloat(1.0f, red, green, blue), power);
    }
}
