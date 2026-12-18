// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.bukkit.Location;
import org.jetbrains.annotations.Nullable;
import org.bukkit.boss.DragonBattle;
import org.jetbrains.annotations.NotNull;

public interface EnderDragon extends ComplexLivingEntity, Boss, Mob, Enemy
{
    @NotNull
    Phase getPhase();
    
    void setPhase(@NotNull final Phase p0);
    
    @Nullable
    DragonBattle getDragonBattle();
    
    int getDeathAnimationTicks();
    
    @NotNull
    Location getPodium();
    
    void setPodium(@Nullable final Location p0);
    
    public enum Phase
    {
        CIRCLING, 
        STRAFING, 
        FLY_TO_PORTAL, 
        LAND_ON_PORTAL, 
        LEAVE_PORTAL, 
        BREATH_ATTACK, 
        SEARCH_FOR_BREATH_ATTACK_TARGET, 
        ROAR_BEFORE_ATTACK, 
        CHARGE_PLAYER, 
        DYING, 
        HOVER;
    }
}
