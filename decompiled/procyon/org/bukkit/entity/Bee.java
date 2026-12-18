// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.NotNull;
import net.kyori.adventure.util.TriState;
import org.jetbrains.annotations.Nullable;
import org.bukkit.Location;

public interface Bee extends Animals
{
    @Nullable
    Location getHive();
    
    void setHive(@Nullable final Location p0);
    
    @Nullable
    Location getFlower();
    
    void setFlower(@Nullable final Location p0);
    
    boolean hasNectar();
    
    void setHasNectar(final boolean p0);
    
    boolean hasStung();
    
    void setHasStung(final boolean p0);
    
    int getAnger();
    
    void setAnger(final int p0);
    
    int getCannotEnterHiveTicks();
    
    void setCannotEnterHiveTicks(final int p0);
    
    void setRollingOverride(@NotNull final TriState p0);
    
    @NotNull
    TriState getRollingOverride();
    
    boolean isRolling();
    
    void setCropsGrownSincePollination(final int p0);
    
    int getCropsGrownSincePollination();
    
    void setTicksSincePollination(final int p0);
    
    int getTicksSincePollination();
    
    void setTimeSinceSting(final int p0);
    
    int getTimeSinceSting();
}
