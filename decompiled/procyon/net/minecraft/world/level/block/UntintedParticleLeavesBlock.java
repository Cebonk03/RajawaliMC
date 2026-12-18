// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.ParticleUtils;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.core.particles.ParticleOptions;
import com.mojang.serialization.MapCodec;

public class UntintedParticleLeavesBlock extends LeavesBlock
{
    public static final MapCodec<UntintedParticleLeavesBlock> CODEC;
    protected final ParticleOptions leafParticle;
    
    public UntintedParticleLeavesBlock(final float leafParticleChance, final ParticleOptions leafParticle, final Properties properties) {
        super(leafParticleChance, properties);
        this.leafParticle = leafParticle;
    }
    
    @Override
    protected void spawnFallingLeavesParticle(final Level level, final BlockPos pos, final RandomSource random) {
        ParticleUtils.spawnParticleBelow(level, pos, random, this.leafParticle);
    }
    
    @Override
    public MapCodec<UntintedParticleLeavesBlock> codec() {
        return UntintedParticleLeavesBlock.CODEC;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ExtraCodecs.floatRange(0.0f, 1.0f).fieldOf("leaf_particle_chance").forGetter(block -> block.leafParticleChance), ParticleTypes.CODEC.fieldOf("leaf_particle").forGetter(block -> block.leafParticle), BlockBehaviour.propertiesCodec()).apply(instance, UntintedParticleLeavesBlock::new));
    }
}
