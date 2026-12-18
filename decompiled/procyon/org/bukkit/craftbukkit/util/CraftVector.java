// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.util;

import net.minecraft.core.BlockPos;
import org.bukkit.util.Vector;
import net.minecraft.world.phys.Vec3;

public final class CraftVector
{
    private CraftVector() {
    }
    
    public static Vector toBukkit(final Vec3 vec3) {
        return new Vector(vec3.x(), vec3.y(), vec3.z());
    }
    
    public static Vec3 toVec3(final Vector vector) {
        return new Vec3(vector.getX(), vector.getY(), vector.getZ());
    }
    
    public static Vector toBukkit(final BlockPos pos) {
        return new Vector(pos.getX(), pos.getY(), pos.getZ());
    }
    
    public static BlockPos toBlockPos(final Vector vector) {
        return BlockPos.containing(vector.getX(), vector.getY(), vector.getZ());
    }
}
