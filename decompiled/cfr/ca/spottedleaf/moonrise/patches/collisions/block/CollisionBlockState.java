/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.moonrise.patches.collisions.block;

import net.minecraft.world.phys.shapes.VoxelShape;

public interface CollisionBlockState {
    public boolean moonrise$occludesFullBlock();

    public boolean moonrise$emptyCollisionShape();

    public boolean moonrise$emptyContextCollisionShape();

    public boolean moonrise$hasCache();

    public int moonrise$uniqueId1();

    public int moonrise$uniqueId2();

    public VoxelShape moonrise$getConstantContextCollisionShape();
}

