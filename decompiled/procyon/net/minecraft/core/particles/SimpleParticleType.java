// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core.particles;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.MapCodec;

public class SimpleParticleType extends ParticleType<SimpleParticleType> implements ParticleOptions
{
    private final MapCodec<SimpleParticleType> codec;
    private final StreamCodec<RegistryFriendlyByteBuf, SimpleParticleType> streamCodec;
    
    protected SimpleParticleType(final boolean overrideLimiter) {
        super(overrideLimiter);
        this.codec = MapCodec.unit(this::getType);
        this.streamCodec = StreamCodec.unit(this);
    }
    
    @Override
    public SimpleParticleType getType() {
        return this;
    }
    
    @Override
    public MapCodec<SimpleParticleType> codec() {
        return this.codec;
    }
    
    @Override
    public StreamCodec<RegistryFriendlyByteBuf, SimpleParticleType> streamCodec() {
        return this.streamCodec;
    }
}
