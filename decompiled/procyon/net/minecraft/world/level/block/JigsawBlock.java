// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.core.FrontAndTop;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import com.mojang.serialization.MapCodec;

public class JigsawBlock extends Block implements EntityBlock, GameMasterBlock
{
    public static final MapCodec<JigsawBlock> CODEC;
    public static final EnumProperty<FrontAndTop> ORIENTATION;
    
    public MapCodec<JigsawBlock> codec() {
        return JigsawBlock.CODEC;
    }
    
    protected JigsawBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(JigsawBlock.ORIENTATION, FrontAndTop.NORTH_UP));
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(JigsawBlock.ORIENTATION);
    }
    
    @Override
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        return ((StateHolder<O, BlockState>)state).setValue(JigsawBlock.ORIENTATION, rotation.rotation().rotate(state.getValue(JigsawBlock.ORIENTATION)));
    }
    
    @Override
    protected BlockState mirror(final BlockState state, final Mirror mirror) {
        return ((StateHolder<O, BlockState>)state).setValue(JigsawBlock.ORIENTATION, mirror.rotation().rotate(state.getValue(JigsawBlock.ORIENTATION)));
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final Direction clickedFace = context.getClickedFace();
        Direction opposite;
        if (clickedFace.getAxis() == Direction.Axis.Y) {
            opposite = context.getHorizontalDirection().getOpposite();
        }
        else {
            opposite = Direction.UP;
        }
        return ((StateHolder<O, BlockState>)this.defaultBlockState()).setValue(JigsawBlock.ORIENTATION, FrontAndTop.fromFrontAndTop(clickedFace, opposite));
    }
    
    @Override
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new JigsawBlockEntity(pos, state);
    }
    
    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof JigsawBlockEntity && player.canUseGameMasterBlocks()) {
            player.openJigsawBlock((JigsawBlockEntity)blockEntity);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
    
    public static boolean canAttach(final StructureTemplate.JigsawBlockInfo parent, final StructureTemplate.JigsawBlockInfo child) {
        final Direction frontFacing = getFrontFacing(parent.info().state());
        final Direction frontFacing2 = getFrontFacing(child.info().state());
        final Direction topFacing = getTopFacing(parent.info().state());
        final Direction topFacing2 = getTopFacing(child.info().state());
        final JigsawBlockEntity.JointType jointType = parent.jointType();
        final boolean flag = jointType == JigsawBlockEntity.JointType.ROLLABLE;
        return frontFacing == frontFacing2.getOpposite() && (flag || topFacing == topFacing2) && parent.target().equals(child.name());
    }
    
    public static Direction getFrontFacing(final BlockState state) {
        return state.getValue(JigsawBlock.ORIENTATION).front();
    }
    
    public static Direction getTopFacing(final BlockState state) {
        return state.getValue(JigsawBlock.ORIENTATION).top();
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(JigsawBlock::new);
        ORIENTATION = BlockStateProperties.ORIENTATION;
    }
}
