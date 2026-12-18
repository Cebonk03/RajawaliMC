// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.mojang.serialization.MapCodec;

public class RootedDirtBlock extends Block implements BonemealableBlock
{
    public static final MapCodec<RootedDirtBlock> CODEC;
    
    public MapCodec<RootedDirtBlock> codec() {
        return RootedDirtBlock.CODEC;
    }
    
    public RootedDirtBlock(final Properties properties) {
        super(properties);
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
        CraftEventFactory.handleBlockSpreadEvent(level, pos, pos.below(), Blocks.HANGING_ROOTS.defaultBlockState(), 3);
    }
    
    @Override
    public BlockPos getParticlePos(final BlockPos pos) {
        return pos.below();
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(RootedDirtBlock::new);
    }
}
