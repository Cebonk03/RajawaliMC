// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.boss.enderdragon.phases;

import com.mojang.logging.LogUtils;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.pathfinder.Node;
import org.bukkit.event.entity.EntityRemoveEvent;
import com.destroystokyo.paper.event.entity.EnderDragonShootFireballEvent;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.projectile.hurtingprojectile.DragonFireball;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.pathfinder.Path;
import org.slf4j.Logger;

public class DragonStrafePlayerPhase extends AbstractDragonPhaseInstance
{
    private static final Logger LOGGER;
    private static final int FIREBALL_CHARGE_AMOUNT = 5;
    private int fireballCharge;
    private Path currentPath;
    private Vec3 targetLocation;
    private LivingEntity attackTarget;
    private boolean holdingPatternClockwise;
    
    public DragonStrafePlayerPhase(final EnderDragon dragon) {
        super(dragon);
    }
    
    @Override
    public void doServerTick(final ServerLevel level) {
        if (this.attackTarget == null) {
            DragonStrafePlayerPhase.LOGGER.warn("Skipping player strafe phase because no player was found");
            super.dragon.getPhaseManager().setPhase(EnderDragonPhase.HOLDING_PATTERN);
        }
        else {
            if (this.currentPath != null && this.currentPath.isDone()) {
                final double x = this.attackTarget.getX();
                final double z = this.attackTarget.getZ();
                final double d = x - super.dragon.getX();
                final double d2 = z - super.dragon.getZ();
                final double squareRoot = Math.sqrt(d * d + d2 * d2);
                final double min = Math.min(0.4000000059604645 + squareRoot / 80.0 - 1.0, 10.0);
                this.targetLocation = new Vec3(x, this.attackTarget.getY() + min, z);
            }
            final double x = (this.targetLocation == null) ? 0.0 : this.targetLocation.distanceToSqr(super.dragon.getX(), super.dragon.getY(), super.dragon.getZ());
            if (x < 100.0 || x > 22500.0) {
                this.findNewTarget();
            }
            final double z = 64.0;
            if (this.attackTarget.distanceToSqr(super.dragon) < 4096.0) {
                if (super.dragon.hasLineOfSight(this.attackTarget)) {
                    ++this.fireballCharge;
                    final Vec3 vec3 = new Vec3(this.attackTarget.getX() - super.dragon.getX(), 0.0, this.attackTarget.getZ() - super.dragon.getZ()).normalize();
                    final Vec3 vec4 = new Vec3(Mth.sin(super.dragon.getYRot() * 0.017453292f), 0.0, -Mth.cos(super.dragon.getYRot() * 0.017453292f)).normalize();
                    final float f = (float)vec4.dot(vec3);
                    float f2 = (float)(Math.acos(f) * 180.0 / 3.1415927410125732);
                    f2 += 0.5f;
                    if (this.fireballCharge >= 5 && f2 >= 0.0f && f2 < 10.0f) {
                        final double squareRoot = 1.0;
                        final Vec3 viewVector = super.dragon.getViewVector(1.0f);
                        final double d3 = super.dragon.head.getX() - viewVector.x * 1.0;
                        final double d4 = super.dragon.head.getY(0.5) + 0.5;
                        final double d5 = super.dragon.head.getZ() - viewVector.z * 1.0;
                        final double d6 = this.attackTarget.getX() - d3;
                        final double d7 = this.attackTarget.getY(0.5) - d4;
                        final double d8 = this.attackTarget.getZ() - d5;
                        final Vec3 vec5 = new Vec3(d6, d7, d8);
                        final DragonFireball dragonFireball = new DragonFireball(level, super.dragon, vec5.normalize());
                        dragonFireball.snapTo(d3, d4, d5, 0.0f, 0.0f);
                        if (new EnderDragonShootFireballEvent((org.bukkit.entity.EnderDragon)super.dragon.getBukkitEntity(), (org.bukkit.entity.DragonFireball)dragonFireball.getBukkitEntity()).callEvent()) {
                            if (!super.dragon.isSilent()) {
                                level.levelEvent(null, 1017, super.dragon.blockPosition(), 0);
                            }
                            level.addFreshEntity(dragonFireball);
                        }
                        else {
                            dragonFireball.discard(null);
                        }
                        this.fireballCharge = 0;
                        if (this.currentPath != null) {
                            while (!this.currentPath.isDone()) {
                                this.currentPath.advance();
                            }
                        }
                        super.dragon.getPhaseManager().setPhase(EnderDragonPhase.HOLDING_PATTERN);
                    }
                }
                else if (this.fireballCharge > 0) {
                    --this.fireballCharge;
                }
            }
            else if (this.fireballCharge > 0) {
                --this.fireballCharge;
            }
        }
    }
    
    private void findNewTarget() {
        if (this.currentPath == null || this.currentPath.isDone()) {
            int i2;
            final int i = i2 = super.dragon.findClosestNode();
            if (super.dragon.getRandom().nextInt(8) == 0) {
                this.holdingPatternClockwise = !this.holdingPatternClockwise;
                i2 = i + 6;
            }
            if (this.holdingPatternClockwise) {
                ++i2;
            }
            else {
                --i2;
            }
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
            if (this.currentPath != null) {
                this.currentPath.advance();
            }
        }
        this.navigateToNextPathNode();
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
    public void begin() {
        this.fireballCharge = 0;
        this.targetLocation = null;
        this.currentPath = null;
        this.attackTarget = null;
    }
    
    public void setTarget(final LivingEntity attackTarget) {
        this.attackTarget = attackTarget;
        final int i = super.dragon.findClosestNode();
        final int i2 = super.dragon.findClosestNode(this.attackTarget.getX(), this.attackTarget.getY(), this.attackTarget.getZ());
        final int blockX = this.attackTarget.getBlockX();
        final int blockZ = this.attackTarget.getBlockZ();
        final double d = blockX - super.dragon.getX();
        final double d2 = blockZ - super.dragon.getZ();
        final double squareRoot = Math.sqrt(d * d + d2 * d2);
        final double min = Math.min(0.4000000059604645 + squareRoot / 80.0 - 1.0, 10.0);
        final int floor = Mth.floor(this.attackTarget.getY() + min);
        final Node node = new Node(blockX, floor, blockZ);
        this.currentPath = super.dragon.findPath(i, i2, node);
        if (this.currentPath != null) {
            this.currentPath.advance();
            this.navigateToNextPathNode();
        }
    }
    
    @Override
    public Vec3 getFlyTargetLocation() {
        return this.targetLocation;
    }
    
    @Override
    public EnderDragonPhase<DragonStrafePlayerPhase> getPhase() {
        return EnderDragonPhase.STRAFE_PLAYER;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
