// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.redstone;

import net.minecraft.world.level.block.state.StateHolder;
import java.util.Iterator;
import java.util.Set;
import net.minecraft.core.Direction;
import com.google.common.collect.Sets;
import org.bukkit.event.Event;
import org.bukkit.block.Block;
import org.bukkit.event.block.BlockRedstoneEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RedStoneWireBlock;

public class DefaultRedstoneWireEvaluator extends RedstoneWireEvaluator
{
    public DefaultRedstoneWireEvaluator(final RedStoneWireBlock wireBlock) {
        super(wireBlock);
    }
    
    @Override
    public void updatePowerStrength(final Level level, final BlockPos pos, final BlockState state, final Orientation orientation, final boolean updateShape) {
        int i = this.calculateTargetStrength(level, pos);
        final int oldPower = state.getValue((Property<Integer>)RedStoneWireBlock.POWER);
        if (oldPower != i) {
            final BlockRedstoneEvent event = new BlockRedstoneEvent(CraftBlock.at(level, pos), oldPower, i);
            level.getCraftServer().getPluginManager().callEvent(event);
            i = event.getNewCurrent();
        }
        if (oldPower != i) {
            if (level.getBlockState(pos) == state) {
                level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)RedStoneWireBlock.POWER, i), 2);
            }
            final Set<BlockPos> set = (Set<BlockPos>)Sets.newHashSet();
            set.add(pos);
            for (final Direction direction : Direction.VALUES) {
                set.add(pos.relative(direction));
            }
            for (final BlockPos blockPos : set) {
                level.updateNeighborsAt(blockPos, super.wireBlock);
            }
        }
    }
    
    public int calculateTargetStrength(final Level level, final BlockPos pos) {
        final int blockSignal = this.getBlockSignal(level, pos);
        return (blockSignal == 15) ? blockSignal : Math.max(blockSignal, this.getIncomingWireSignal(level, pos));
    }
}
