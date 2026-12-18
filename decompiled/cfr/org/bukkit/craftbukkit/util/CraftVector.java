/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.bukkit.util.Vector;

public final class CraftVector {
    private static transient /* synthetic */ String upmuomSatJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CraftVector() {
    }

    public static Vector toBukkit(Vec3 vec3) {
        return new Vector(vec3.x(), vec3.y(), vec3.z());
    }

    public static Vec3 toVec3(Vector vector) {
        return new Vec3(vector.getX(), vector.getY(), vector.getZ());
    }

    public static Vector toBukkit(BlockPos pos) {
        return new Vector(pos.getX(), pos.getY(), pos.getZ());
    }

    public static BlockPos toBlockPos(Vector vector) {
        return BlockPos.containing(vector.getX(), vector.getY(), vector.getZ());
    }
}

