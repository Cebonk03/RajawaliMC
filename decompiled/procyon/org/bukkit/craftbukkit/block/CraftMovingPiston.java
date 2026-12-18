// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import org.bukkit.block.BlockState;
import org.bukkit.block.BlockFace;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.bukkit.block.data.BlockData;
import org.bukkit.Location;
import org.bukkit.World;
import io.papermc.paper.block.MovingPiston;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;

public class CraftMovingPiston extends CraftBlockEntityState<PistonMovingBlockEntity> implements MovingPiston
{
    public CraftMovingPiston(final World world, final PistonMovingBlockEntity blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftMovingPiston(final CraftMovingPiston state, final Location location) {
        super(state, location);
    }
    
    @Override
    public CraftMovingPiston copy() {
        return new CraftMovingPiston(this, null);
    }
    
    @Override
    public CraftMovingPiston copy(final Location location) {
        return new CraftMovingPiston(this, location);
    }
    
    @Override
    public BlockData getMovingBlock() {
        return CraftBlockData.fromData(this.getBlockEntity().getMovedState());
    }
    
    @Override
    public BlockFace getDirection() {
        return CraftBlock.notchToBlockFace(this.getBlockEntity().getDirection());
    }
    
    @Override
    public boolean isExtending() {
        return this.getBlockEntity().isExtending();
    }
    
    @Override
    public boolean isPistonHead() {
        return this.getBlockEntity().isSourcePiston();
    }
}
