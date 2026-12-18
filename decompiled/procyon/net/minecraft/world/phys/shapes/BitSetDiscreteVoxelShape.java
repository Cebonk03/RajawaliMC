// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.phys.shapes;

import ca.spottedleaf.moonrise.patches.collisions.shape.CachedShapeData;
import ca.spottedleaf.moonrise.common.util.FlatBitsetUtil;
import ca.spottedleaf.moonrise.common.util.MixinWorkarounds;
import net.minecraft.core.Direction;
import java.util.BitSet;

public final class BitSetDiscreteVoxelShape extends DiscreteVoxelShape
{
    public final BitSet storage;
    public int xMin;
    public int yMin;
    public int zMin;
    public int xMax;
    public int yMax;
    public int zMax;
    
    public BitSetDiscreteVoxelShape(final int xSize, final int ySize, final int zSize) {
        super(xSize, ySize, zSize);
        this.storage = new BitSet(xSize * ySize * zSize);
        this.xMin = xSize;
        this.yMin = ySize;
        this.zMin = zSize;
    }
    
    public static BitSetDiscreteVoxelShape withFilledBounds(final int x, final int y, final int z, final int xMin, final int yMin, final int zMin, final int xMax, final int yMax, final int zMax) {
        final BitSetDiscreteVoxelShape bitSetDiscreteVoxelShape = new BitSetDiscreteVoxelShape(x, y, z);
        bitSetDiscreteVoxelShape.xMin = xMin;
        bitSetDiscreteVoxelShape.yMin = yMin;
        bitSetDiscreteVoxelShape.zMin = zMin;
        bitSetDiscreteVoxelShape.xMax = xMax;
        bitSetDiscreteVoxelShape.yMax = yMax;
        bitSetDiscreteVoxelShape.zMax = zMax;
        for (int i = xMin; i < xMax; ++i) {
            for (int i2 = yMin; i2 < yMax; ++i2) {
                for (int i3 = zMin; i3 < zMax; ++i3) {
                    bitSetDiscreteVoxelShape.fillUpdateBounds(i, i2, i3, false);
                }
            }
        }
        return bitSetDiscreteVoxelShape;
    }
    
    public BitSetDiscreteVoxelShape(final DiscreteVoxelShape shape) {
        super(shape.xSize, shape.ySize, shape.zSize);
        if (shape instanceof BitSetDiscreteVoxelShape) {
            this.storage = (BitSet)((BitSetDiscreteVoxelShape)shape).storage.clone();
        }
        else {
            this.storage = new BitSet(super.xSize * super.ySize * super.zSize);
            for (int i = 0; i < super.xSize; ++i) {
                for (int i2 = 0; i2 < super.ySize; ++i2) {
                    for (int i3 = 0; i3 < super.zSize; ++i3) {
                        if (shape.isFull(i, i2, i3)) {
                            this.storage.set(this.getIndex(i, i2, i3));
                        }
                    }
                }
            }
        }
        this.xMin = shape.firstFull(Direction.Axis.X);
        this.yMin = shape.firstFull(Direction.Axis.Y);
        this.zMin = shape.firstFull(Direction.Axis.Z);
        this.xMax = shape.lastFull(Direction.Axis.X);
        this.yMax = shape.lastFull(Direction.Axis.Y);
        this.zMax = shape.lastFull(Direction.Axis.Z);
    }
    
    protected int getIndex(final int x, final int y, final int z) {
        return (x * super.ySize + y) * super.zSize + z;
    }
    
    @Override
    public boolean isFull(final int x, final int y, final int z) {
        return this.storage.get(this.getIndex(x, y, z));
    }
    
    private void fillUpdateBounds(final int x, final int y, final int z, final boolean update) {
        this.storage.set(this.getIndex(x, y, z));
        if (update) {
            this.xMin = Math.min(this.xMin, x);
            this.yMin = Math.min(this.yMin, y);
            this.zMin = Math.min(this.zMin, z);
            this.xMax = Math.max(this.xMax, x + 1);
            this.yMax = Math.max(this.yMax, y + 1);
            this.zMax = Math.max(this.zMax, z + 1);
        }
    }
    
    @Override
    public void fill(final int x, final int y, final int z) {
        this.fillUpdateBounds(x, y, z, true);
    }
    
    @Override
    public boolean isEmpty() {
        return this.storage.isEmpty();
    }
    
    @Override
    public int firstFull(final Direction.Axis axis) {
        return axis.choose(this.xMin, this.yMin, this.zMin);
    }
    
    @Override
    public int lastFull(final Direction.Axis axis) {
        return axis.choose(this.xMax, this.yMax, this.zMax);
    }
    
