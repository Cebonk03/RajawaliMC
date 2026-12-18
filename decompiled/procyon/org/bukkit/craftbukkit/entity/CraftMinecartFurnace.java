// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import com.google.common.base.Preconditions;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.vehicle.minecart.MinecartFurnace;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.minecart.PoweredMinecart;

public class CraftMinecartFurnace extends CraftMinecart implements PoweredMinecart
{
    public CraftMinecartFurnace(final CraftServer server, final MinecartFurnace entity) {
        super(server, entity);
    }
    
    @Override
    public MinecartFurnace getHandle() {
        return (MinecartFurnace)super.entity;
    }
    
    @Override
    public int getFuel() {
        return this.getHandle().fuel;
    }
    
    @Override
    public void setFuel(final int fuel) {
        Preconditions.checkArgument(fuel >= 0, (Object)"ticks cannot be negative");
        this.getHandle().fuel = fuel;
    }
    
    @Override
    public double getPushX() {
        return this.getHandle().push.x;
    }
    
    @Override
    public double getPushZ() {
        return this.getHandle().push.z;
    }
    
    @Override
    public void setPushX(final double xPush) {
        final Vec3 push = this.getHandle().push;
        this.getHandle().push = new Vec3(xPush, push.y, push.z);
    }
    
    @Override
    public void setPushZ(final double zPush) {
        final Vec3 push = this.getHandle().push;
        this.getHandle().push = new Vec3(push.x, push.y, zPush);
    }
}
