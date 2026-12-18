// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import java.util.function.ToIntFunction;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.mojang.serialization.MapCodec;

public class GlowLichenBlock extends MultifaceSpreadeableBlock implements BonemealableBlock
{
    public static final MapCodec<GlowLichenBlock> CODEC;
    private final MultifaceSpreader spreader;
    
    @Override
    public MapCodec<GlowLichenBlock> codec() {
        return GlowLichenBlock.CODEC;
    }
    
    public GlowLichenBlock(final Properties properties) {
        super(properties);
        this.spreader = new MultifaceSpreader(this);
    }
    
    public static ToIntFunction<BlockState> emission(final int light) {
        return state -> MultifaceBlock.hasAnyFace(state) ? light : 0;
    }
    
    @Override
    public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state) {
        return Direction.stream().anyMatch(direction -> this.spreader.canSpreadInAnyDirection(state, level, pos, direction.getOpposite()));
    }
    
    @Override
    public boolean isBonemealSuccess(final Level level, final RandomSource random, final BlockPos pos, final BlockState state) {
        return true;
    }
    
    @Override
    public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state) {
        this.spreader.spreadFromRandomFaceTowardRandomDirection(state, level, pos, random);
    }
    
    @Override
    protected boolean propagatesSkylightDown(final BlockState state) {
        return state.getFluidState().isEmpty();
    }
    
    @Override
    public MultifaceSpreader getSpreader() {
        return this.spreader;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(GlowLichenBlock::new);
    }
}
