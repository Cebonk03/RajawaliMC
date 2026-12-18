// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import com.mojang.serialization.MapCodec;

public class RedstoneLampBlock extends Block
{
    public static final MapCodec<RedstoneLampBlock> CODEC;
    public static final BooleanProperty LIT;
    
    public MapCodec<RedstoneLampBlock> codec() {
        return RedstoneLampBlock.CODEC;
    }
    
    public RedstoneLampBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)this.defaultBlockState()).setValue((Property<Comparable>)RedstoneLampBlock.LIT, false));
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return ((StateHolder<O, BlockState>)this.defaultBlockState()).setValue((Property<Comparable>)RedstoneLampBlock.LIT, context.getLevel().hasNeighborSignal(context.getClickedPos()));
    }
    
    @Override
    protected void neighborChanged(final BlockState state, final Level level, final BlockPos pos, final Block neighborBlock, final Orientation orientation, final boolean movedByPiston) {
        if (!level.isClientSide()) {
            final boolean litValue = state.getValue((Property<Boolean>)RedstoneLampBlock.LIT);
            if (litValue != level.hasNeighborSignal(pos)) {
                if (litValue) {
                    level.scheduleTick(pos, this, 4);
                }
                else {
                    if (CraftEventFactory.callRedstoneChange(level, pos, 0, 15).getNewCurrent() != 15) {
                        return;
                    }
                    level.setBlock(pos, ((StateHolder<O, BlockState>)state).cycle((Property<Comparable>)RedstoneLampBlock.LIT), 2);
                }
            }
        }
    }
    
    @Override
    protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (state.getValue((Property<Boolean>)RedstoneLampBlock.LIT) && !level.hasNeighborSignal(pos)) {
            if (CraftEventFactory.callRedstoneChange(level, pos, 15, 0).getNewCurrent() != 0) {
                return;
            }
            level.setBlock(pos, ((StateHolder<O, BlockState>)state).cycle((Property<Comparable>)RedstoneLampBlock.LIT), 2);
        }
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(RedstoneLampBlock.LIT);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(RedstoneLampBlock::new);
        LIT = RedstoneTorchBlock.LIT;
    }
}
