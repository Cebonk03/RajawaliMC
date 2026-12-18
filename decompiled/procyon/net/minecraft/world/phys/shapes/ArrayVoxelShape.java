// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.phys.shapes;

import net.minecraft.core.Direction;
import net.minecraft.util.Util;
import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import java.util.Arrays;
import it.unimi.dsi.fastutil.doubles.DoubleList;

public class ArrayVoxelShape extends VoxelShape
{
    private final DoubleList xs;
    private final DoubleList ys;
    private final DoubleList zs;
    
    protected ArrayVoxelShape(final DiscreteVoxelShape shape, final double[] xs, final double[] ys, final double[] zs) {
        this(shape, DoubleArrayList.wrap(Arrays.copyOf(xs, shape.getXSize() + 1)), DoubleArrayList.wrap(Arrays.copyOf(ys, shape.getYSize() + 1)), DoubleArrayList.wrap(Arrays.copyOf(zs, shape.getZSize() + 1)));
    }
    
    public ArrayVoxelShape(final DiscreteVoxelShape shape, final DoubleList xs, final DoubleList ys, final DoubleList zs) {
        super(shape);
        final int i = shape.getXSize() + 1;
        final int i2 = shape.getYSize() + 1;
        final int i3 = shape.getZSize() + 1;
        if (i == xs.size() && i2 == ys.size() && i3 == zs.size()) {
            this.xs = xs;
            this.ys = ys;
            this.zs = zs;
            this.moonrise$initCache();
            return;
        }
        throw Util.pauseInIde(new IllegalArgumentException("Lengths of point arrays must be consistent with the size of the VoxelShape."));
    }
    
    @Override
    public DoubleList getCoords(final Direction.Axis axis) {
        return switch (axis) {
            default -> throw new MatchException(null, null);
            case X -> this.xs;
            case Y -> this.ys;
            case Z -> this.zs;
        };
    }
}
