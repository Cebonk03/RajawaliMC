// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.mojang.serialization.MapCodec;

public class MangroveLeavesBlock extends TintedParticleLeavesBlock implements BonemealableBlock
{
    public static final MapCodec<MangroveLeavesBlock> CODEC;
    
    @Override
    public MapCodec<MangroveLeavesBlock> codec() {
        return MangroveLeavesBlock.CODEC;
    }
    
    public MangroveLeavesBlock(final float leafParticleChance, final Properties properties) {
        super(leafParticleChance, properties);
    }
    
    @Override
    public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state) {
        return level.getBlockState(pos.below()).isAir();
    }
    
    @Override
    public boolean isBonemealSuccess(final Level level, final RandomSource random, final BlockPos pos, final BlockState state) {
        return true;
    }
    
    @Override
    public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state) {
        level.setBlock(pos.below(), MangrovePropaguleBlock.createNewHangingPropagule(), 2);
    }
    
    @Override
    public BlockPos getParticlePos(final BlockPos pos) {
        return pos.below();
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ExtraCodecs.floatRange(0.0f, 1.0f).fieldOf("leaf_particle_chance").forGetter(mangroveLeavesBlock -> mangroveLeavesBlock.leafParticleChance), BlockBehaviour.propertiesCodec()).apply(instance, MangroveLeavesBlock::new));
    }
}
