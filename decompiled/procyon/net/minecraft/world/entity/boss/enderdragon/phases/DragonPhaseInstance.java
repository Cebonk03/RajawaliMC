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

public interface DragonPhaseInstance
{
    boolean isSitting();
    
    void doClientTick();
    
    void doServerTick(final ServerLevel p0);
    
    void onCrystalDestroyed(final EndCrystal p0, final BlockPos p1, final DamageSource p2, final Player p3);
    
    void begin();
    
    void end();
    
    float getFlySpeed();
    
    float getTurnSpeed();
    
    EnderDragonPhase<? extends DragonPhaseInstance> getPhase();
    
    Vec3 getFlyTargetLocation();
    
    float onHurt(final DamageSource p0, final float p1);
}
