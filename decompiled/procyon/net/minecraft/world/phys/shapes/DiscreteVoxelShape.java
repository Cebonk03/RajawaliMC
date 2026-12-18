// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.phys.shapes;

import net.minecraft.core.AxisCycle;
import org.joml.Vector3i;
import com.mojang.math.OctahedralGroup;
import java.util.Arrays;
import ca.spottedleaf.moonrise.patches.collisions.shape.CachedShapeData;
import net.minecraft.core.Direction;
import ca.spottedleaf.moonrise.patches.collisions.shape.CollisionDiscreteVoxelShape;

public abstract class DiscreteVoxelShape implements CollisionDiscreteVoxelShape
{
    private static final Direction.Axis[] AXIS_VALUES;
    protected final int xSize;
    protected final int ySize;
    protected final int zSize;
    private CachedShapeData cachedShapeData;
    
    @Override
    public final CachedShapeData moonrise$getOrCreateCachedShapeData() {
        if (this.cachedShapeData != null) {
            return this.cachedShapeData;
        }
        final DiscreteVoxelShape discreteVoxelShape = this;
        final int sizeX = discreteVoxelShape.getXSize();
        final int sizeY = discreteVoxelShape.getYSize();
        final int sizeZ = discreteVoxelShape.getZSize();
        final int maxIndex = sizeX * sizeY * sizeZ;
        final int longsRequired = maxIndex + 63 >>> 6;
        final boolean isEmpty = discreteVoxelShape.isEmpty();
        long[] voxelSet;
        if (discreteVoxelShape instanceof final BitSetDiscreteVoxelShape bitsetShape) {
            voxelSet = bitsetShape.storage.toLongArray();
            if (voxelSet.length < longsRequired) {
                voxelSet = Arrays.copyOf(voxelSet, longsRequired);
            }
        }
        else {
            voxelSet = new long[longsRequired];
            if (!isEmpty) {
                final int mulX = sizeZ * sizeY;
                for (int x = 0; x < sizeX; ++x) {
                    for (int y = 0; y < sizeY; ++y) {
                        for (int z = 0; z < sizeZ; ++z) {
                            if (discreteVoxelShape.isFull(x, y, z)) {
                                final int index = z + y * sizeZ + x * mulX;
                                final long[] array = voxelSet;
                                final int n = index >>> 6;
                                array[n] |= 1L << index;
                            }
                        }
                    }
                }
            }
        }
        final boolean hasSingleAABB = sizeX == 1 && sizeY == 1 && sizeZ == 1 && !isEmpty && (voxelSet[0] & 0x1L) != 0x0L;
        final int minFullX = discreteVoxelShape.firstFull(Direction.Axis.X);
        final int minFullY = discreteVoxelShape.firstFull(Direction.Axis.Y);
        final int minFullZ = discreteVoxelShape.firstFull(Direction.Axis.Z);
        final int maxFullX = discreteVoxelShape.lastFull(Direction.Axis.X);
        final int maxFullY = discreteVoxelShape.lastFull(Direction.Axis.Y);
        final int maxFullZ = discreteVoxelShape.lastFull(Direction.Axis.Z);
        return this.cachedShapeData = new CachedShapeData(sizeX, sizeY, sizeZ, voxelSet, minFullX, minFullY, minFullZ, maxFullX, maxFullY, maxFullZ, isEmpty, hasSingleAABB);
    }
    
    protected DiscreteVoxelShape(final int xSize, final int ySize, final int zSize) {
        if (xSize >= 0 && ySize >= 0 && zSize >= 0) {
            this.xSize = xSize;
            this.ySize = ySize;
            this.zSize = zSize;
            return;
        }
        throw new IllegalArgumentException("Need all positive sizes: x: " + xSize + ", y: " + ySize + ", z: " + zSize);
    }
    
    public DiscreteVoxelShape rotate(final OctahedralGroup octahedralGroup) {
        if (octahedralGroup == OctahedralGroup.IDENTITY) {
            return this;
        }
        final Vector3i vector3i = octahedralGroup.rotate(new Vector3i(this.xSize, this.ySize, this.zSize));
        final int i = fixupCoordinate(vector3i, 0);
        final int i2 = fixupCoordinate(vector3i, 1);
        final int i3 = fixupCoordinate(vector3i, 2);
        final DiscreteVoxelShape discreteVoxelShape = new BitSetDiscreteVoxelShape(vector3i.x, vector3i.y, vector3i.z);
        for (int i4 = 0; i4 < this.xSize; ++i4) {
            for (int i5 = 0; i5 < this.ySize; ++i5) {
                for (int i6 = 0; i6 < this.zSize; ++i6) {
                    if (this.isFull(i4, i5, i6)) {
                        final Vector3i vector3i2 = octahedralGroup.rotate(vector3i.set(i4, i5, i6));
                        final int i7 = i + vector3i2.x;
                        final int i8 = i2 + vector3i2.y;
                        final int i9 = i3 + vector3i2.z;
                        discreteVoxelShape.fill(i7, i8, i9);
                    }
                }
            }
        }
        return discreteVoxelShape;
    }
    
