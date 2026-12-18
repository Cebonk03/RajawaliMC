/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity.memory;

import java.util.UUID;
import net.minecraft.core.GlobalPos;
import org.bukkit.Location;
import org.bukkit.craftbukkit.util.CraftLocation;

public final class CraftMemoryMapper {
    private static transient /* synthetic */ String LouCSuPQwU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CraftMemoryMapper() {
    }

    public static Object fromNms(Object object) {
        if (object instanceof GlobalPos) {
            return CraftLocation.fromGlobalPos((GlobalPos)object);
        }
        if (object instanceof Long) {
            return (Long)object;
        }
        if (object instanceof UUID) {
            return (UUID)object;
        }
        if (object instanceof Boolean) {
            return (Boolean)object;
        }
        if (object instanceof Integer) {
            return (Integer)object;
        }
        throw new UnsupportedOperationException("Do not know how to map " + String.valueOf(object));
    }

    public static Object toNms(Object object) {
        if (object == null) {
            return null;
        }
        if (object instanceof Location) {
            return CraftLocation.toGlobalPos((Location)object);
        }
        if (object instanceof Long) {
            return (Long)object;
        }
        if (object instanceof UUID) {
            return (UUID)object;
        }
        if (object instanceof Boolean) {
            return (Boolean)object;
        }
        if (object instanceof Integer) {
            return (Integer)object;
        }
        throw new UnsupportedOperationException("Do not know how to map " + String.valueOf(object));
    }
}

