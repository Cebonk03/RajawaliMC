// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.legacy;

import org.bukkit.craftbukkit.legacy.reroute.NotInBukkit;
import org.bukkit.event.entity.EntityCombustEvent;

public class MethodRerouting
{
    @NotInBukkit
    public static int getDuration(final EntityCombustEvent event) {
        return (int)event.getDuration();
    }
}
