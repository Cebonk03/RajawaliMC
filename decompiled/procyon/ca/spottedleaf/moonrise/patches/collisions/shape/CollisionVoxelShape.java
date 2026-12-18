// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.collisions.shape;

import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;

public interface CollisionVoxelShape
{
    double moonrise$offsetX();
    
    double moonrise$offsetY();
    
    double moonrise$offsetZ();
    
    double[] moonrise$rootCoordinatesX();
    
    double[] moonrise$rootCoordinatesY();
    
    double[] moonrise$rootCoordinatesZ();
    
    CachedShapeData moonrise$getCachedVoxelData();
    
    AABB moonrise$getSingleAABBRepresentation();
    
    void moonrise$initCache();
    
    VoxelShape moonrise$getFaceShapeClamped(final Direction p0);
    
    boolean moonrise$isFullBlock();
    
    boolean moonrise$occludesFullBlock();
    
    boolean moonrise$occludesFullBlockIfCached();
    
    VoxelShape moonrise$orUnoptimized(final VoxelShape p0);
}
