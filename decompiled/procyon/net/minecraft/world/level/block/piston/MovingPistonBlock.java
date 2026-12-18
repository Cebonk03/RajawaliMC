// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.piston;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.CollisionContext;
import java.util.Collections;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.core.Position;
import net.minecraft.world.item.ItemStack;
import java.util.List;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.PistonType;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.BaseEntityBlock;

public class MovingPistonBlock extends BaseEntityBlock
{
    public static final MapCodec<MovingPistonBlock> CODEC;
    public static final EnumProperty<Direction> FACING;
    public static final EnumProperty<PistonType> TYPE;
    
    public MapCodec<MovingPistonBlock> codec() {
        return MovingPistonBlock.CODEC;
    }
    
    public MovingPistonBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(MovingPistonBlock.FACING, Direction.NORTH)).setValue(MovingPistonBlock.TYPE, PistonType.DEFAULT));
    }
    
    @Override
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return null;
    }
    
    public static BlockEntity newMovingBlockEntity(final BlockPos pos, final BlockState state, final BlockState movedState, final Direction direction, final boolean extending, final boolean isSourcePiston) {
        return new PistonMovingBlockEntity(pos, state, movedState, direction, extending, isSourcePiston);
    }
    
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(final Level level, final BlockState state, final BlockEntityType<T> blockEntityType) {
        return BaseEntityBlock.createTickerHelper(blockEntityType, BlockEntityType.PISTON, PistonMovingBlockEntity::tick);
    }
    
    @Override
    public void destroy(final LevelAccessor level, final BlockPos pos, final BlockState state) {
        final BlockPos blockPos = pos.relative(state.getValue(MovingPistonBlock.FACING).getOpposite());
        final BlockState blockState = level.getBlockState(blockPos);
        if (blockState.getBlock() instanceof PistonBaseBlock && blockState.getValue((Property<Boolean>)PistonBaseBlock.EXTENDED)) {
            level.removeBlock(blockPos, false);
        }
    }
    
    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        if (!level.isClientSide() && level.getBlockEntity(pos) == null) {
            level.removeBlock(pos, false);
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }
    
    @Override
    protected List<ItemStack> getDrops(final BlockState state, final LootParams.Builder params) {
        final PistonMovingBlockEntity blockEntity = this.getBlockEntity(params.getLevel(), BlockPos.containing(params.getParameter(LootContextParams.ORIGIN)));
        return (blockEntity == null) ? Collections.emptyList() : blockEntity.getMovedState().getDrops(params);
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return Shapes.empty();
    }
    
    @Override
    public VoxelShape getCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        final PistonMovingBlockEntity blockEntity = this.getBlockEntity(level, pos);
        return (blockEntity != null) ? blockEntity.getCollisionShape(level, pos) : Shapes.empty();
    }
    
    private PistonMovingBlockEntity getBlockEntity(final BlockGetter level, final BlockPos pos) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        return (blockEntity instanceof PistonMovingBlockEntity) ? ((PistonMovingBlockEntity)blockEntity) : null;
    }
    
    @Override
    protected RenderShape getRenderShape(final BlockState state) {
        return RenderShape.INVISIBLE;
    }
    
    @Override
    protected ItemStack getCloneItemStack(final LevelReader level, final BlockPos pos, final BlockState state, final boolean includeData) {
        return ItemStack.EMPTY;
    }
    
    @Override
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        return ((StateHolder<O, BlockState>)state).setValue(MovingPistonBlock.FACING, rotation.rotate(state.getValue(MovingPistonBlock.FACING)));
    }
    
    @Override
    protected BlockState mirror(final BlockState state, final Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(MovingPistonBlock.FACING)));
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(MovingPistonBlock.FACING, MovingPistonBlock.TYPE);
    }
    
    @Override
    protected boolean isPathfindable(final BlockState state, final PathComputationType pathComputationType) {
        return false;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(MovingPistonBlock::new);
        FACING = DirectionalBlock.FACING;
        TYPE = PistonHeadBlock.TYPE;
    }
}
