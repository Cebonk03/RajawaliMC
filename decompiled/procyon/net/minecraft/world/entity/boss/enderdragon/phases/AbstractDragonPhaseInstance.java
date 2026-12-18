// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.boss.enderdragon.phases;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;

public abstract class AbstractDragonPhaseInstance implements DragonPhaseInstance
{
    protected final EnderDragon dragon;
    
    public AbstractDragonPhaseInstance(final EnderDragon dragon) {
        this.dragon = dragon;
    }
    
    @Override
    public boolean isSitting() {
        return false;
    }
    
    @Override
    public void doClientTick() {
    }
    
    @Override
    public void doServerTick(final ServerLevel level) {
    }
    
    @Override
    public void onCrystalDestroyed(final EndCrystal crystal, final BlockPos pos, final DamageSource damageSource, final Player player) {
    }
    
    @Override
    public void begin() {
    }
    
    @Override
    public void end() {
    }
    
    @Override
    public float getFlySpeed() {
        return 0.6f;
    }
    
    @Override
    public Vec3 getFlyTargetLocation() {
        return null;
    }
    
    @Override
    public float onHurt(final DamageSource damageSource, final float amount) {
        return amount;
    }
    
    @Override
    public float getTurnSpeed() {
        final float f = (float)this.dragon.getDeltaMovement().horizontalDistance() + 1.0f;
        final float min = Math.min(f, 40.0f);
        return 0.7f / min / f;
    }
}
