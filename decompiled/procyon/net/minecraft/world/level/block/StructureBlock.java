// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.StructureMode;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import com.mojang.serialization.MapCodec;

public class StructureBlock extends BaseEntityBlock implements GameMasterBlock
{
    public static final MapCodec<StructureBlock> CODEC;
    public static final EnumProperty<StructureMode> MODE;
    
    public MapCodec<StructureBlock> codec() {
        return StructureBlock.CODEC;
    }
    
    protected StructureBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(StructureBlock.MODE, StructureMode.LOAD));
    }
    
    @Override
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new StructureBlockEntity(pos, state);
    }
    
    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof final StructureBlockEntity structureBlockEntity) {
            return structureBlockEntity.usedBy(player) ? InteractionResult.SUCCESS : InteractionResult.PASS;
        }
        return InteractionResult.PASS;
    }
    
    @Override
    public void setPlacedBy(final Level level, final BlockPos pos, final BlockState state, final LivingEntity placer, final ItemStack stack) {
        if (!level.isClientSide() && placer != null) {
            final BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof final StructureBlockEntity structureBlockEntity) {
                structureBlockEntity.createdBy(placer);
            }
        }
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(StructureBlock.MODE);
    }
    
    @Override
    protected void neighborChanged(final BlockState state, final Level level, final BlockPos pos, final Block neighborBlock, final Orientation orientation, final boolean movedByPiston) {
        if (level instanceof ServerLevel) {
            final BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof final StructureBlockEntity structureBlockEntity) {
                final boolean hasNeighborSignal = level.hasNeighborSignal(pos);
                final boolean isPowered = structureBlockEntity.isPowered();
                if (hasNeighborSignal && !isPowered) {
                    structureBlockEntity.setPowered(true);
                    this.trigger((ServerLevel)level, structureBlockEntity);
                }
                else if (!hasNeighborSignal && isPowered) {
                    structureBlockEntity.setPowered(false);
                }
            }
        }
    }
    
    private void trigger(final ServerLevel level, final StructureBlockEntity blockEntity) {
        switch (blockEntity.getMode()) {
            case SAVE: {
                blockEntity.saveStructure(false);
                break;
            }
            case LOAD: {
                blockEntity.placeStructure(level);
                break;
            }
            case CORNER: {
                blockEntity.unloadStructure();
                break;
            }
        }
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(StructureBlock::new);
        MODE = BlockStateProperties.STRUCTUREBLOCK_MODE;
    }
}
