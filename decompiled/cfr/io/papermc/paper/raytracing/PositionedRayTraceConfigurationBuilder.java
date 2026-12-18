/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.raytracing;

import io.papermc.paper.raytracing.BlockCollisionMode;
import io.papermc.paper.raytracing.RayTraceTarget;
import java.util.function.Predicate;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.util.Vector;
import org.checkerframework.checker.index.qual.NonNegative;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface PositionedRayTraceConfigurationBuilder {
    @Contract(value="_ -> this", mutates="this")
    public PositionedRayTraceConfigurationBuilder start(Location var1);

    @Contract(value="_ -> this", mutates="this")
    public PositionedRayTraceConfigurationBuilder direction(Vector var1);

    @Contract(value="_ -> this", mutates="this")
    public PositionedRayTraceConfigurationBuilder maxDistance(@NonNegative double var1);

    @Contract(value="_ -> this", mutates="this")
    public PositionedRayTraceConfigurationBuilder fluidCollisionMode(FluidCollisionMode var1);

    @Contract(value="_ -> this", mutates="this")
    public PositionedRayTraceConfigurationBuilder blockCollisionMode(BlockCollisionMode var1);

    @Contract(value="_ -> this", mutates="this")
    public PositionedRayTraceConfigurationBuilder ignorePassableBlocks(boolean var1);

    @Contract(value="_ -> this", mutates="this")
    public PositionedRayTraceConfigurationBuilder raySize(@NonNegative double var1);

    @Contract(value="_ -> this", mutates="this")
    public PositionedRayTraceConfigurationBuilder entityFilter(Predicate<? super Entity> var1);

    @Contract(value="_ -> this", mutates="this")
    public PositionedRayTraceConfigurationBuilder blockFilter(Predicate<? super Block> var1);

    @Contract(value="_, _ -> this", mutates="this")
    public PositionedRayTraceConfigurationBuilder targets(RayTraceTarget var1, RayTraceTarget ... var2);
}

