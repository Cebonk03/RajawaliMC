// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.boss.enderdragon.phases;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;

public class DragonSittingScanningPhase extends AbstractDragonSittingPhase
{
    private static final int SITTING_SCANNING_IDLE_TICKS = 100;
    private static final int SITTING_ATTACK_Y_VIEW_RANGE = 10;
    private static final int SITTING_ATTACK_VIEW_RANGE = 20;
    private static final int SITTING_CHARGE_VIEW_RANGE = 150;
    private static final TargetingConditions CHARGE_TARGETING;
    private final TargetingConditions scanTargeting;
    private int scanningTime;
    
    public DragonSittingScanningPhase(final EnderDragon dragon) {
        super(dragon);
        this.scanTargeting = TargetingConditions.forCombat().range(20.0).selector((entity, level) -> Math.abs(entity.getY() - dragon.getY()) <= 10.0);
    }
    
    @Override
    public void doServerTick(final ServerLevel level) {
        ++this.scanningTime;
        LivingEntity nearestPlayer = level.getNearestPlayer(this.scanTargeting, super.dragon, super.dragon.getX(), super.dragon.getY(), super.dragon.getZ());
        if (nearestPlayer != null) {
            if (this.scanningTime > 25) {
                super.dragon.getPhaseManager().setPhase(EnderDragonPhase.SITTING_ATTACKING);
            }
            else {
                final Vec3 vec3 = new Vec3(nearestPlayer.getX() - super.dragon.getX(), 0.0, nearestPlayer.getZ() - super.dragon.getZ()).normalize();
                final Vec3 vec4 = new Vec3(Mth.sin(super.dragon.getYRot() * 0.017453292f), 0.0, -Mth.cos(super.dragon.getYRot() * 0.017453292f)).normalize();
                final float f = (float)vec4.dot(vec3);
                final float f2 = (float)(Math.acos(f) * 180.0 / 3.1415927410125732) + 0.5f;
                if (f2 < 0.0f || f2 > 10.0f) {
                    final double d = nearestPlayer.getX() - super.dragon.head.getX();
                    final double d2 = nearestPlayer.getZ() - super.dragon.head.getZ();
                    final double d3 = Mth.clamp(Mth.wrapDegrees(180.0 - Mth.atan2(d, d2) * 180.0 / 3.1415927410125732 - super.dragon.getYRot()), -100.0, 100.0);
                    final EnderDragon dragon = super.dragon;
                    dragon.yRotA *= 0.8f;
                    final float f4;
                    float f3 = f4 = (float)Math.sqrt(d * d + d2 * d2) + 1.0f;
                    if (f3 > 40.0f) {
                        f3 = 40.0f;
                    }
                    final EnderDragon dragon2 = super.dragon;
                    dragon2.yRotA += (float)d3 * (0.7f / f3 / f4);
                    super.dragon.setYRot(super.dragon.getYRot() + super.dragon.yRotA);
                }
            }
        }
        else if (this.scanningTime >= 100) {
            nearestPlayer = level.getNearestPlayer(DragonSittingScanningPhase.CHARGE_TARGETING, super.dragon, super.dragon.getX(), super.dragon.getY(), super.dragon.getZ());
            super.dragon.getPhaseManager().setPhase(EnderDragonPhase.TAKEOFF);
            if (nearestPlayer != null) {
                super.dragon.getPhaseManager().setPhase(EnderDragonPhase.CHARGING_PLAYER);
                super.dragon.getPhaseManager().getPhase(EnderDragonPhase.CHARGING_PLAYER).setTarget(new Vec3(nearestPlayer.getX(), nearestPlayer.getY(), nearestPlayer.getZ()));
            }
        }
    }
    
    @Override
    public void begin() {
        this.scanningTime = 0;
    }
    
    @Override
    public EnderDragonPhase<DragonSittingScanningPhase> getPhase() {
        return EnderDragonPhase.SITTING_SCANNING;
    }
    
    static {
        CHARGE_TARGETING = TargetingConditions.forCombat().range(150.0);
    }
}