    static BitSetDiscreteVoxelShape join(final DiscreteVoxelShape mainShape, final DiscreteVoxelShape secondaryShape, final IndexMerger mergerX, final IndexMerger mergerY, final IndexMerger mergerZ, final BooleanOp operator) {
        final BitSetDiscreteVoxelShape bitSetDiscreteVoxelShape = new BitSetDiscreteVoxelShape(mergerX.size() - 1, mergerY.size() - 1, mergerZ.size() - 1);
        final int[] ints = { Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE };
        mergerX.forMergedIndexes((x1, x2, x3) -> {
            final boolean[] flags = { false };
            mergerY.forMergedIndexes((y1, y2, y3) -> {
                final boolean[] flags2 = { false };
                mergerZ.forMergedIndexes((z1, z2, z3) -> {
                    if (operator.apply(mainShape.isFullWide(x1, y1, z1), secondaryShape.isFullWide(x2, y2, z2))) {
                        bitSetDiscreteVoxelShape.storage.set(bitSetDiscreteVoxelShape.getIndex(x3, y3, z3));
                        ints[2] = Math.min(ints[2], z3);
                        ints[5] = Math.max(ints[5], z3);
                        flags1[0] = true;
                    }
                    return true;
                });
                if (flags2[0]) {
                    ints[1] = Math.min(ints[1], y3);
                    ints[4] = Math.max(ints[4], y3);
                    flags[0] = true;
                }
                return true;
            });
            if (flags[0]) {
                ints[0] = Math.min(ints[0], x3);
                ints[3] = Math.max(ints[3], x3);
            }
            return true;
        });
        bitSetDiscreteVoxelShape.xMin = ints[0];
        bitSetDiscreteVoxelShape.yMin = ints[1];
        bitSetDiscreteVoxelShape.zMin = ints[2];
        bitSetDiscreteVoxelShape.xMax = ints[3] + 1;
        bitSetDiscreteVoxelShape.yMax = ints[4] + 1;
        bitSetDiscreteVoxelShape.zMax = ints[5] + 1;
        return bitSetDiscreteVoxelShape;
    }
    
    public static void forAllBoxes(final DiscreteVoxelShape shape, final IntLineConsumer consumer, final boolean mergeAdjacent) {
        final CachedShapeData cache = shape.moonrise$getOrCreateCachedShapeData();
        final int sizeX = cache.sizeX();
        final int sizeY = cache.sizeY();
        final int sizeZ = cache.sizeZ();
        int indexY = 0;
        final int incY = sizeZ;
        final int incX = sizeZ * sizeY;
        long[] bitset = cache.voxelSet();
        if (!mergeAdjacent) {
            for (int y = 0; y < sizeY; ++y, indexY += incY) {
                for (int indexX = indexY, x = 0; x < sizeX; ++x, indexX += incX) {
                    for (int indexZ = indexX, z = 0; z < sizeZ; ++z, ++indexZ) {
                        if ((bitset[indexZ >>> 6] & 1L << indexZ) != 0x0L) {
                            consumer.consume(x, y, z, x + 1, y + 1, z + 1);
                        }
                    }
                }
            }
        }
        else {
            bitset = MixinWorkarounds.clone(bitset);
            for (int y = 0; y < sizeY; ++y, indexY += incY) {
                for (int indexX = indexY, x = 0; x < sizeX; ++x, indexX += incX) {
                    int lastSetZ;
                    for (int zIdx = indexX, endIndex = indexX + sizeZ; zIdx < endIndex; zIdx = lastSetZ) {
                        final int firstSetZ = FlatBitsetUtil.firstSet(bitset, zIdx, endIndex);
                        if (firstSetZ == -1) {
                            break;
                        }
                        lastSetZ = FlatBitsetUtil.firstClear(bitset, firstSetZ, endIndex);
                        if (lastSetZ == -1) {
                            lastSetZ = endIndex;
                        }
                        FlatBitsetUtil.clearRange(bitset, firstSetZ, lastSetZ);
                        int endX = x + 1;
                        for (int neighbourIdxStart = firstSetZ + incX, neighbourIdxEnd = lastSetZ + incX; endX < sizeX && FlatBitsetUtil.isRangeSet(bitset, neighbourIdxStart, neighbourIdxEnd); neighbourIdxStart += incX, neighbourIdxEnd += incX) {
                            ++endX;
                            FlatBitsetUtil.clearRange(bitset, neighbourIdxStart, neighbourIdxEnd);
                        }
                        int endY = y + 1;
                        int firstSetZY = firstSetZ + incY;
                        int lastSetZY = lastSetZ + incY;
                    Label_0483:
                        while (endY < sizeY) {
                            for (int testX = x, start = firstSetZY, end = lastSetZY; testX < endX; ++testX, start += incX, end += incX) {
                                if (!FlatBitsetUtil.isRangeSet(bitset, start, end)) {
                                    break Label_0483;
                                }
                            }
                            ++endY;
                            for (int testX = x, start = firstSetZY, end = lastSetZY; testX < endX; ++testX, start += incX, end += incX) {
                                FlatBitsetUtil.clearRange(bitset, start, end);
                            }
                            firstSetZY += incY;
                            lastSetZY += incY;
                        }
                        consumer.consume(x, y, firstSetZ - indexX, endX, endY, lastSetZ - indexX);
                    }
                }
            }
        }
    }
    
    private boolean isZStripFull(final int zMin, final int zMax, final int x, final int y) {
        return x < super.xSize && y < super.ySize && this.storage.nextClearBit(this.getIndex(x, y, zMin)) >= this.getIndex(x, y, zMax);
    }
    
    private boolean isXZRectangleFull(final int xMin, final int xMax, final int zMin, final int zMax, final int y) {
        for (int i = xMin; i < xMax; ++i) {
            if (!this.isZStripFull(zMin, zMax, i, y)) {
                return false;
            }
        }
        return true;
    }
    
    private void clearZStrip(final int zMin, final int zMax, final int x, final int y) {
        this.storage.clear(this.getIndex(x, y, zMin), this.getIndex(x, y, zMax));
    }
    
    public boolean isInterior(final int x, final int y, final int z) {
        final boolean flag = x > 0 && x < super.xSize - 1 && y > 0 && y < super.ySize - 1 && z > 0 && z < super.zSize - 1;
        return flag && this.isFull(x, y, z) && this.isFull(x - 1, y, z) && this.isFull(x + 1, y, z) && this.isFull(x, y - 1, z) && this.isFull(x, y + 1, z) && this.isFull(x, y, z - 1) && this.isFull(x, y, z + 1);
    }
}
