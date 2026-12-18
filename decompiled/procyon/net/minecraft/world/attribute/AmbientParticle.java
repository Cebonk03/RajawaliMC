// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.attribute;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.particles.ParticleTypes;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.util.RandomSource;
import com.mojang.serialization.Codec;
import net.minecraft.core.particles.ParticleOptions;

record AmbientParticle(ParticleOptions particle, float probability) {
    public static final Codec<AmbientParticle> CODEC;
    
    public boolean canSpawn(final RandomSource random) {
        return random.nextFloat() <= this.probability;
    }
    
    public static List<AmbientParticle> of(final ParticleOptions particle, final float probability) {
        return List.of(new AmbientParticle(particle, probability));
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(ParticleTypes.CODEC.fieldOf("particle").forGetter(ambientParticle -> ambientParticle.particle), Codec.floatRange(0.0f, 1.0f).fieldOf("probability").forGetter(ambientParticle -> ambientParticle.probability)).apply(instance, AmbientParticle::new));
    }
}
