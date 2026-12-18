/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.moonrise.patches.collisions.shape;

import ca.spottedleaf.moonrise.patches.collisions.shape.CachedShapeData;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;

public interface CollisionVoxelShape {
    public double moonrise$offsetX();

    public double moonrise$offsetY();

    public double moonrise$offsetZ();

    public double[] moonrise$rootCoordinatesX();

    public double[] moonrise$rootCoordinatesY();

    public double[] moonrise$rootCoordinatesZ();

    public CachedShapeData moonrise$getCachedVoxelData();

    public AABB moonrise$getSingleAABBRepresentation();

    public void moonrise$initCache();

    public VoxelShape moonrise$getFaceShapeClamped(Direction var1);

    public boolean moonrise$isFullBlock();

    public boolean moonrise$occludesFullBlock();

    public boolean moonrise$occludesFullBlockIfCached();

    public VoxelShape moonrise$orUnoptimized(VoxelShape var1);
}

