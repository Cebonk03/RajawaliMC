// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit;

import net.minecraft.core.BlockPos;
import org.bukkit.Location;
import com.google.common.base.Preconditions;
import org.bukkit.World;
import org.bukkit.WorldBorder;

public class CraftWorldBorder implements WorldBorder
{
    private final World world;
    private final net.minecraft.world.level.border.WorldBorder handle;
    
    public CraftWorldBorder(final CraftWorld world) {
        this.world = world;
        this.handle = world.getHandle().getWorldBorder();
    }
    
    public CraftWorldBorder(final net.minecraft.world.level.border.WorldBorder handle) {
        this.world = null;
        this.handle = handle;
    }
    
    @Override
    public World getWorld() {
        return this.world;
    }
    
    @Override
    public void reset() {
        this.getHandle().applySettings(net.minecraft.world.level.border.WorldBorder.Settings.DEFAULT);
    }
    
    @Override
    public double getSize() {
        return this.handle.getSize();
    }
    
    @Override
    public void setSize(final double newSize) {
        Preconditions.checkArgument(newSize >= 1.0 && newSize <= this.getMaxSize(), "newSize must be between 1.0D and %s", (Object)this.getMaxSize());
        this.handle.setSize(newSize);
    }
    
    @Override
    public void changeSize(final double newSize, final long ticks) {
        Preconditions.checkArgument(ticks >= 0L && ticks <= 2147483647L, "ticks must be between 0-%s", Integer.MAX_VALUE);
        Preconditions.checkArgument(newSize >= 1.0 && newSize <= this.getMaxSize(), "newSize must be between 1.0D and %s", (Object)this.getMaxSize());
        if (ticks > 0L) {
            final long startTime = (this.getWorld() != null) ? this.getWorld().getGameTime() : 0L;
            this.handle.lerpSizeBetween(this.handle.getSize(), newSize, ticks, startTime);
        }
        else {
            this.handle.setSize(newSize);
        }
    }
    
    @Override
    public Location getCenter() {
        final double x = this.handle.getCenterX();
        final double z = this.handle.getCenterZ();
        return new Location(this.world, x, 0.0, z);
    }
    
    @Override
    public void setCenter(final double x, final double z) {
        Preconditions.checkArgument(Math.abs(x) <= this.getMaxCenterCoordinate(), "x coordinate cannot be outside +- %s", (Object)this.getMaxCenterCoordinate());
        Preconditions.checkArgument(Math.abs(z) <= this.getMaxCenterCoordinate(), "z coordinate cannot be outside +- %s", (Object)this.getMaxCenterCoordinate());
        this.handle.setCenter(x, z);
    }
    
    @Override
    public void setCenter(final Location location) {
        this.setCenter(location.getX(), location.getZ());
    }
    
    @Override
    public double getDamageBuffer() {
        return this.handle.getSafeZone();
    }
    
    @Override
    public void setDamageBuffer(final double blocks) {
        this.handle.setSafeZone(blocks);
    }
    
    @Override
    public double getDamageAmount() {
        return this.handle.getDamagePerBlock();
    }
    
    @Override
    public void setDamageAmount(final double damage) {
        this.handle.setDamagePerBlock(damage);
    }
    
    @Override
    public int getWarningTimeTicks() {
        return this.handle.getWarningTime();
    }
    
    @Override
    public void setWarningTimeTicks(final int ticks) {
        Preconditions.checkArgument(ticks >= 0, (Object)"ticks cannot be lower than 0");
        this.handle.setWarningTime(ticks);
    }
    
    @Override
    public int getWarningDistance() {
        return this.handle.getWarningBlocks();
    }
    
    @Override
    public void setWarningDistance(final int distance) {
        this.handle.setWarningBlocks(distance);
    }
    
    @Override
    public boolean isInside(final Location location) {
        Preconditions.checkArgument(location != null, (Object)"location cannot be null");
        return (this.world == null || location.getWorld().equals(this.world)) && this.handle.isWithinBounds(BlockPos.containing(location.getX(), location.getY(), location.getZ()));
    }
    
    @Override
    public double getMaxSize() {
        return 5.9999968E7;
    }
    
    @Override
    public double getMaxCenterCoordinate() {
        return 2.9999984E7;
    }
    
    public net.minecraft.world.level.border.WorldBorder getHandle() {
        return this.handle;
    }
    
    public boolean isVirtual() {
        return this.world == null;
    }
}
