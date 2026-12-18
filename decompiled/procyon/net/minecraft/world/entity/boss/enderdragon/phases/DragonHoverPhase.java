// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.boss.enderdragon.phases;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.phys.Vec3;

public class DragonHoverPhase extends AbstractDragonPhaseInstance
{
    private Vec3 targetLocation;
    
    public DragonHoverPhase(final EnderDragon dragon) {
        super(dragon);
    }
    
    @Override
    public void doServerTick(final ServerLevel level) {
        if (this.targetLocation == null) {
            this.targetLocation = super.dragon.position();
        }
    }
    
    @Override
    public boolean isSitting() {
        return true;
    }
    
    @Override
    public void begin() {
        this.targetLocation = null;
    }
    
    @Override
    public float getFlySpeed() {
        return 1.0f;
    }
    
    @Override
    public Vec3 getFlyTargetLocation() {
        return this.targetLocation;
    }
    
    @Override
    public EnderDragonPhase<DragonHoverPhase> getPhase() {
        return EnderDragonPhase.HOVERING;
    }
}
