// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.phys.shapes;

import net.minecraft.util.Mth;
import it.unimi.dsi.fastutil.doubles.DoubleList;
import net.minecraft.core.Direction;

public final class CubeVoxelShape extends VoxelShape
{
    protected CubeVoxelShape(final DiscreteVoxelShape shape) {
        super(shape);
        this.moonrise$initCache();
    }
    
    @Override
    public DoubleList getCoords(final Direction.Axis axis) {
        return new CubePointRange(super.shape.getSize(axis));
    }
    
    @Override
    protected int findIndex(final Direction.Axis axis, final double position) {
        final int size = super.shape.getSize(axis);
        return Mth.floor(Mth.clamp(position * size, -1.0, size));
    }
}
