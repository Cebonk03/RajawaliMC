// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity.memory;

import org.bukkit.Location;
import java.util.UUID;
import org.bukkit.craftbukkit.util.CraftLocation;
import net.minecraft.core.GlobalPos;

public final class CraftMemoryMapper
{
    private CraftMemoryMapper() {
    }
    
    public static Object fromNms(final Object object) {
        if (object instanceof final GlobalPos globalPos) {
            return CraftLocation.fromGlobalPos(globalPos);
        }
        if (object instanceof Long) {
            return object;
        }
        if (object instanceof UUID) {
            return object;
        }
        if (object instanceof Boolean) {
            return object;
        }
        if (object instanceof Integer) {
            return object;
        }
        throw new UnsupportedOperationException("Do not know how to map " + String.valueOf(object));
    }
    
    public static Object toNms(final Object object) {
        if (object == null) {
            return null;
        }
        if (object instanceof final Location location) {
            return CraftLocation.toGlobalPos(location);
        }
        if (object instanceof Long) {
            return object;
        }
        if (object instanceof UUID) {
            return object;
        }
        if (object instanceof Boolean) {
            return object;
        }
        if (object instanceof Integer) {
            return object;
        }
        throw new UnsupportedOperationException("Do not know how to map " + String.valueOf(object));
    }
}
