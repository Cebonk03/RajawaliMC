// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.entity;

import java.util.List;
import org.bukkit.entity.LivingEntity;
import org.bukkit.Location;
import org.bukkit.entity.Mob;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface Pathfinder
{
    Mob getEntity();
    
    void stopPathfinding();
    
    boolean hasPath();
    
    PathResult getCurrentPath();
    
    PathResult findPath(final Location p0);
    
    PathResult findPath(final LivingEntity p0);
    
    default boolean moveTo(final Location loc) {
        return this.moveTo(loc, 1.0);
    }
    
    default boolean moveTo(final Location loc, final double speed) {
        final PathResult path = this.findPath(loc);
        return path != null && this.moveTo(path, speed);
    }
    
    default boolean moveTo(final LivingEntity target) {
        return this.moveTo(target, 1.0);
    }
    
    default boolean moveTo(final LivingEntity target, final double speed) {
        final PathResult path = this.findPath(target);
        return path != null && this.moveTo(path, speed);
    }
    
    default boolean moveTo(final PathResult path) {
        return this.moveTo(path, 1.0);
    }
    
    boolean moveTo(final PathResult p0, final double p1);
    
    boolean canOpenDoors();
    
    void setCanOpenDoors(final boolean p0);
    
    boolean canPassDoors();
    
    void setCanPassDoors(final boolean p0);
    
    boolean canFloat();
    
    void setCanFloat(final boolean p0);
    
    public interface PathResult
    {
        List<Location> getPoints();
        
        int getNextPointIndex();
        
        Location getNextPoint();
        
        Location getFinalPoint();
        
        boolean canReachFinalPoint();
    }
}
