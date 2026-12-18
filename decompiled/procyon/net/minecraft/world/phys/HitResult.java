// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.phys;

import net.minecraft.world.entity.Entity;

public abstract class HitResult
{
    protected final Vec3 location;
    
    protected HitResult(final Vec3 location) {
        this.location = location;
    }
    
    public double distanceTo(final Entity entity) {
        final double d = this.location.x - entity.getX();
        final double d2 = this.location.y - entity.getY();
        final double d3 = this.location.z - entity.getZ();
        return d * d + d2 * d2 + d3 * d3;
    }
    
    public abstract Type getType();
    
    public Vec3 getLocation() {
        return this.location;
    }
    
    public enum Type
    {
        MISS, 
        BLOCK, 
        ENTITY;
    }
}