    private static int fixupCoordinate(final Vector3i pos, final int component) {
        final int i = pos.get(component);
        if (i < 0) {
            pos.setComponent(component, -i);
            return -i - 1;
        }
        return 0;
    }
    
    public boolean isFullWide(final AxisCycle axis, final int x, final int y, final int z) {
        return this.isFullWide(axis.cycle(x, y, z, Direction.Axis.X), axis.cycle(x, y, z, Direction.Axis.Y), axis.cycle(x, y, z, Direction.Axis.Z));
    }
    
    public boolean isFullWide(final int x, final int y, final int z) {
        return x >= 0 && y >= 0 && z >= 0 && x < this.xSize && y < this.ySize && z < this.zSize && this.isFull(x, y, z);
    }
    
    public boolean isFull(final AxisCycle rotation, final int x, final int y, final int z) {
        return this.isFull(rotation.cycle(x, y, z, Direction.Axis.X), rotation.cycle(x, y, z, Direction.Axis.Y), rotation.cycle(x, y, z, Direction.Axis.Z));
    }
    
    public abstract boolean isFull(final int p0, final int p1, final int p2);
    
    public abstract void fill(final int p0, final int p1, final int p2);
    
    public boolean isEmpty() {
        for (final Direction.Axis axis : DiscreteVoxelShape.AXIS_VALUES) {
            if (this.firstFull(axis) >= this.lastFull(axis)) {
                return true;
            }
        }
        return false;
    }
    
    public abstract int firstFull(final Direction.Axis p0);
    
    public abstract int lastFull(final Direction.Axis p0);
    
    public int firstFull(final Direction.Axis axis, final int y, final int z) {
        final int size = this.getSize(axis);
        if (y < 0 || z < 0) {
            return size;
        }
        final Direction.Axis axis2 = AxisCycle.FORWARD.cycle(axis);
        final Direction.Axis axis3 = AxisCycle.BACKWARD.cycle(axis);
        if (y < this.getSize(axis2) && z < this.getSize(axis3)) {
            final AxisCycle axisCycle = AxisCycle.between(Direction.Axis.X, axis);
            for (int i = 0; i < size; ++i) {
                if (this.isFull(axisCycle, i, y, z)) {
                    return i;
                }
            }
            return size;
        }
        return size;
    }
    
    public int lastFull(final Direction.Axis axis, final int y, final int z) {
        if (y < 0 || z < 0) {
            return 0;
        }
        final Direction.Axis axis2 = AxisCycle.FORWARD.cycle(axis);
        final Direction.Axis axis3 = AxisCycle.BACKWARD.cycle(axis);
        if (y < this.getSize(axis2) && z < this.getSize(axis3)) {
            final int size = this.getSize(axis);
            final AxisCycle axisCycle = AxisCycle.between(Direction.Axis.X, axis);
            for (int i = size - 1; i >= 0; --i) {
                if (this.isFull(axisCycle, i, y, z)) {
                    return i + 1;
                }
            }
            return 0;
        }
        return 0;
    }
    
    public int getSize(final Direction.Axis axis) {
        return axis.choose(this.xSize, this.ySize, this.zSize);
    }
    
    public int getXSize() {
        return this.getSize(Direction.Axis.X);
    }
    
    public int getYSize() {
        return this.getSize(Direction.Axis.Y);
    }
    
    public int getZSize() {
        return this.getSize(Direction.Axis.Z);
    }
    
    public void forAllEdges(final IntLineConsumer consumer, final boolean combine) {
        this.forAllAxisEdges(consumer, AxisCycle.NONE, combine);
        this.forAllAxisEdges(consumer, AxisCycle.FORWARD, combine);
        this.forAllAxisEdges(consumer, AxisCycle.BACKWARD, combine);
    }
    
