// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.boss.enderdragon.phases;

import com.mojang.logging.LogUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

public class DragonChargePlayerPhase extends AbstractDragonPhaseInstance
{
    private static final Logger LOGGER;
    private static final int CHARGE_RECOVERY_TIME = 10;
    private Vec3 targetLocation;
    private int timeSinceCharge;
    
    public DragonChargePlayerPhase(final EnderDragon dragon) {
        super(dragon);
    }
    
    @Override
    public void doServerTick(final ServerLevel level) {
        if (this.targetLocation == null) {
            DragonChargePlayerPhase.LOGGER.warn("Aborting charge player as no target was set.");
            super.dragon.getPhaseManager().setPhase(EnderDragonPhase.HOLDING_PATTERN);
        }
        else if (this.timeSinceCharge > 0 && this.timeSinceCharge++ >= 10) {
            super.dragon.getPhaseManager().setPhase(EnderDragonPhase.HOLDING_PATTERN);
        }
        else {
            final double d = this.targetLocation.distanceToSqr(super.dragon.getX(), super.dragon.getY(), super.dragon.getZ());
            if (d < 100.0 || d > 22500.0 || super.dragon.horizontalCollision || super.dragon.verticalCollision) {
                ++this.timeSinceCharge;
            }
        }
    }
    
    @Override
    public void begin() {
        this.targetLocation = null;
        this.timeSinceCharge = 0;
    }
    
    public void setTarget(final Vec3 targetLocation) {
        this.targetLocation = targetLocation;
    }
    
    @Override
    public float getFlySpeed() {
        return 3.0f;
    }
    
    @Override
    public Vec3 getFlyTargetLocation() {
        return this.targetLocation;
    }
    
    @Override
    public EnderDragonPhase<DragonChargePlayerPhase> getPhase() {
        return EnderDragonPhase.CHARGING_PLAYER;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
