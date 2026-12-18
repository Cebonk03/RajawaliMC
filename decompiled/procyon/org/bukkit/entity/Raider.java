// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.NotNull;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.jetbrains.annotations.Nullable;
import org.bukkit.Raid;

public interface Raider extends Monster
{
    void setRaid(@Nullable final Raid p0);
    
    @Nullable
    Raid getRaid();
    
    int getWave();
    
    void setWave(final int p0);
    
    @Nullable
    Block getPatrolTarget();
    
    void setPatrolTarget(@Nullable final Block p0);
    
    boolean isPatrolLeader();
    
    void setPatrolLeader(final boolean p0);
    
    boolean isCanJoinRaid();
    
    void setCanJoinRaid(final boolean p0);
    
    int getTicksOutsideRaid();
    
    void setTicksOutsideRaid(final int p0);
    
    boolean isCelebrating();
    
    void setCelebrating(final boolean p0);
    
    @NotNull
    Sound getCelebrationSound();
}
