// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import org.bukkit.block.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BellBlock;
import org.bukkit.craftbukkit.entity.CraftEntity;
import com.google.common.base.Preconditions;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Bell;
import net.minecraft.world.level.block.entity.BellBlockEntity;

public class CraftBell extends CraftBlockEntityState<BellBlockEntity> implements Bell
{
    public CraftBell(final World world, final BellBlockEntity blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftBell(final CraftBell state, final Location location) {
        super(state, location);
    }
    
    @Override
    public boolean ring(final Entity entity, final BlockFace direction) {
        Preconditions.checkArgument(direction == null || direction.isCartesian(), "direction must be cartesian, given %s", direction);
        final BlockEntity blockEntity = this.getBlockEntityFromWorld();
        if (blockEntity == null) {
            return false;
        }
        final net.minecraft.world.entity.Entity nmsEntity = (entity != null) ? ((CraftEntity)entity).getHandle() : null;
        return ((BellBlock)Blocks.BELL).attemptToRing(nmsEntity, super.world.getHandle(), this.getPosition(), CraftBlock.blockFaceToNotch(direction));
    }
    
    @Override
    public boolean isShaking() {
        return this.getSnapshot().shaking;
    }
    
    @Override
    public int getShakingTicks() {
        return this.getSnapshot().ticks;
    }
    
    @Override
    public boolean isResonating() {
        return this.getSnapshot().resonating;
    }
    
    @Override
    public int getResonatingTicks() {
        return this.isResonating() ? this.getSnapshot().ticks : 0;
    }
    
    @Override
    public CraftBell copy() {
        return new CraftBell(this, null);
    }
    
    @Override
    public CraftBell copy(final Location location) {
        return new CraftBell(this, location);
    }
}
