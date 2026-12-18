// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.util;

import com.google.common.base.Preconditions;
import java.util.Iterator;
import java.util.List;
import net.minecraft.world.phys.AABB;
import java.util.ArrayList;
import org.bukkit.util.BoundingBox;
import java.util.Collection;
import org.bukkit.util.VoxelShape;

public final class CraftVoxelShape implements VoxelShape
{
    private final net.minecraft.world.phys.shapes.VoxelShape shape;
    
    public CraftVoxelShape(final net.minecraft.world.phys.shapes.VoxelShape shape) {
        this.shape = shape;
    }
    
    @Override
    public Collection<BoundingBox> getBoundingBoxes() {
        final List<AABB> boxes = this.shape.toAabbs();
        final List<BoundingBox> craftBoxes = new ArrayList<BoundingBox>(boxes.size());
        for (final AABB aabb : boxes) {
            craftBoxes.add(new BoundingBox(aabb.minX, aabb.minY, aabb.minZ, aabb.maxX, aabb.maxY, aabb.maxZ));
        }
        return craftBoxes;
    }
    
    @Override
    public boolean overlaps(final BoundingBox other) {
        Preconditions.checkArgument(other != null, (Object)"Other cannot be null");
        for (final BoundingBox box : this.getBoundingBoxes()) {
            if (box.overlaps(other)) {
                return true;
            }
        }
        return false;
    }
}
