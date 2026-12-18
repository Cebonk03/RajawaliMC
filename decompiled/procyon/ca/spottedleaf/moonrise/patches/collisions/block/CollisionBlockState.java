// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.collisions.block;

import net.minecraft.world.phys.shapes.VoxelShape;

public interface CollisionBlockState
{
    boolean moonrise$occludesFullBlock();
    
    boolean moonrise$emptyCollisionShape();
    
    boolean moonrise$emptyContextCollisionShape();
    
    boolean moonrise$hasCache();
    
    int moonrise$uniqueId1();
    
    int moonrise$uniqueId2();
    
    VoxelShape moonrise$getConstantContextCollisionShape();
}
