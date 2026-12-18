// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.util.Mth;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.Level;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import com.mojang.serialization.MapCodec;

public class SporeBlossomBlock extends Block
{
    public static final MapCodec<SporeBlossomBlock> CODEC;
    private static final VoxelShape SHAPE;
    private static final int ADD_PARTICLE_ATTEMPTS = 14;
    private static final int PARTICLE_XZ_RADIUS = 10;
    private static final int PARTICLE_Y_MAX = 10;
    
    public MapCodec<SporeBlossomBlock> codec() {
        return SporeBlossomBlock.CODEC;
    }
    
    public SporeBlossomBlock(final Properties properties) {
        super(properties);
    }
    
    @Override
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        return Block.canSupportCenter(level, pos.above(), Direction.DOWN) && !level.isWaterAt(pos);
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        return (direction == Direction.UP && !this.canSurvive(state, level, pos)) ? Blocks.AIR.defaultBlockState() : super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    @Override
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        final int x = pos.getX();
        final int y = pos.getY();
        final int z = pos.getZ();
        final double d = x + random.nextDouble();
        final double d2 = y + 0.7;
        final double d3 = z + random.nextDouble();
        level.addParticle(ParticleTypes.FALLING_SPORE_BLOSSOM, d, d2, d3, 0.0, 0.0, 0.0);
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < 14; ++i) {
            mutableBlockPos.set(x + Mth.nextInt(random, -10, 10), y - random.nextInt(10), z + Mth.nextInt(random, -10, 10));
            final BlockState blockState = level.getBlockState(mutableBlockPos);
            if (!blockState.isCollisionShapeFullBlock(level, mutableBlockPos)) {
                level.addParticle(ParticleTypes.SPORE_BLOSSOM_AIR, mutableBlockPos.getX() + random.nextDouble(), mutableBlockPos.getY() + random.nextDouble(), mutableBlockPos.getZ() + random.nextDouble(), 0.0, 0.0, 0.0);
            }
        }
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return SporeBlossomBlock.SHAPE;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(SporeBlossomBlock::new);
        SHAPE = Block.column(12.0, 13.0, 16.0);
    }
}
