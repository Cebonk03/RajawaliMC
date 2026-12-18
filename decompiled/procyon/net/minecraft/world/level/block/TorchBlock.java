// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.serialization.DataResult;
import net.minecraft.core.particles.ParticleType;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.core.particles.SimpleParticleType;
import com.mojang.serialization.MapCodec;

public class TorchBlock extends BaseTorchBlock
{
    protected static final MapCodec<SimpleParticleType> PARTICLE_OPTIONS_FIELD;
    public static final MapCodec<TorchBlock> CODEC;
    protected final SimpleParticleType flameParticle;
    
    public MapCodec<? extends TorchBlock> codec() {
        return TorchBlock.CODEC;
    }
    
    protected TorchBlock(final SimpleParticleType flameParticle, final Properties properties) {
        super(properties);
        this.flameParticle = flameParticle;
    }
    
    @Override
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        final double d = pos.getX() + 0.5;
        final double d2 = pos.getY() + 0.7;
        final double d3 = pos.getZ() + 0.5;
        level.addParticle(ParticleTypes.SMOKE, d, d2, d3, 0.0, 0.0, 0.0);
        level.addParticle(this.flameParticle, d, d2, d3, 0.0, 0.0, 0.0);
    }
    
    static {
        PARTICLE_OPTIONS_FIELD = BuiltInRegistries.PARTICLE_TYPE.byNameCodec().comapFlatMap(particleType -> {
            Object o;
            if (particleType instanceof final SimpleParticleType simpleParticleType) {
                o = DataResult.success(simpleParticleType);
            }
            else {
                o = DataResult.error(() -> "Not a SimpleParticleType: " + String.valueOf(particleType));
            }
            return o;
        }, simpleParticleType -> simpleParticleType).fieldOf("particle_options");
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(TorchBlock.PARTICLE_OPTIONS_FIELD.forGetter(torchBlock -> torchBlock.flameParticle), BlockBehaviour.propertiesCodec()).apply(instance, TorchBlock::new));
    }
}