    private void forAllAxisEdges(final IntLineConsumer lineConsumer, final AxisCycle axis, final boolean combine) {
        final AxisCycle axisCycle = axis.inverse();
        final int size = this.getSize(axisCycle.cycle(Direction.Axis.X));
        final int size2 = this.getSize(axisCycle.cycle(Direction.Axis.Y));
        final int size3 = this.getSize(axisCycle.cycle(Direction.Axis.Z));
        for (int i = 0; i <= size; ++i) {
            for (int i2 = 0; i2 <= size2; ++i2) {
                int i3 = -1;
                for (int i4 = 0; i4 <= size3; ++i4) {
                    int i5 = 0;
                    int i6 = 0;
                    for (int i7 = 0; i7 <= 1; ++i7) {
                        for (int i8 = 0; i8 <= 1; ++i8) {
                            if (this.isFullWide(axisCycle, i + i7 - 1, i2 + i8 - 1, i4)) {
                                ++i5;
                                i6 ^= (i7 ^ i8);
                            }
                        }
                    }
                    if (i5 == 1 || i5 == 3 || (i5 == 2 && (i6 & 0x1) == 0x0)) {
                        if (combine) {
                            if (i3 == -1) {
                                i3 = i4;
                            }
                        }
                        else {
                            lineConsumer.consume(axisCycle.cycle(i, i2, i4, Direction.Axis.X), axisCycle.cycle(i, i2, i4, Direction.Axis.Y), axisCycle.cycle(i, i2, i4, Direction.Axis.Z), axisCycle.cycle(i, i2, i4 + 1, Direction.Axis.X), axisCycle.cycle(i, i2, i4 + 1, Direction.Axis.Y), axisCycle.cycle(i, i2, i4 + 1, Direction.Axis.Z));
                        }
                    }
                    else if (i3 != -1) {
                        lineConsumer.consume(axisCycle.cycle(i, i2, i3, Direction.Axis.X), axisCycle.cycle(i, i2, i3, Direction.Axis.Y), axisCycle.cycle(i, i2, i3, Direction.Axis.Z), axisCycle.cycle(i, i2, i4, Direction.Axis.X), axisCycle.cycle(i, i2, i4, Direction.Axis.Y), axisCycle.cycle(i, i2, i4, Direction.Axis.Z));
                        i3 = -1;
                    }
                }
            }
        }
    }
    
    public void forAllBoxes(final IntLineConsumer consumer, final boolean combine) {
        BitSetDiscreteVoxelShape.forAllBoxes(this, consumer, combine);
    }
    
    public void forAllFaces(final IntFaceConsumer faceConsumer) {
        this.forAllAxisFaces(faceConsumer, AxisCycle.NONE);
        this.forAllAxisFaces(faceConsumer, AxisCycle.FORWARD);
        this.forAllAxisFaces(faceConsumer, AxisCycle.BACKWARD);
    }
    
    private void forAllAxisFaces(final IntFaceConsumer faceConsumer, final AxisCycle axisRotation) {
        final AxisCycle axisCycle = axisRotation.inverse();
        final Direction.Axis axis = axisCycle.cycle(Direction.Axis.Z);
        final int size = this.getSize(axisCycle.cycle(Direction.Axis.X));
        final int size2 = this.getSize(axisCycle.cycle(Direction.Axis.Y));
        final int size3 = this.getSize(axis);
        final Direction direction = Direction.fromAxisAndDirection(axis, Direction.AxisDirection.NEGATIVE);
        final Direction direction2 = Direction.fromAxisAndDirection(axis, Direction.AxisDirection.POSITIVE);
        for (int i = 0; i < size; ++i) {
            for (int i2 = 0; i2 < size2; ++i2) {
                boolean flag = false;
                for (int i3 = 0; i3 <= size3; ++i3) {
                    final boolean flag2 = i3 != size3 && this.isFull(axisCycle, i, i2, i3);
                    if (!flag && flag2) {
                        faceConsumer.consume(direction, axisCycle.cycle(i, i2, i3, Direction.Axis.X), axisCycle.cycle(i, i2, i3, Direction.Axis.Y), axisCycle.cycle(i, i2, i3, Direction.Axis.Z));
                    }
                    if (flag && !flag2) {
                        faceConsumer.consume(direction2, axisCycle.cycle(i, i2, i3 - 1, Direction.Axis.X), axisCycle.cycle(i, i2, i3 - 1, Direction.Axis.Y), axisCycle.cycle(i, i2, i3 - 1, Direction.Axis.Z));
                    }
                    flag = flag2;
                }
            }
        }
    }
    
    static {
        AXIS_VALUES = Direction.Axis.values();
    }
    
    public interface IntLineConsumer
    {
        void consume(final int p0, final int p1, final int p2, final int p3, final int p4, final int p5);
    }
    
    public interface IntFaceConsumer
    {
        void consume(final Direction p0, final int p1, final int p2, final int p3);
    }
}
