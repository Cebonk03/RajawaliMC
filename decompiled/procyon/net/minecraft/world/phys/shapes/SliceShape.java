// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.phys.shapes;

import it.unimi.dsi.fastutil.doubles.DoubleList;
import net.minecraft.core.Direction;

public class SliceShape extends VoxelShape
{
    private final VoxelShape delegate;
    private final Direction.Axis axis;
    private static final DoubleList SLICE_COORDS;
    
    public SliceShape(final VoxelShape delegate, final Direction.Axis axis, final int index) {
        super(makeSlice(delegate.shape, axis, index));
        this.delegate = delegate;
        this.axis = axis;
        this.moonrise$initCache();
    }
    
    private static DiscreteVoxelShape makeSlice(final DiscreteVoxelShape shape, final Direction.Axis axis, final int index) {
        return new SubShape(shape, axis.choose(index, 0, 0), axis.choose(0, index, 0), axis.choose(0, 0, index), axis.choose(index + 1, shape.xSize, shape.xSize), axis.choose(shape.ySize, index + 1, shape.ySize), axis.choose(shape.zSize, shape.zSize, index + 1));
    }
    
    @Override
    public DoubleList getCoords(final Direction.Axis axis) {
        return (axis == this.axis) ? SliceShape.SLICE_COORDS : this.delegate.getCoords(axis);
    }
    
    static {
        SLICE_COORDS = new CubePointRange(1);
    }
}
