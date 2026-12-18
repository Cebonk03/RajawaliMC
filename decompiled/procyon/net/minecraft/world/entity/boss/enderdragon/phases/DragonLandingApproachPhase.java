// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.boss.enderdragon.phases;

import net.minecraft.core.Vec3i;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;

public class DragonLandingApproachPhase extends AbstractDragonPhaseInstance
{
    private static final TargetingConditions NEAR_EGG_TARGETING;
    private Path currentPath;
    private Vec3 targetLocation;
    
    public DragonLandingApproachPhase(final EnderDragon dragon) {
        super(dragon);
    }
    
    @Override
    public EnderDragonPhase<DragonLandingApproachPhase> getPhase() {
        return EnderDragonPhase.LANDING_APPROACH;
    }
    
    @Override
    public void begin() {
        this.currentPath = null;
        this.targetLocation = null;
    }
    
    @Override
    public void doServerTick(final ServerLevel level) {
        final double d = (this.targetLocation == null) ? 0.0 : this.targetLocation.distanceToSqr(super.dragon.getX(), super.dragon.getY(), super.dragon.getZ());
        if (d < 100.0 || d > 22500.0 || super.dragon.horizontalCollision || super.dragon.verticalCollision) {
            this.findNewTarget(level);
        }
    }
    
    @Override
    public Vec3 getFlyTargetLocation() {
        return this.targetLocation;
    }
    
    private void findNewTarget(final ServerLevel level) {
        if (this.currentPath == null || this.currentPath.isDone()) {
            final int i = super.dragon.findClosestNode();
            final BlockPos heightmapPos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, super.dragon.getPodium());
            final Player nearestPlayer = level.getNearestPlayer(DragonLandingApproachPhase.NEAR_EGG_TARGETING, super.dragon, heightmapPos.getX(), heightmapPos.getY(), heightmapPos.getZ());
            int i2;
            if (nearestPlayer != null) {
                final Vec3 vec3 = new Vec3(nearestPlayer.getX(), 0.0, nearestPlayer.getZ()).normalize();
                i2 = super.dragon.findClosestNode(-vec3.x * 40.0, 105.0, -vec3.z * 40.0);
            }
            else {
                i2 = super.dragon.findClosestNode(40.0, heightmapPos.getY(), 0.0);
            }
            final Node node = new Node(heightmapPos.getX(), heightmapPos.getY(), heightmapPos.getZ());
            this.currentPath = super.dragon.findPath(i, i2, node);
            if (this.currentPath != null) {
                this.currentPath.advance();
            }
        }
        this.navigateToNextPathNode();
        if (this.currentPath != null && this.currentPath.isDone()) {
            super.dragon.getPhaseManager().setPhase(EnderDragonPhase.LANDING);
        }
    }
    
    private void navigateToNextPathNode() {
        if (this.currentPath != null && !this.currentPath.isDone()) {
            final Vec3i nextNodePos = this.currentPath.getNextNodePos();
            this.currentPath.advance();
            final double d = nextNodePos.getX();
            final double d2 = nextNodePos.getZ();
            double d3;
            do {
                d3 = nextNodePos.getY() + super.dragon.getRandom().nextFloat() * 20.0f;
            } while (d3 < nextNodePos.getY());
            this.targetLocation = new Vec3(d, d3, d2);
        }
    }
    
    static {
        NEAR_EGG_TARGETING = TargetingConditions.forCombat().ignoreLineOfSight();
    }
}
