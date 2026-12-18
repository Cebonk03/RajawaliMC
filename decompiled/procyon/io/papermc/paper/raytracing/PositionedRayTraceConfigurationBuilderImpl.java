// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.raytracing;

import com.google.common.base.Preconditions;
import java.util.EnumSet;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import java.util.function.Predicate;
import org.bukkit.FluidCollisionMode;
import java.util.OptionalDouble;
import org.bukkit.util.Vector;
import org.bukkit.Location;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class PositionedRayTraceConfigurationBuilderImpl implements PositionedRayTraceConfigurationBuilder
{
    public Location start;
    public Vector direction;
    public OptionalDouble maxDistance;
    public FluidCollisionMode fluidCollisionMode;
    public BlockCollisionMode blockCollisionMode;
    public double raySize;
    public Predicate<? super Entity> entityFilter;
    public Predicate<? super Block> blockFilter;
    public EnumSet<RayTraceTarget> targets;
    
    public PositionedRayTraceConfigurationBuilderImpl() {
        this.maxDistance = OptionalDouble.empty();
        this.fluidCollisionMode = FluidCollisionMode.NEVER;
        this.blockCollisionMode = BlockCollisionMode.OUTLINE;
        this.raySize = 0.0;
        this.targets = EnumSet.noneOf(RayTraceTarget.class);
    }
    
    @Override
    public PositionedRayTraceConfigurationBuilder start(final Location start) {
        Preconditions.checkArgument(start != null, (Object)"start must not be null");
        this.start = start.clone();
        return this;
    }
    
    @Override
    public PositionedRayTraceConfigurationBuilder direction(final Vector direction) {
        Preconditions.checkArgument(direction != null, (Object)"direction must not be null");
        this.direction = direction.clone();
        return this;
    }
    
    @Override
    public PositionedRayTraceConfigurationBuilder maxDistance(final double maxDistance) {
        Preconditions.checkArgument(maxDistance >= 0.0, (Object)"maxDistance must be non-negative");
        this.maxDistance = OptionalDouble.of(maxDistance);
        return this;
    }
    
    @Override
    public PositionedRayTraceConfigurationBuilder fluidCollisionMode(final FluidCollisionMode fluidCollisionMode) {
        Preconditions.checkArgument(fluidCollisionMode != null, (Object)"fluidCollisionMode must not be null");
        this.fluidCollisionMode = fluidCollisionMode;
        return this;
    }
    
    @Override
    public PositionedRayTraceConfigurationBuilder blockCollisionMode(final BlockCollisionMode blockCollisionMode) {
        Preconditions.checkArgument(blockCollisionMode != null, (Object)"blockCollisionMode must not be null");
        this.blockCollisionMode = blockCollisionMode;
        return this;
    }
    
    @Override
    public PositionedRayTraceConfigurationBuilder ignorePassableBlocks(final boolean ignorePassableBlocks) {
        this.blockCollisionMode = (ignorePassableBlocks ? BlockCollisionMode.COLLIDER : BlockCollisionMode.OUTLINE);
        return this;
    }
    
    @Override
    public PositionedRayTraceConfigurationBuilder raySize(final double raySize) {
        Preconditions.checkArgument(raySize >= 0.0, (Object)"raySize must be non-negative");
        this.raySize = raySize;
        return this;
    }
    
    @Override
    public PositionedRayTraceConfigurationBuilder entityFilter(final Predicate<? super Entity> entityFilter) {
        Preconditions.checkArgument(entityFilter != null, (Object)"entityFilter must not be null");
        this.entityFilter = entityFilter;
        return this;
    }
    
    @Override
    public PositionedRayTraceConfigurationBuilder blockFilter(final Predicate<? super Block> blockFilter) {
        Preconditions.checkArgument(blockFilter != null, (Object)"blockFilter must not be null");
        this.blockFilter = blockFilter;
        return this;
    }
    
    @Override
    public PositionedRayTraceConfigurationBuilder targets(final RayTraceTarget first, final RayTraceTarget... others) {
        Preconditions.checkArgument(first != null, (Object)"first must not be null");
        Preconditions.checkArgument(others != null, (Object)"others must not be null");
        this.targets = EnumSet.of(first, others);
        return this;
    }
}
