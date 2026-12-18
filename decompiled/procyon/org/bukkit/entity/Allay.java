// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.Location;
import org.bukkit.inventory.InventoryHolder;

public interface Allay extends Creature, InventoryHolder
{
    boolean canDuplicate();
    
    void setCanDuplicate(final boolean p0);
    
    long getDuplicationCooldown();
    
    void setDuplicationCooldown(final long p0);
    
    void resetDuplicationCooldown();
    
    boolean isDancing();
    
    void startDancing(@NotNull final Location p0);
    
    void startDancing();
    
    void stopDancing();
    
    @Nullable
    Allay duplicateAllay();
    
    @Nullable
    Location getJukebox();
}
