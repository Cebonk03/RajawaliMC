// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.boss.enderdragon.phases;

import net.minecraft.core.Vec3i;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.pathfinder.Path;

public class DragonTakeoffPhase extends AbstractDragonPhaseInstance
{
    private boolean firstTick;
    private Path currentPath;
    private Vec3 targetLocation;
    
    public DragonTakeoffPhase(final EnderDragon dragon) {
        super(dragon);
    }
    
    @Override
    public void doServerTick(final ServerLevel level) {
        if (!this.firstTick && this.currentPath != null) {
            final BlockPos heightmapPos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, super.dragon.getPodium());
            if (!heightmapPos.closerToCenterThan(super.dragon.position(), 10.0)) {
                super.dragon.getPhaseManager().setPhase(EnderDragonPhase.HOLDING_PATTERN);
            }
        }
        else {
            this.firstTick = false;
            this.findNewTarget();
        }
    }
    
    @Override
    public void begin() {
        this.firstTick = true;
        this.currentPath = null;
        this.targetLocation = null;
    }
    
    private void findNewTarget() {
        final int i = super.dragon.findClosestNode();
        final Vec3 headLookVector = super.dragon.getHeadLookVector(1.0f);
        int i2 = super.dragon.findClosestNode(-headLookVector.x * 40.0, 105.0, -headLookVector.z * 40.0);
        if (super.dragon.getDragonFight() != null && super.dragon.getDragonFight().getCrystalsAlive() > 0) {
            i2 %= 12;
            if (i2 < 0) {
                i2 += 12;
            }
        }
        else {
            i2 -= 12;
            i2 &= 0x7;
            i2 += 12;
        }
        this.currentPath = super.dragon.findPath(i, i2, null);
        this.navigateToNextPathNode();
    }
    
    private void navigateToNextPathNode() {
        if (this.currentPath != null) {
            this.currentPath.advance();
            if (!this.currentPath.isDone()) {
                final Vec3i nextNodePos = this.currentPath.getNextNodePos();
                this.currentPath.advance();
                double d;
                do {
                    d = nextNodePos.getY() + super.dragon.getRandom().nextFloat() * 20.0f;
                } while (d < nextNodePos.getY());
                this.targetLocation = new Vec3(nextNodePos.getX(), d, nextNodePos.getZ());
            }
        }
    }
    
    @Override
    public Vec3 getFlyTargetLocation() {
        return this.targetLocation;
    }
    
    @Override
    public EnderDragonPhase<DragonTakeoffPhase> getPhase() {
        return EnderDragonPhase.TAKEOFF;
    }
}
