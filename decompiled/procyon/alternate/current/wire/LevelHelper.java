// 
// Decompiled by Procyon v0.6.0
// 

package alternate.current.wire;

import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.block.state.BlockState;
import org.bukkit.event.Event;
import org.bukkit.block.Block;
import org.bukkit.event.block.BlockRedstoneEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

class LevelHelper
{
    static int doRedstoneEvent(final ServerLevel level, final BlockPos pos, final int prevPower, final int newPower) {
        final BlockRedstoneEvent event = new BlockRedstoneEvent(CraftBlock.at(level, pos), prevPower, newPower);
        level.getCraftServer().getPluginManager().callEvent(event);
        return event.getNewCurrent();
    }
    
    static boolean setWireState(final ServerLevel level, final BlockPos pos, final BlockState state, final boolean updateNeighborShapes) {
        final int y = pos.getY();
        if (y < level.getMinY() || y > level.getMaxY()) {
            return false;
        }
        final int x = pos.getX();
        final int z = pos.getZ();
        final int index = level.getSectionIndex(y);
        final ChunkAccess chunk = level.getChunk(x >> 4, z >> 4, ChunkStatus.FULL, true);
        final LevelChunkSection section = chunk.getSections()[index];
        if (section == null) {
            return false;
        }
        final BlockState prevState = section.setBlockState(x & 0xF, y & 0xF, z & 0xF, state);
        if (state == prevState) {
            return false;
        }
        level.getChunkSource().blockChanged(pos);
        chunk.markUnsaved();
        if (updateNeighborShapes) {
            prevState.updateIndirectNeighbourShapes(level, pos, 2);
            state.updateNeighbourShapes(level, pos, 2);
            state.updateIndirectNeighbourShapes(level, pos, 2);
        }
        return true;
    }
}
