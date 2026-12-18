// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Contract;

public interface Zombie extends Monster, Ageable
{
    @Deprecated(since = "1.16.2")
    boolean isBaby();
    
    @Deprecated(since = "1.16.2")
    void setBaby(final boolean p0);
    
    @Deprecated(since = "1.10.2", forRemoval = true)
    boolean isVillager();
    
    @Deprecated(since = "1.9", forRemoval = true)
    @Contract("_ -> fail")
    void setVillager(final boolean p0);
    
    @Deprecated(since = "1.10.2", forRemoval = true)
    @Contract("_ -> fail")
    void setVillagerProfession(final Villager.Profession p0);
    
    @Deprecated(since = "1.10.2", forRemoval = true)
    @Nullable
    @Contract("-> null")
    Villager.Profession getVillagerProfession();
    
    boolean isConverting();
    
    int getConversionTime();
    
    void setConversionTime(final int p0);
    
    boolean canBreakDoors();
    
    void setCanBreakDoors(final boolean p0);
    
    boolean isDrowning();
    
    @Deprecated
    void startDrowning(final int p0);
    
    void stopDrowning();
    
    @Deprecated
    void setArmsRaised(final boolean p0);
    
    @Deprecated
    boolean isArmsRaised();
    
    boolean shouldBurnInDay();
    
    void setShouldBurnInDay(final boolean p0);
    
    @Deprecated(since = "1.21.2", forRemoval = true)
    boolean supportsBreakingDoors();
}
