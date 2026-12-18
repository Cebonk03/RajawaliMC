// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.boss.enderdragon.phases;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.core.Vec3i;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.core.Position;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;

public class DragonHoldingPatternPhase extends AbstractDragonPhaseInstance
{
    private static final TargetingConditions NEW_TARGET_TARGETING;
    private Path currentPath;
    private Vec3 targetLocation;
    private boolean clockwise;
    
    public DragonHoldingPatternPhase(final EnderDragon dragon) {
        super(dragon);
    }
    
    @Override
    public EnderDragonPhase<DragonHoldingPatternPhase> getPhase() {
        return EnderDragonPhase.HOLDING_PATTERN;
    }
    
    @Override
    public void doServerTick(final ServerLevel level) {
        final double d = (this.targetLocation == null) ? 0.0 : this.targetLocation.distanceToSqr(super.dragon.getX(), super.dragon.getY(), super.dragon.getZ());
        if (d < 100.0 || d > 22500.0 || super.dragon.horizontalCollision || super.dragon.verticalCollision) {
            this.findNewTarget(level);
        }
    }
    
    @Override
    public void begin() {
        this.currentPath = null;
        this.targetLocation = null;
    }
    
    @Override
    public Vec3 getFlyTargetLocation() {
        return this.targetLocation;
    }
    
    private void findNewTarget(final ServerLevel level) {
        if (this.currentPath != null && this.currentPath.isDone()) {
            final BlockPos heightmapPos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, super.dragon.getPodium());
            final int i = (super.dragon.getDragonFight() == null) ? 0 : super.dragon.getDragonFight().getCrystalsAlive();
            if (super.dragon.getRandom().nextInt(i + 3) == 0) {
                super.dragon.getPhaseManager().setPhase(EnderDragonPhase.LANDING_APPROACH);
                return;
            }
            final Player nearestPlayer = level.getNearestPlayer(DragonHoldingPatternPhase.NEW_TARGET_TARGETING, super.dragon, heightmapPos.getX(), heightmapPos.getY(), heightmapPos.getZ());
            double d;
            if (nearestPlayer != null) {
                d = heightmapPos.distToCenterSqr(nearestPlayer.position()) / 512.0;
            }
            else {
                d = 64.0;
            }
            if (nearestPlayer != null && (super.dragon.getRandom().nextInt((int)(d + 2.0)) == 0 || super.dragon.getRandom().nextInt(i + 2) == 0)) {
                this.strafePlayer(nearestPlayer);
                return;
            }
        }
        if (this.currentPath == null || this.currentPath.isDone()) {
            int ix;
            final int i2 = ix = super.dragon.findClosestNode();
            if (super.dragon.getRandom().nextInt(8) == 0) {
                this.clockwise = !this.clockwise;
                ix = i2 + 6;
            }
            if (this.clockwise) {
                ++ix;
            }
            else {
                --ix;
            }
            if (super.dragon.getDragonFight() != null && super.dragon.getDragonFight().getCrystalsAlive() >= 0) {
                ix %= 12;
                if (ix < 0) {
                    ix += 12;
                }
            }
            else {
                ix -= 12;
                ix &= 0x7;
                ix += 12;
            }
            this.currentPath = super.dragon.findPath(i2, ix, null);
            if (this.currentPath != null) {
                this.currentPath.advance();
            }
        }
        this.navigateToNextPathNode();
    }
    
    private void strafePlayer(final Player player) {
        super.dragon.getPhaseManager().setPhase(EnderDragonPhase.STRAFE_PLAYER);
        super.dragon.getPhaseManager().getPhase(EnderDragonPhase.STRAFE_PLAYER).setTarget(player);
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
    
    @Override
    public void onCrystalDestroyed(final EndCrystal crystal, final BlockPos pos, final DamageSource damageSource, final Player player) {
        if (player != null && super.dragon.canAttack(player)) {
            this.strafePlayer(player);
        }
    }
    
    static {
        NEW_TARGET_TARGETING = TargetingConditions.forCombat().ignoreLineOfSight();
    }
}
