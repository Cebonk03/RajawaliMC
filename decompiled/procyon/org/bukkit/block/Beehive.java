// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block;

import org.jetbrains.annotations.Nullable;
import org.bukkit.Location;
import org.bukkit.entity.Bee;

public interface Beehive extends EntityBlockStorage<Bee>
{
    @Nullable
    Location getFlower();
    
    void setFlower(@Nullable final Location p0);
    
    boolean isSedated();
}
