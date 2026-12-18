// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import java.util.function.Consumer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.FluidState;
import java.util.Iterator;
import org.bukkit.craftbukkit.block.CraftBlockState;
import java.util.List;
import org.bukkit.event.block.SpongeAbsorbEvent;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.util.BlockStateListPopulator;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.core.Direction;
import com.mojang.serialization.MapCodec;

public class SpongeBlock extends Block
{
    public static final MapCodec<SpongeBlock> CODEC;
    public static final int MAX_DEPTH = 6;
    public static final int MAX_COUNT = 64;
    private static final Direction[] ALL_DIRECTIONS;
    
    public MapCodec<SpongeBlock> codec() {
        return SpongeBlock.CODEC;
    }
    
    protected SpongeBlock(final Properties properties) {
        super(properties);
    }
    
    @Override
    protected void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
        if (!oldState.is(state.getBlock())) {
            this.tryAbsorbWater(level, pos);
        }
    }
    
    @Override
    protected void neighborChanged(final BlockState state, final Level level, final BlockPos pos, final Block neighborBlock, final Orientation orientation, final boolean movedByPiston) {
        this.tryAbsorbWater(level, pos);
        super.neighborChanged(state, level, pos, neighborBlock, orientation, movedByPiston);
    }
    
    protected void tryAbsorbWater(final Level level, final BlockPos pos) {
        if (this.removeWaterBreadthFirstSearch(level, pos)) {
            level.setBlock(pos, Blocks.WET_SPONGE.defaultBlockState(), 2);
            level.playSound(null, pos, SoundEvents.SPONGE_ABSORB, SoundSource.BLOCKS, 1.0f, 1.0f);
        }
    }
    
    private boolean removeWaterBreadthFirstSearch(final Level level, final BlockPos pos) {
        final BlockStateListPopulator blockList = new BlockStateListPopulator(level);
        BlockPos blockPos = null;
        BlockPos.breadthFirstTraversal(pos, 6, 65, (validPos, queueAdder) -> {
            final Direction[] all_DIRECTIONS = SpongeBlock.ALL_DIRECTIONS;
            int i = 0;
            for (int length = all_DIRECTIONS.length; i < length; ++i) {
                final Direction direction = all_DIRECTIONS[i];
                queueAdder.accept(validPos.relative(direction));
            }
            return;
        }, blockPos -> {
            if (blockPos.equals(pos)) {
                return BlockPos.TraversalNodeStatus.ACCEPT;
            }
            else {
                final BlockState blockState2 = blockList.getBlockState(blockPos);
                final FluidState fluidState2 = blockList.getFluidState(blockPos);
                if (!fluidState2.is(FluidTags.WATER)) {
                    return BlockPos.TraversalNodeStatus.SKIP;
                }
                else {
                    final Block patt0$temp = blockState2.getBlock();
                    if (patt0$temp instanceof final BucketPickup bucketPickup2) {
                        if (!bucketPickup2.pickupBlock(null, blockList, blockPos, blockState2).isEmpty()) {
                            return BlockPos.TraversalNodeStatus.ACCEPT;
                        }
                    }
                    if (blockState2.getBlock() instanceof LiquidBlock) {
                        blockList.setBlock(blockPos, Blocks.AIR.defaultBlockState(), 3);
                    }
                    else if (!blockState2.is(Blocks.KELP) && !blockState2.is(Blocks.KELP_PLANT) && !blockState2.is(Blocks.SEAGRASS) && !blockState2.is(Blocks.TALL_SEAGRASS)) {
                        return BlockPos.TraversalNodeStatus.SKIP;
                    }
                    else {
                        blockList.setBlock(blockPos, Blocks.AIR.defaultBlockState(), 3);
                    }
                    return BlockPos.TraversalNodeStatus.ACCEPT;
                }
            }
        });
        final List<CraftBlockState> snapshots = blockList.getSnapshotBlocks();
        if (snapshots.isEmpty()) {
            return false;
        }
        final org.bukkit.block.Block sponge = CraftBlock.at(level, pos);
        final SpongeAbsorbEvent event = new SpongeAbsorbEvent(sponge, (List<org.bukkit.block.BlockState>)snapshots);
        if (!event.callEvent()) {
            return false;
        }
        for (final CraftBlockState snapshot : snapshots) {
            blockPos = snapshot.getPosition();
            final BlockState blockState = level.getBlockState(blockPos);
            final FluidState fluidState = level.getFluidState(blockPos);
            Label_0287: {
                if (fluidState.is(FluidTags.WATER)) {
                    final Block block = blockState.getBlock();
                    if (block instanceof final BucketPickup bucketPickup) {
                        if (!bucketPickup.pickupBlock(null, level, blockPos, blockState).isEmpty()) {
                            break Label_0287;
                        }
                    }
                    if (!(blockState.getBlock() instanceof LiquidBlock)) {
                        if (blockState.is(Blocks.KELP) || blockState.is(Blocks.KELP_PLANT) || blockState.is(Blocks.SEAGRASS) || blockState.is(Blocks.TALL_SEAGRASS)) {
                            final BlockEntity blockEntity = blockState.hasBlockEntity() ? level.getBlockEntity(blockPos) : null;
                            if (snapshot.getHandle().isAir()) {
                                Block.dropResources(blockState, level, blockPos, blockEntity);
                            }
                        }
                    }
                }
            }
            snapshot.place(snapshot.getFlags());
        }
        return true;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(SpongeBlock::new);
        ALL_DIRECTIONS = Direction.VALUES;
    }
}
