// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.navigation;

import net.minecraft.core.Position;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Mob;
import net.minecraft.core.BlockPos;

public class WallClimberNavigation extends GroundPathNavigation
{
    private BlockPos pathToPosition;
    
    public WallClimberNavigation(final Mob mob, final Level level) {
        super(mob, level);
    }
    
    @Override
    public Path createPath(final BlockPos pos, final Entity entity, final int reachRange) {
        this.pathToPosition = pos;
        return super.createPath(pos, entity, reachRange);
    }
    
    @Override
    public Path createPath(final Entity entity, final int reachRange) {
        this.pathToPosition = entity.blockPosition();
        return super.createPath(entity, reachRange);
    }
    
    @Override
    public boolean moveTo(final Entity entity, final double speedModifier) {
        final Path path = this.createPath(entity, 0);
        if (path != null) {
            return this.moveTo(path, speedModifier);
        }
        this.pathToPosition = entity.blockPosition();
        super.speedModifier = speedModifier;
        return true;
    }
    
    @Override
    public void tick() {
        if (!this.isDone()) {
            super.tick();
        }
        else if (this.pathToPosition != null) {
            if (!this.pathToPosition.closerToCenterThan(super.mob.position(), super.mob.getBbWidth()) && (super.mob.getY() <= this.pathToPosition.getY() || !BlockPos.containing(this.pathToPosition.getX(), super.mob.getY(), this.pathToPosition.getZ()).closerToCenterThan(super.mob.position(), super.mob.getBbWidth()))) {
                super.mob.getMoveControl().setWantedPosition(this.pathToPosition.getX(), this.pathToPosition.getY(), this.pathToPosition.getZ(), super.speedModifier);
            }
            else {
                this.pathToPosition = null;
            }
        }
    }
}
