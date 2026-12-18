// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.entity.TestBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.TestBlockMode;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import com.mojang.serialization.MapCodec;

public class TestBlock extends BaseEntityBlock implements GameMasterBlock
{
    public static final MapCodec<TestBlock> CODEC;
    public static final EnumProperty<TestBlockMode> MODE;
    
    public TestBlock(final Properties properties) {
        super(properties);
    }
    
    @Override
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new TestBlockEntity(pos, state);
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final BlockItemStateProperties blockItemStateProperties = context.getItemInHand().get((DataComponentType<? extends BlockItemStateProperties>)DataComponents.BLOCK_STATE);
        BlockState blockState = this.defaultBlockState();
        if (blockItemStateProperties != null) {
            final TestBlockMode testBlockMode = blockItemStateProperties.get(TestBlock.MODE);
            if (testBlockMode != null) {
                blockState = ((StateHolder<O, BlockState>)blockState).setValue(TestBlock.MODE, testBlockMode);
            }
        }
        return blockState;
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TestBlock.MODE);
    }
    
    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof TestBlockEntity)) {
            return InteractionResult.PASS;
        }
        final TestBlockEntity testBlockEntity = (TestBlockEntity)blockEntity;
        if (!player.canUseGameMasterBlocks()) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            player.openTestBlock(testBlockEntity);
        }
        return InteractionResult.SUCCESS;
    }
    
    @Override
    protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        final TestBlockEntity serverTestBlockEntity = getServerTestBlockEntity(level, pos);
        if (serverTestBlockEntity != null) {
            serverTestBlockEntity.reset();
        }
    }
    
    @Override
    protected void neighborChanged(final BlockState state, final Level level, final BlockPos pos, final Block neighborBlock, final Orientation orientation, final boolean movedByPiston) {
        final TestBlockEntity serverTestBlockEntity = getServerTestBlockEntity(level, pos);
        if (serverTestBlockEntity != null && serverTestBlockEntity.getMode() != TestBlockMode.START) {
            final boolean hasNeighborSignal = level.hasNeighborSignal(pos);
            final boolean isPowered = serverTestBlockEntity.isPowered();
            if (hasNeighborSignal && !isPowered) {
                serverTestBlockEntity.setPowered(true);
                serverTestBlockEntity.trigger();
            }
            else if (!hasNeighborSignal && isPowered) {
                serverTestBlockEntity.setPowered(false);
            }
        }
    }
    
    private static TestBlockEntity getServerTestBlockEntity(final Level level, final BlockPos pos) {
        if (level instanceof final ServerLevel serverLevel) {
            final BlockEntity blockEntity = serverLevel.getBlockEntity(pos);
            if (blockEntity instanceof TestBlockEntity) {
                final TestBlockEntity testBlockEntity2;
                final TestBlockEntity testBlockEntity = testBlockEntity2 = (TestBlockEntity)blockEntity;
                return testBlockEntity2;
            }
        }
        return null;
    }
    
    public int getSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction direction) {
        if (state.getValue(TestBlock.MODE) != TestBlockMode.START) {
            return 0;
        }
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof final TestBlockEntity testBlockEntity) {
            return testBlockEntity.isPowered() ? 15 : 0;
        }
        return 0;
    }
    
    @Override
    protected ItemStack getCloneItemStack(final LevelReader level, final BlockPos pos, final BlockState state, final boolean includeData) {
        final ItemStack itemStack = super.getCloneItemStack(level, pos, state, includeData);
        return setModeOnStack(itemStack, state.getValue(TestBlock.MODE));
    }
    
    public static ItemStack setModeOnStack(final ItemStack stack, final TestBlockMode mode) {
        stack.set(DataComponents.BLOCK_STATE, stack.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY).with(TestBlock.MODE, mode));
        return stack;
    }
    
    @Override
    protected MapCodec<TestBlock> codec() {
        return TestBlock.CODEC;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(TestBlock::new);
        MODE = BlockStateProperties.TEST_BLOCK_MODE;
    }
}
