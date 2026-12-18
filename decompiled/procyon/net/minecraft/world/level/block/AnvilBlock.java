// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.MenuProvider;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.Map;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import com.mojang.serialization.MapCodec;

public class AnvilBlock extends FallingBlock
{
    public static final MapCodec<AnvilBlock> CODEC;
    public static final EnumProperty<Direction> FACING;
    private static final Map<Direction.Axis, VoxelShape> SHAPES;
    private static final Component CONTAINER_TITLE;
    private static final float FALL_DAMAGE_PER_DISTANCE = 2.0f;
    private static final int FALL_DAMAGE_MAX = 40;
    
    public MapCodec<AnvilBlock> codec() {
        return AnvilBlock.CODEC;
    }
    
    public AnvilBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(AnvilBlock.FACING, Direction.NORTH));
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return ((StateHolder<O, BlockState>)this.defaultBlockState()).setValue(AnvilBlock.FACING, context.getHorizontalDirection().getClockWise());
    }
    
    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        if (!level.isClientSide() && player.openMenu(state.getMenuProvider(level, pos)).isPresent()) {
            player.awardStat(Stats.INTERACT_WITH_ANVIL);
        }
        return InteractionResult.SUCCESS;
    }
    
    @Override
    public MenuProvider getMenuProvider(final BlockState state, final Level level, final BlockPos pos) {
        return new SimpleMenuProvider((containerId, inventory, player) -> new AnvilMenu(containerId, inventory, ContainerLevelAccess.create(level, pos)), AnvilBlock.CONTAINER_TITLE);
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return AnvilBlock.SHAPES.get(state.getValue(AnvilBlock.FACING).getAxis());
    }
    
    @Override
    protected void falling(final FallingBlockEntity fallingEntity) {
        fallingEntity.setHurtsEntities(2.0f, 40);
    }
    
    @Override
    public void onLand(final Level level, final BlockPos pos, final BlockState state, final BlockState replaceableState, final FallingBlockEntity fallingBlock) {
        if (!fallingBlock.isSilent()) {
            level.levelEvent(1031, pos, 0);
        }
    }
    
    @Override
    public void onBrokenAfterFall(final Level level, final BlockPos pos, final FallingBlockEntity fallingBlock) {
        if (!fallingBlock.isSilent()) {
            level.levelEvent(1029, pos, 0);
        }
    }
    
    @Override
    public DamageSource getFallDamageSource(final Entity entity) {
        return entity.damageSources().anvil(entity);
    }
    
    public static BlockState damage(final BlockState state) {
        if (state.is(Blocks.ANVIL)) {
            return ((StateHolder<O, BlockState>)Blocks.CHIPPED_ANVIL.defaultBlockState()).setValue(AnvilBlock.FACING, (Direction)state.getValue((Property<V>)AnvilBlock.FACING));
        }
        return state.is(Blocks.CHIPPED_ANVIL) ? ((StateHolder<O, BlockState>)Blocks.DAMAGED_ANVIL.defaultBlockState()).setValue(AnvilBlock.FACING, (Direction)state.getValue((Property<V>)AnvilBlock.FACING)) : null;
    }
    
    @Override
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        return ((StateHolder<O, BlockState>)state).setValue(AnvilBlock.FACING, rotation.rotate(state.getValue(AnvilBlock.FACING)));
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AnvilBlock.FACING);
    }
    
    @Override
    protected boolean isPathfindable(final BlockState state, final PathComputationType pathComputationType) {
        return false;
    }
    
    @Override
    public int getDustColor(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return state.getMapColor(level, pos).col;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(AnvilBlock::new);
        FACING = HorizontalDirectionalBlock.FACING;
        SHAPES = Shapes.rotateHorizontalAxis(Shapes.or(Block.column(12.0, 0.0, 4.0), Block.column(8.0, 10.0, 4.0, 5.0), Block.column(4.0, 8.0, 5.0, 10.0), Block.column(10.0, 16.0, 10.0, 16.0)));
        CONTAINER_TITLE = Component.translatable("container.repair");
    }
}
