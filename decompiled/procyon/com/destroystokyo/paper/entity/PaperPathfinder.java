// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.entity;

import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.level.pathfinder.Node;
import org.bukkit.craftbukkit.util.CraftLocation;
import javax.annotation.Nonnull;
import net.minecraft.world.entity.Entity;
import org.bukkit.craftbukkit.entity.CraftLivingEntity;
import org.bukkit.entity.LivingEntity;
import com.google.common.base.Preconditions;
import org.bukkit.Location;
import javax.annotation.Nullable;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.entity.Mob;

public class PaperPathfinder implements Pathfinder
{
    private Mob entity;
    
    public PaperPathfinder(final Mob entity) {
        this.entity = entity;
    }
    
    @Override
    public org.bukkit.entity.Mob getEntity() {
        return (org.bukkit.entity.Mob)this.entity.getBukkitEntity();
    }
    
    public void setHandle(final Mob entity) {
        this.entity = entity;
    }
    
    @Override
    public void stopPathfinding() {
        this.entity.getNavigation().stop();
    }
    
    @Override
    public boolean hasPath() {
        return this.entity.getNavigation().getPath() != null && !this.entity.getNavigation().getPath().isDone();
    }
    
    @Nullable
    @Override
    public PathResult getCurrentPath() {
        final Path path = this.entity.getNavigation().getPath();
        return (path != null && !path.isDone()) ? new PaperPathResult(path) : null;
    }
    
    @Nullable
    @Override
    public PathResult findPath(final Location loc) {
        Preconditions.checkArgument(loc != null, (Object)"Location can not be null");
        final Path path = this.entity.getNavigation().createPath(loc.getX(), loc.getY(), loc.getZ(), 0);
        return (path != null) ? new PaperPathResult(path) : null;
    }
    
    @Nullable
    @Override
    public PathResult findPath(final LivingEntity target) {
        Preconditions.checkArgument(target != null, (Object)"Target can not be null");
        final Path path = this.entity.getNavigation().createPath(((CraftLivingEntity)target).getHandle(), 0);
        return (path != null) ? new PaperPathResult(path) : null;
    }
    
    @Override
    public boolean moveTo(@Nonnull final PathResult path, final double speed) {
        Preconditions.checkArgument(path != null, (Object)"PathResult can not be null");
        final Path pathEntity = ((PaperPathResult)path).path;
        return this.entity.getNavigation().moveTo(pathEntity, speed);
    }
    
    @Override
    public boolean canOpenDoors() {
        return this.entity.getNavigation().pathFinder.nodeEvaluator.canOpenDoors();
    }
    
    @Override
    public void setCanOpenDoors(final boolean canOpenDoors) {
        this.entity.getNavigation().pathFinder.nodeEvaluator.setCanOpenDoors(canOpenDoors);
    }
    
    @Override
    public boolean canPassDoors() {
        return this.entity.getNavigation().pathFinder.nodeEvaluator.canPassDoors();
    }
    
    @Override
    public void setCanPassDoors(final boolean canPassDoors) {
        this.entity.getNavigation().pathFinder.nodeEvaluator.setCanPassDoors(canPassDoors);
    }
    
    @Override
    public boolean canFloat() {
        return this.entity.getNavigation().pathFinder.nodeEvaluator.canFloat();
    }
    
    @Override
    public void setCanFloat(final boolean canFloat) {
        this.entity.getNavigation().pathFinder.nodeEvaluator.setCanFloat(canFloat);
    }
    
    public class PaperPathResult implements PathResult
    {
        private final Path path;
        
        PaperPathResult(final Path path) {
            this.path = path;
        }
        
        @Nullable
        @Override
        public Location getFinalPoint() {
            final Node point = this.path.getEndNode();
            return (point != null) ? CraftLocation.toBukkit(point, PaperPathfinder.this.entity.level()) : null;
        }
        
        @Override
        public boolean canReachFinalPoint() {
            return this.path.canReach();
        }
        
        @Override
        public List<Location> getPoints() {
            final List<Location> points = new ArrayList<Location>();
            for (final Node point : this.path.nodes) {
                points.add(CraftLocation.toBukkit(point, PaperPathfinder.this.entity.level()));
            }
            return points;
        }
        
        @Override
        public int getNextPointIndex() {
            return this.path.getNextNodeIndex();
        }
        
        @Nullable
        @Override
        public Location getNextPoint() {
            if (this.path.isDone()) {
                return null;
            }
            return CraftLocation.toBukkit(this.path.nodes.get(this.path.getNextNodeIndex()), PaperPathfinder.this.entity.level());
        }
    }
}
