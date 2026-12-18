// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.raytracing;

import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import java.util.function.Predicate;
import org.bukkit.FluidCollisionMode;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.Contract;
import org.bukkit.Location;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface PositionedRayTraceConfigurationBuilder
{
    @Contract(value = "_ -> this", mutates = "this")
    PositionedRayTraceConfigurationBuilder start(final Location p0);
    
    @Contract(value = "_ -> this", mutates = "this")
    PositionedRayTraceConfigurationBuilder direction(final Vector p0);
    
    @Contract(value = "_ -> this", mutates = "this")
    PositionedRayTraceConfigurationBuilder maxDistance(final double p0);
    
    @Contract(value = "_ -> this", mutates = "this")
    PositionedRayTraceConfigurationBuilder fluidCollisionMode(final FluidCollisionMode p0);
    
    @Contract(value = "_ -> this", mutates = "this")
    PositionedRayTraceConfigurationBuilder blockCollisionMode(final BlockCollisionMode p0);
    
    @Contract(value = "_ -> this", mutates = "this")
    PositionedRayTraceConfigurationBuilder ignorePassableBlocks(final boolean p0);
    
    @Contract(value = "_ -> this", mutates = "this")
    PositionedRayTraceConfigurationBuilder raySize(final double p0);
    
    @Contract(value = "_ -> this", mutates = "this")
    PositionedRayTraceConfigurationBuilder entityFilter(final Predicate<? super Entity> p0);
    
    @Contract(value = "_ -> this", mutates = "this")
    PositionedRayTraceConfigurationBuilder blockFilter(final Predicate<? super Block> p0);
    
    @Contract(value = "_, _ -> this", mutates = "this")
    PositionedRayTraceConfigurationBuilder targets(final RayTraceTarget p0, final RayTraceTarget... p1);
}
