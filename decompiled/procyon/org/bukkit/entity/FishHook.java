// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.bukkit.inventory.EquipmentSlot;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface FishHook extends Projectile
{
    int getMinWaitTime();
    
    void setMinWaitTime(final int p0);
    
    int getMaxWaitTime();
    
    void setMaxWaitTime(final int p0);
    
    void setWaitTime(final int p0, final int p1);
    
    int getMinLureTime();
    
    void setMinLureTime(final int p0);
    
    int getMaxLureTime();
    
    void setMaxLureTime(final int p0);
    
    void setLureTime(final int p0, final int p1);
    
    float getMinLureAngle();
    
    void setMinLureAngle(final float p0);
    
    float getMaxLureAngle();
    
    void setMaxLureAngle(final float p0);
    
    void setLureAngle(final float p0, final float p1);
    
    boolean getApplyLure();
    
    void setApplyLure(final boolean p0);
    
    @Deprecated(since = "1.9.2", forRemoval = true)
    double getBiteChance();
    
    @Deprecated(since = "1.9.2", forRemoval = true)
    void setBiteChance(final double p0) throws IllegalArgumentException;
    
    boolean isInOpenWater();
    
    @Nullable
    Entity getHookedEntity();
    
    void setHookedEntity(@Nullable final Entity p0);
    
    boolean pullHookedEntity();
    
    boolean isSkyInfluenced();
    
    void setSkyInfluenced(final boolean p0);
    
    boolean isRainInfluenced();
    
    void setRainInfluenced(final boolean p0);
    
    @NotNull
    HookState getState();
    
    int getWaitTime();
    
    void setWaitTime(final int p0);
    
    int getTimeUntilBite();
    
    void setTimeUntilBite(final int p0) throws IllegalArgumentException;
    
    void resetFishingState();
    
    int retrieve(@NotNull final EquipmentSlot p0);
    
    public enum HookState
    {
        UNHOOKED, 
        HOOKED_ENTITY, 
        BOBBING;
    }
}
