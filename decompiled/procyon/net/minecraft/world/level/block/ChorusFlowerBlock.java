// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.ScheduledTickAccess;
import java.util.Iterator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import com.mojang.serialization.MapCodec;

public class ChorusFlowerBlock extends Block
{
    public static final MapCodec<ChorusFlowerBlock> CODEC;
    public static final int DEAD_AGE = 5;
    public static final IntegerProperty AGE;
    private static final VoxelShape SHAPE_BLOCK_SUPPORT;
    private final Block plant;
    
    public MapCodec<ChorusFlowerBlock> codec() {
        return ChorusFlowerBlock.CODEC;
    }
    
    protected ChorusFlowerBlock(final Block plant, final Properties properties) {
        super(properties);
        this.plant = plant;
        this.registerDefaultState(((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)ChorusFlowerBlock.AGE, 0));
    }
    
    @Override
    protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (!state.canSurvive(level, pos)) {
            level.destroyBlock(pos, true);
        }
    }
    
    @Override
    protected boolean isRandomlyTicking(final BlockState state) {
        return state.getValue((Property<Integer>)ChorusFlowerBlock.AGE) < 5;
    }
    
    public VoxelShape getBlockSupportShape(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return ChorusFlowerBlock.SHAPE_BLOCK_SUPPORT;
    }
    
    @Override
    protected void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        final BlockPos blockPos = pos.above();
        if (level.isEmptyBlock(blockPos) && blockPos.getY() <= level.getMaxY()) {
            final int ageValue = state.getValue((Property<Integer>)ChorusFlowerBlock.AGE);
            if (ageValue < 5) {
                boolean flag = false;
                boolean flag2 = false;
                final BlockState blockState = level.getBlockState(pos.below());
                if (blockState.is(Blocks.END_STONE)) {
                    flag = true;
                }
                else if (blockState.is(this.plant)) {
                    int i = 1;
                    int i2 = 0;
                    while (i2 < 4) {
                        final BlockState blockState2 = level.getBlockState(pos.below(i + 1));
                        if (!blockState2.is(this.plant)) {
                            if (blockState2.is(Blocks.END_STONE)) {
                                flag2 = true;
                                break;
                            }
                            break;
                        }
                        else {
                            ++i;
                            ++i2;
                        }
                    }
                    if (i < 2 || i <= random.nextInt(flag2 ? 5 : 4)) {
                        flag = true;
                    }
                }
                else if (blockState.isAir()) {
                    flag = true;
                }
                if (flag && allNeighborsEmpty(level, blockPos, null) && level.isEmptyBlock(pos.above(2))) {
                    if (CraftEventFactory.handleBlockSpreadEvent(level, pos, blockPos, ((StateHolder<O, BlockState>)this.defaultBlockState()).setValue((Property<Comparable>)ChorusFlowerBlock.AGE, ageValue), 2)) {
                        level.setBlock(pos, ChorusPlantBlock.getStateWithConnections(level, pos, this.plant.defaultBlockState()), 2);
                        this.placeGrownFlower(level, blockPos, ageValue);
                    }
                }
                else if (ageValue < 4) {
                    int i = random.nextInt(4);
                    if (flag2) {
                        ++i;
                    }
                    boolean flag3 = false;
                    for (int i3 = 0; i3 < i; ++i3) {
                        final Direction randomDirection = Direction.Plane.HORIZONTAL.getRandomDirection(random);
                        final BlockPos blockPos2 = pos.relative(randomDirection);
                        if (level.isEmptyBlock(blockPos2) && level.isEmptyBlock(blockPos2.below()) && allNeighborsEmpty(level, blockPos2, randomDirection.getOpposite()) && CraftEventFactory.handleBlockSpreadEvent(level, pos, blockPos2, ((StateHolder<O, BlockState>)this.defaultBlockState()).setValue((Property<Comparable>)ChorusFlowerBlock.AGE, ageValue + 1), 2)) {
                            this.placeGrownFlower(level, blockPos2, ageValue + 1);
                            flag3 = true;
                        }
                    }
                    if (flag3) {
                        level.setBlock(pos, ChorusPlantBlock.getStateWithConnections(level, pos, this.plant.defaultBlockState()), 2);
                    }
                    else if (CraftEventFactory.handleBlockGrowEvent(level, pos, ((StateHolder<O, BlockState>)this.defaultBlockState()).setValue((Property<Comparable>)ChorusFlowerBlock.AGE, 5), 2)) {
                        this.placeDeadFlower(level, pos);
                    }
                }
                else if (CraftEventFactory.handleBlockGrowEvent(level, pos, ((StateHolder<O, BlockState>)this.defaultBlockState()).setValue((Property<Comparable>)ChorusFlowerBlock.AGE, 5), 2)) {
                    this.placeDeadFlower(level, pos);
                }
            }
        }
    }
    
    private void placeGrownFlower(final Level level, final BlockPos pos, final int age) {
        level.levelEvent(1033, pos, 0);
    }
    
    private void placeDeadFlower(final Level level, final BlockPos pos) {
        level.levelEvent(1034, pos, 0);
    }
    
    private static boolean allNeighborsEmpty(final LevelReader level, final BlockPos pos, final Direction excludingSide) {
        for (final Direction direction : Direction.Plane.HORIZONTAL) {
            if (direction != excludingSide && !level.isEmptyBlock(pos.relative(direction))) {
                return false;
            }
        }
        return true;
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (direction != Direction.UP && !state.canSurvive(level, pos)) {
            scheduledTickAccess.scheduleTick(pos, this, 1);
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    @Override
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        final BlockState blockState = level.getBlockState(pos.below());
        if (blockState.is(this.plant) || blockState.is(Blocks.END_STONE)) {
            return true;
        }
        if (!blockState.isAir()) {
            return false;
        }
        boolean flag = false;
        for (final Direction direction : Direction.Plane.HORIZONTAL) {
            final BlockState blockState2 = level.getBlockState(pos.relative(direction));
            if (blockState2.is(this.plant)) {
                if (flag) {
                    return false;
                }
                flag = true;
            }
            else {
                if (!blockState2.isAir()) {
                    return false;
                }
                continue;
            }
        }
        return flag;
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ChorusFlowerBlock.AGE);
    }
    
    public static void generatePlant(final LevelAccessor level, final BlockPos pos, final RandomSource random, final int maxHorizontalDistance) {
        level.setBlock(pos, ChorusPlantBlock.getStateWithConnections(level, pos, Blocks.CHORUS_PLANT.defaultBlockState()), 2);
        growTreeRecursive(level, pos, random, pos, maxHorizontalDistance, 0);
    }
    
    private static void growTreeRecursive(final LevelAccessor level, final BlockPos branchPos, final RandomSource random, final BlockPos originalBranchPos, final int maxHorizontalDistance, final int iterations) {
        final Block block = Blocks.CHORUS_PLANT;
        int i = random.nextInt(4) + 1;
        if (iterations == 0) {
            ++i;
        }
        for (int i2 = 0; i2 < i; ++i2) {
            final BlockPos blockPos = branchPos.above(i2 + 1);
            if (!allNeighborsEmpty(level, blockPos, null)) {
                return;
            }
            level.setBlock(blockPos, ChorusPlantBlock.getStateWithConnections(level, blockPos, block.defaultBlockState()), 2);
            level.setBlock(blockPos.below(), ChorusPlantBlock.getStateWithConnections(level, blockPos.below(), block.defaultBlockState()), 2);
        }
        boolean flag = false;
        if (iterations < 4) {
            int randomInt = random.nextInt(4);
            if (iterations == 0) {
                ++randomInt;
            }
            for (int i3 = 0; i3 < randomInt; ++i3) {
                final Direction randomDirection = Direction.Plane.HORIZONTAL.getRandomDirection(random);
                final BlockPos blockPos2 = branchPos.above(i).relative(randomDirection);
                if (Math.abs(blockPos2.getX() - originalBranchPos.getX()) < maxHorizontalDistance && Math.abs(blockPos2.getZ() - originalBranchPos.getZ()) < maxHorizontalDistance && level.isEmptyBlock(blockPos2) && level.isEmptyBlock(blockPos2.below()) && allNeighborsEmpty(level, blockPos2, randomDirection.getOpposite())) {
                    flag = true;
                    level.setBlock(blockPos2, ChorusPlantBlock.getStateWithConnections(level, blockPos2, block.defaultBlockState()), 2);
                    level.setBlock(blockPos2.relative(randomDirection.getOpposite()), ChorusPlantBlock.getStateWithConnections(level, blockPos2.relative(randomDirection.getOpposite()), block.defaultBlockState()), 2);
                    growTreeRecursive(level, blockPos2, random, originalBranchPos, maxHorizontalDistance, iterations + 1);
                }
            }
        }
        if (!flag) {
            level.setBlock(branchPos.above(i), ((StateHolder<O, BlockState>)Blocks.CHORUS_FLOWER.defaultBlockState()).setValue((Property<Comparable>)ChorusFlowerBlock.AGE, 5), 2);
        }
    }
    
    @Override
    protected void onProjectileHit(final Level level, final BlockState state, final BlockHitResult hit, final Projectile projectile) {
        final BlockPos blockPos = hit.getBlockPos();
        if (level instanceof final ServerLevel serverLevel) {
            if (projectile.mayInteract(serverLevel, blockPos) && projectile.mayBreak(serverLevel)) {
                if (!CraftEventFactory.callEntityChangeBlockEvent(projectile, blockPos, state.getFluidState().createLegacyBlock())) {
                    return;
                }
                level.destroyBlock(blockPos, true, projectile);
            }
        }
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(BuiltInRegistries.BLOCK.byNameCodec().fieldOf("plant").forGetter(chorusFlowerBlock -> chorusFlowerBlock.plant), BlockBehaviour.propertiesCodec()).apply(instance, ChorusFlowerBlock::new));
        AGE = BlockStateProperties.AGE_5;
        SHAPE_BLOCK_SUPPORT = Block.column(14.0, 0.0, 15.0);
    }
}
