// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.phys.shapes;

import net.minecraft.util.Mth;
import java.util.Optional;
import net.minecraft.core.AxisCycle;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Util;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import ca.spottedleaf.moonrise.common.util.FlatBitsetUtil;
import java.util.ArrayList;
import java.util.List;
import it.unimi.dsi.fastutil.HashCommon;
import ca.spottedleaf.moonrise.patches.collisions.CollisionUtil;
import com.google.common.math.DoubleMath;
import net.minecraft.core.Direction;
import java.util.Arrays;
import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import it.unimi.dsi.fastutil.doubles.DoubleList;
import ca.spottedleaf.moonrise.patches.collisions.shape.MergedORCache;
import ca.spottedleaf.moonrise.patches.collisions.shape.CachedToAABBs;
import ca.spottedleaf.moonrise.patches.collisions.shape.CachedShapeData;
import net.minecraft.world.phys.AABB;
import ca.spottedleaf.moonrise.patches.collisions.shape.CollisionVoxelShape;

public abstract class VoxelShape implements CollisionVoxelShape
{
    public final DiscreteVoxelShape shape;
    private VoxelShape[] faces;
    private double offsetX;
    private double offsetY;
    private double offsetZ;
    private AABB singleAABBRepresentation;
    private double[] rootCoordinatesX;
    private double[] rootCoordinatesY;
    private double[] rootCoordinatesZ;
    private CachedShapeData cachedShapeData;
    private boolean isEmpty;
    private CachedToAABBs cachedToAABBs;
    private AABB cachedBounds;
    private Boolean isFullBlock;
    private Boolean occludesFullBlock;
    private static final int MERGED_CACHE_SIZE = 16;
    private MergedORCache[] mergedORCache;
    private VoxelShape[] faceShapeClampedCache;
    private volatile VoxelShape[] offsetAndSimplified;
    
    @Override
    public final double moonrise$offsetX() {
        return this.offsetX;
    }
    
    @Override
    public final double moonrise$offsetY() {
        return this.offsetY;
    }
    
    @Override
    public final double moonrise$offsetZ() {
        return this.offsetZ;
    }
    
    @Override
    public final AABB moonrise$getSingleAABBRepresentation() {
        return this.singleAABBRepresentation;
    }
    
    @Override
    public final double[] moonrise$rootCoordinatesX() {
        return this.rootCoordinatesX;
    }
    
    @Override
    public final double[] moonrise$rootCoordinatesY() {
        return this.rootCoordinatesY;
    }
    
    @Override
    public final double[] moonrise$rootCoordinatesZ() {
        return this.rootCoordinatesZ;
    }
    
    private static double[] extractRawArray(final DoubleList list) {
        if (!(list instanceof DoubleArrayList)) {
            return list.toDoubleArray();
        }
        final DoubleArrayList rawList = (DoubleArrayList)list;
        final double[] raw = rawList.elements();
        final int expected = rawList.size();
        if (raw.length == expected) {
            return raw;
        }
        return Arrays.copyOf(raw, expected);
    }
    
    @Override
    public final void moonrise$initCache() {
        this.cachedShapeData = this.shape.moonrise$getOrCreateCachedShapeData();
        this.isEmpty = this.cachedShapeData.isEmpty();
        final DoubleList xList = this.getCoords(Direction.Axis.X);
        final DoubleList yList = this.getCoords(Direction.Axis.Y);
        final DoubleList zList = this.getCoords(Direction.Axis.Z);
        if (xList instanceof final OffsetDoubleList offsetDoubleList) {
            this.offsetX = offsetDoubleList.offset;
            this.rootCoordinatesX = offsetDoubleList.extractRawArray();
        }
        else {
            this.rootCoordinatesX = extractRawArray(xList);
        }
        if (yList instanceof final OffsetDoubleList offsetDoubleList) {
            this.offsetY = offsetDoubleList.offset;
            this.rootCoordinatesY = offsetDoubleList.extractRawArray();
        }
        else {
            this.rootCoordinatesY = extractRawArray(yList);
        }
        if (zList instanceof final OffsetDoubleList offsetDoubleList) {
            this.offsetZ = offsetDoubleList.offset;
            this.rootCoordinatesZ = offsetDoubleList.extractRawArray();
        }
        else {
            this.rootCoordinatesZ = extractRawArray(zList);
        }
        if (this.cachedShapeData.hasSingleAABB()) {
            this.singleAABBRepresentation = new AABB(this.rootCoordinatesX[0] + this.offsetX, this.rootCoordinatesY[0] + this.offsetY, this.rootCoordinatesZ[0] + this.offsetZ, this.rootCoordinatesX[1] + this.offsetX, this.rootCoordinatesY[1] + this.offsetY, this.rootCoordinatesZ[1] + this.offsetZ);
            this.cachedBounds = this.singleAABBRepresentation;
        }
    }
    
    @Override
    public final CachedShapeData moonrise$getCachedVoxelData() {
        return this.cachedShapeData;
    }
    
    @Override
    public final VoxelShape moonrise$getFaceShapeClamped(final Direction direction) {
        if (this.isEmpty) {
            return this;
        }
        if (this == Shapes.block()) {
            return this;
        }
        VoxelShape[] cache = this.faceShapeClampedCache;
        if (cache != null) {
            final VoxelShape ret = cache[direction.ordinal()];
            if (ret != null) {
                return ret;
            }
        }
        if (cache == null) {
            cache = (this.faceShapeClampedCache = new VoxelShape[6]);
        }
        final Direction.Axis axis = direction.getAxis();
        VoxelShape ret2;
        if (direction.getAxisDirection() == Direction.AxisDirection.POSITIVE) {
            if (DoubleMath.fuzzyEquals(this.max(axis), 1.0, 1.0E-7)) {
                ret2 = CollisionUtil.sliceShape(this, axis, this.shape.getSize(axis) - 1);
            }
            else {
                ret2 = Shapes.empty();
            }
        }
        else if (DoubleMath.fuzzyEquals(this.min(axis), 0.0, 1.0E-7)) {
            ret2 = CollisionUtil.sliceShape(this, axis, 0);
        }
        else {
            ret2 = Shapes.empty();
        }
        return cache[direction.ordinal()] = ret2;
    }
    
    private boolean computeOccludesFullBlock() {
        if (this.isEmpty) {
            this.occludesFullBlock = Boolean.FALSE;
            return false;
        }
        if (this.moonrise$isFullBlock()) {
            this.occludesFullBlock = Boolean.TRUE;
            return true;
        }
        final AABB singleAABB = this.singleAABBRepresentation;
        if (singleAABB != null) {
            final boolean ret = singleAABB.minY <= 1.0E-7 && singleAABB.maxY >= 0.9999999 && singleAABB.minX <= 1.0E-7 && singleAABB.maxX >= 0.9999999 && singleAABB.minZ <= 1.0E-7 && singleAABB.maxZ >= 0.9999999;
            this.occludesFullBlock = ret;
            return ret;
        }
        final boolean ret = !Shapes.joinIsNotEmpty(Shapes.block(), this, BooleanOp.ONLY_FIRST);
        this.occludesFullBlock = ret;
        return ret;
    }
    
    @Override
    public final boolean moonrise$occludesFullBlock() {
        final Boolean ret = this.occludesFullBlock;
        if (ret != null) {
            return ret;
        }
        return this.computeOccludesFullBlock();
    }
    
    @Override
    public final boolean moonrise$occludesFullBlockIfCached() {
        final Boolean ret = this.occludesFullBlock;
        return ret != null && ret;
    }
    
    private static int hash(final VoxelShape key) {
        return HashCommon.mix(System.identityHashCode(key));
    }
    
    @Override
    public final VoxelShape moonrise$orUnoptimized(final VoxelShape other) {
        if (this == other) {
            return other;
        }
        if (this.isEmpty) {
            return other;
        }
        if (other.isEmpty()) {
            return this;
        }
        final int thisCacheKey = hash(other) & 0xF;
        final MergedORCache cached = (this.mergedORCache == null) ? null : this.mergedORCache[thisCacheKey];
        if (cached != null && cached.key() == other) {
            return cached.result();
        }
        final int otherCacheKey = hash(this) & 0xF;
        final MergedORCache otherCache = (other.mergedORCache == null) ? null : other.mergedORCache[otherCacheKey];
        if (otherCache != null && otherCache.key() == this) {
            return otherCache.result();
        }
        final VoxelShape result = Shapes.joinUnoptimized(this, other, BooleanOp.OR);
        if (cached != null && otherCache == null) {
            if (other.mergedORCache == null) {
                other.mergedORCache = new MergedORCache[16];
            }
            other.mergedORCache[otherCacheKey] = new MergedORCache(this, result);
        }
        else {
            if (this.mergedORCache == null) {
                this.mergedORCache = new MergedORCache[16];
            }
            this.mergedORCache[thisCacheKey] = new MergedORCache(other, result);
        }
        return result;
    }
    
    private static DoubleList offsetList(final double[] src, final double by) {
        final DoubleArrayList wrap = DoubleArrayList.wrap(src);
        if (by == 0.0) {
            return wrap;
        }
        return new OffsetDoubleList(src, by);
    }
    
    private List<AABB> toAabbsUncached() {
        List<AABB> ret;
        if (this.singleAABBRepresentation != null) {
            ret = new ArrayList<AABB>(1);
            ret.add(this.singleAABBRepresentation);
        }
        else {
            ret = new ArrayList<AABB>();
            final double[] coordsX = this.rootCoordinatesX;
            final double[] coordsY = this.rootCoordinatesY;
            final double[] coordsZ = this.rootCoordinatesZ;
            final double offX = this.offsetX;
            final double offY = this.offsetY;
            final double offZ = this.offsetZ;
            this.shape.forAllBoxes((minX, minY, minZ, maxX, maxY, maxZ) -> ret.add(new AABB(coordsX[minX] + offX, coordsY[minY] + offY, coordsZ[minZ] + offZ, coordsX[maxX] + offX, coordsY[maxY] + offY, coordsZ[maxZ] + offZ)), true);
        }
        this.cachedToAABBs = new CachedToAABBs(ret, false, 0.0, 0.0, 0.0);
        return ret;
    }
    
    private boolean computeFullBlock() {
        Boolean ret;
        if (this.isEmpty) {
            ret = Boolean.FALSE;
        }
        else if (this == Shapes.block()) {
            ret = Boolean.TRUE;
        }
        else {
            final AABB singleAABB = this.singleAABBRepresentation;
            if (singleAABB == null) {
                final CachedShapeData shapeData = this.cachedShapeData;
                final int sMinX = shapeData.minFullX();
                final int sMinY = shapeData.minFullY();
                final int sMinZ = shapeData.minFullZ();
                final int sMaxX = shapeData.maxFullX();
                final int sMaxY = shapeData.maxFullY();
                final int sMaxZ = shapeData.maxFullZ();
                if (Math.abs(this.rootCoordinatesX[sMinX] + this.offsetX) <= 1.0E-7 && Math.abs(this.rootCoordinatesY[sMinY] + this.offsetY) <= 1.0E-7 && Math.abs(this.rootCoordinatesZ[sMinZ] + this.offsetZ) <= 1.0E-7 && Math.abs(1.0 - (this.rootCoordinatesX[sMaxX] + this.offsetX)) <= 1.0E-7 && Math.abs(1.0 - (this.rootCoordinatesY[sMaxY] + this.offsetY)) <= 1.0E-7 && Math.abs(1.0 - (this.rootCoordinatesZ[sMaxZ] + this.offsetZ)) <= 1.0E-7) {
                    final int sizeY = shapeData.sizeY();
                    final int sizeZ = shapeData.sizeZ();
                    final long[] bitset = shapeData.voxelSet();
                    ret = Boolean.TRUE;
                Label_0316:
                    for (int x = sMinX; x < sMaxX; ++x) {
                        for (int y = sMinY; y < sMaxY; ++y) {
                            final int baseIndex = y * sizeZ + x * (sizeZ * sizeY);
                            if (!FlatBitsetUtil.isRangeSet(bitset, baseIndex + sMinZ, baseIndex + sMaxZ)) {
                                ret = Boolean.FALSE;
                                break Label_0316;
                            }
                        }
                    }
                }
                else {
                    ret = Boolean.FALSE;
                }
            }
            else {
                ret = (Math.abs(singleAABB.minX) <= 1.0E-7 && Math.abs(singleAABB.minY) <= 1.0E-7 && Math.abs(singleAABB.minZ) <= 1.0E-7 && Math.abs(1.0 - singleAABB.maxX) <= 1.0E-7 && Math.abs(1.0 - singleAABB.maxY) <= 1.0E-7 && Math.abs(1.0 - singleAABB.maxZ) <= 1.0E-7);
            }
        }
        this.isFullBlock = ret;
        return ret;
    }
    
    @Override
    public final boolean moonrise$isFullBlock() {
        final Boolean ret = this.isFullBlock;
        if (ret != null) {
            return ret;
        }
        return this.computeFullBlock();
    }
    
    private static BlockHitResult clip(final AABB aabb, final Vec3 from, final Vec3 to, final BlockPos offset) {
        final double[] minDistanceArr = { 1.0 };
        final double diffX = to.x - from.x;
        final double diffY = to.y - from.y;
        final double diffZ = to.z - from.z;
        final Direction direction = AABB.getDirection(aabb.move(offset), from, minDistanceArr, null, diffX, diffY, diffZ);
        if (direction == null) {
            return null;
        }
        final double minDistance = minDistanceArr[0];
        return new BlockHitResult(from.add(minDistance * diffX, minDistance * diffY, minDistance * diffZ), direction, offset, false);
    }
    
    private VoxelShape calculateFaceDirect(final Direction direction, final Direction.Axis axis, final double[] coords, final double offset) {
        if (coords.length == 2 && DoubleMath.fuzzyEquals(coords[0] + offset, 0.0, 1.0E-7) && DoubleMath.fuzzyEquals(coords[1] + offset, 1.0, 1.0E-7)) {
            return this;
        }
        final boolean positiveDir = direction.getAxisDirection() == Direction.AxisDirection.POSITIVE;
        final int index = CollisionUtil.findFloor(coords, offset, positiveDir ? 0.9999999 : 1.0E-7, 0, coords.length - 1);
        return CollisionUtil.sliceShape(this, axis, index);
    }
    
    public void setShape(final float offset, final Direction direction, final VoxelShape offsetShape) {
        final int index = getIndexForOffsetSimplifiedShapes(offset, direction);
        VoxelShape[] offsetAndSimplifiedShapes = this.offsetAndSimplified;
        if (offsetAndSimplifiedShapes == null) {
            offsetAndSimplifiedShapes = new VoxelShape[13];
        }
        else {
            offsetAndSimplifiedShapes = offsetAndSimplifiedShapes.clone();
        }
        offsetAndSimplifiedShapes[index] = offsetShape;
        this.offsetAndSimplified = offsetAndSimplifiedShapes;
    }
    
    public VoxelShape getOffsetSimplifiedShape(final float offset, final Direction direction) {
        final VoxelShape[] offsetAndSimplified = this.offsetAndSimplified;
        return (offsetAndSimplified == null) ? null : offsetAndSimplified[getIndexForOffsetSimplifiedShapes(offset, direction)];
    }
    
    private static int getIndexForOffsetSimplifiedShapes(final float offset, final Direction direction) {
        return (offset == 0.0f) ? 0 : ((int)(2.0f * offset) + 2 * direction.get3DDataValue());
    }
    
    protected VoxelShape(final DiscreteVoxelShape shape) {
        this.shape = shape;
    }
    
    public double min(final Direction.Axis axis) {
        final CachedShapeData shapeData = this.cachedShapeData;
        switch (axis) {
            case X: {
                final int idx = shapeData.minFullX();
                return (idx >= shapeData.sizeX()) ? Double.POSITIVE_INFINITY : (this.rootCoordinatesX[idx] + this.offsetX);
            }
            case Y: {
                final int idx = shapeData.minFullY();
                return (idx >= shapeData.sizeY()) ? Double.POSITIVE_INFINITY : (this.rootCoordinatesY[idx] + this.offsetY);
            }
            case Z: {
                final int idx = shapeData.minFullZ();
                return (idx >= shapeData.sizeZ()) ? Double.POSITIVE_INFINITY : (this.rootCoordinatesZ[idx] + this.offsetZ);
            }
            default: {
                return Double.POSITIVE_INFINITY;
            }
        }
    }
    
    public double max(final Direction.Axis axis) {
        final CachedShapeData shapeData = this.cachedShapeData;
        switch (axis) {
            case X: {
                final int idx = shapeData.maxFullX();
                return (idx <= 0) ? Double.NEGATIVE_INFINITY : (this.rootCoordinatesX[idx] + this.offsetX);
            }
            case Y: {
                final int idx = shapeData.maxFullY();
                return (idx <= 0) ? Double.NEGATIVE_INFINITY : (this.rootCoordinatesY[idx] + this.offsetY);
            }
            case Z: {
                final int idx = shapeData.maxFullZ();
                return (idx <= 0) ? Double.NEGATIVE_INFINITY : (this.rootCoordinatesZ[idx] + this.offsetZ);
            }
            default: {
                return Double.NEGATIVE_INFINITY;
            }
        }
    }
    
    public AABB bounds() {
        if (this.isEmpty) {
            throw Util.pauseInIde(new UnsupportedOperationException("No bounds for empty shape."));
        }
        AABB cached = this.cachedBounds;
        if (cached != null) {
            return cached;
        }
        final CachedShapeData shapeData = this.cachedShapeData;
        final double[] coordsX = this.rootCoordinatesX;
        final double[] coordsY = this.rootCoordinatesY;
        final double[] coordsZ = this.rootCoordinatesZ;
        final double offX = this.offsetX;
        final double offY = this.offsetY;
        final double offZ = this.offsetZ;
        cached = new AABB(coordsX[shapeData.minFullX()] + offX, coordsY[shapeData.minFullY()] + offY, coordsZ[shapeData.minFullZ()] + offZ, coordsX[shapeData.maxFullX()] + offX, coordsY[shapeData.maxFullY()] + offY, coordsZ[shapeData.maxFullZ()] + offZ);
        return this.cachedBounds = cached;
    }
    
    public VoxelShape singleEncompassing() {
        if (this.isEmpty) {
            return Shapes.empty();
        }
        return Shapes.create(this.bounds());
    }
    
    protected double get(final Direction.Axis axis, final int index) {
        final int idx = index;
        switch (axis) {
            case X: {
                return this.rootCoordinatesX[idx] + this.offsetX;
            }
            case Y: {
                return this.rootCoordinatesY[idx] + this.offsetY;
            }
            case Z: {
                return this.rootCoordinatesZ[idx] + this.offsetZ;
            }
            default: {
                throw new IllegalStateException("Unknown axis: " + String.valueOf(axis));
            }
        }
    }
    
    public abstract DoubleList getCoords(final Direction.Axis p0);
    
    public boolean isEmpty() {
        return this.isEmpty;
    }
    
    public VoxelShape move(final Vec3 offset) {
        return this.move(offset.x, offset.y, offset.z);
    }
    
    public VoxelShape move(final Vec3i offset) {
        return this.move(offset.getX(), offset.getY(), offset.getZ());
    }
    
    public VoxelShape move(final double xOffset, final double yOffset, final double zOffset) {
        if (this.isEmpty) {
            return Shapes.empty();
        }
        final ArrayVoxelShape ret = new ArrayVoxelShape(this.shape, offsetList(this.rootCoordinatesX, this.offsetX + xOffset), offsetList(this.rootCoordinatesY, this.offsetY + yOffset), offsetList(this.rootCoordinatesZ, this.offsetZ + zOffset));
        final CachedToAABBs cachedToAABBs = this.cachedToAABBs;
        if (cachedToAABBs != null) {
            ret.cachedToAABBs = CachedToAABBs.offset(cachedToAABBs, xOffset, yOffset, zOffset);
        }
        return ret;
    }
    
    public VoxelShape optimize() {
        if (this.isEmpty) {
            return Shapes.empty();
        }
        if (this.singleAABBRepresentation != null) {
            return this.moonrise$isFullBlock() ? Shapes.block() : this;
        }
        final List<AABB> aabbs = this.toAabbs();
        if (aabbs.isEmpty()) {
            return Shapes.empty();
        }
        if (aabbs.size() == 1) {
            final AABB singleAABB = aabbs.get(0);
            final VoxelShape ret = Shapes.create(singleAABB);
            if (ret.cachedToAABBs == null) {
                ret.cachedToAABBs = this.cachedToAABBs;
            }
            return ret;
        }
        final VoxelShape[] tmp = new VoxelShape[aabbs.size()];
        for (int i = 0, len = aabbs.size(); i < len; ++i) {
            tmp[i] = Shapes.create(aabbs.get(i));
        }
        int newSize;
        for (int size = aabbs.size(); size > 1; size = newSize) {
            newSize = 0;
            for (int j = 0; j < size; j += 2) {
                final int next = j + 1;
                if (next >= size) {
                    tmp[newSize++] = tmp[j];
                    break;
                }
                final VoxelShape first = tmp[j];
                final VoxelShape second = tmp[next];
                tmp[newSize++] = Shapes.joinUnoptimized(first, second, BooleanOp.OR);
            }
        }
        final VoxelShape ret2 = tmp[0];
        if (ret2.cachedToAABBs == null) {
            ret2.cachedToAABBs = this.cachedToAABBs;
        }
        return ret2;
    }
    
    public void forAllEdges(final Shapes.DoubleLineConsumer action) {
        this.shape.forAllEdges((x1, y1, z1, x2, y2, z2) -> action.consume(this.get(Direction.Axis.X, x1), this.get(Direction.Axis.Y, y1), this.get(Direction.Axis.Z, z1), this.get(Direction.Axis.X, x2), this.get(Direction.Axis.Y, y2), this.get(Direction.Axis.Z, z2)), true);
    }
    
    public void forAllBoxes(final Shapes.DoubleLineConsumer action) {
        final DoubleList coords = this.getCoords(Direction.Axis.X);
        final DoubleList coords2 = this.getCoords(Direction.Axis.Y);
        final DoubleList coords3 = this.getCoords(Direction.Axis.Z);
        this.shape.forAllBoxes((x1, y1, z1, x2, y2, z2) -> action.consume(coords.getDouble(x1), coords1.getDouble(y1), coords2.getDouble(z1), coords.getDouble(x2), coords1.getDouble(y2), coords2.getDouble(z2)), true);
    }
    
    public List<AABB> toAabbs() {
        CachedToAABBs cachedToAABBs = this.cachedToAABBs;
        if (cachedToAABBs == null) {
            return this.toAabbsUncached();
        }
        if (!cachedToAABBs.isOffset()) {
            return cachedToAABBs.aabbs();
        }
        cachedToAABBs = cachedToAABBs.removeOffset();
        this.cachedToAABBs = cachedToAABBs;
        return cachedToAABBs.aabbs();
    }
    
    public double min(final Direction.Axis axis, final double primaryPosition, final double secondaryPosition) {
        final Direction.Axis axis2 = AxisCycle.FORWARD.cycle(axis);
        final Direction.Axis axis3 = AxisCycle.BACKWARD.cycle(axis);
        final int i = this.findIndex(axis2, primaryPosition);
        final int i2 = this.findIndex(axis3, secondaryPosition);
        final int i3 = this.shape.firstFull(axis, i, i2);
        return (i3 >= this.shape.getSize(axis)) ? Double.POSITIVE_INFINITY : this.get(axis, i3);
    }
    
    public double max(final Direction.Axis axis, final double primaryPosition, final double secondaryPosition) {
        final Direction.Axis axis2 = AxisCycle.FORWARD.cycle(axis);
        final Direction.Axis axis3 = AxisCycle.BACKWARD.cycle(axis);
        final int i = this.findIndex(axis2, primaryPosition);
        final int i2 = this.findIndex(axis3, secondaryPosition);
        final int i3 = this.shape.lastFull(axis, i, i2);
        return (i3 <= 0) ? Double.NEGATIVE_INFINITY : this.get(axis, i3);
    }
    
    protected int findIndex(final Direction.Axis axis, final double position) {
        final double value = position;
        switch (axis) {
            case X: {
                final double[] values = this.rootCoordinatesX;
                return CollisionUtil.findFloor(values, this.offsetX, value, 0, values.length - 1);
            }
            case Y: {
                final double[] values = this.rootCoordinatesY;
                return CollisionUtil.findFloor(values, this.offsetY, value, 0, values.length - 1);
            }
            case Z: {
                final double[] values = this.rootCoordinatesZ;
                return CollisionUtil.findFloor(values, this.offsetZ, value, 0, values.length - 1);
            }
            default: {
                throw new IllegalStateException("Unknown axis: " + String.valueOf(axis));
            }
        }
    }
    
    public BlockHitResult clip(final Vec3 startVec, final Vec3 endVec, final BlockPos pos) {
        if (this.isEmpty) {
            return null;
        }
        final Vec3 directionOpposite = endVec.subtract(startVec);
        if (directionOpposite.lengthSqr() < 1.0E-7) {
            return null;
        }
        final Vec3 fromBehind = startVec.add(directionOpposite.scale(0.001));
        final double fromBehindOffsetX = fromBehind.x - pos.getX();
        final double fromBehindOffsetY = fromBehind.y - pos.getY();
        final double fromBehindOffsetZ = fromBehind.z - pos.getZ();
        final AABB singleAABB = this.singleAABBRepresentation;
        if (singleAABB != null) {
            if (singleAABB.contains(fromBehindOffsetX, fromBehindOffsetY, fromBehindOffsetZ)) {
                return new BlockHitResult(fromBehind, Direction.getApproximateNearest(directionOpposite.x, directionOpposite.y, directionOpposite.z).getOpposite(), pos, true);
            }
            return clip(singleAABB, startVec, endVec, pos);
        }
        else {
            if (CollisionUtil.strictlyContains(this, fromBehindOffsetX, fromBehindOffsetY, fromBehindOffsetZ)) {
                return new BlockHitResult(fromBehind, Direction.getApproximateNearest(directionOpposite.x, directionOpposite.y, directionOpposite.z).getOpposite(), pos, true);
            }
            return AABB.clip(this.toAabbs(), startVec, endVec, pos);
        }
    }
    
    public Optional<Vec3> closestPointTo(final Vec3 point) {
        if (this.isEmpty) {
            return Optional.empty();
        }
        Vec3 ret = null;
        double retDistance = Double.MAX_VALUE;
        final List<AABB> aabbs = this.toAabbs();
        for (int i = 0, len = aabbs.size(); i < len; ++i) {
            final AABB aabb = aabbs.get(i);
            final double x = Mth.clamp(point.x, aabb.minX, aabb.maxX);
            final double y = Mth.clamp(point.y, aabb.minY, aabb.maxY);
            final double z = Mth.clamp(point.z, aabb.minZ, aabb.maxZ);
            final double dist = point.distanceToSqr(x, y, z);
            if (dist < retDistance) {
                ret = new Vec3(x, y, z);
                retDistance = dist;
            }
        }
        return Optional.ofNullable(ret);
    }
    
    public VoxelShape getFaceShape(final Direction side) {
        if (!this.isEmpty() && this != Shapes.block()) {
            if (this.faces != null) {
                final VoxelShape voxelShape = this.faces[side.ordinal()];
                if (voxelShape != null) {
                    return voxelShape;
                }
            }
            else {
                this.faces = new VoxelShape[6];
            }
            final VoxelShape voxelShape = this.calculateFace(side);
            return this.faces[side.ordinal()] = voxelShape;
        }
        return this;
    }
    
    private VoxelShape calculateFace(final Direction side) {
        final Direction.Axis axis = side.getAxis();
        switch (axis) {
            case X: {
                return this.calculateFaceDirect(side, axis, this.rootCoordinatesX, this.offsetX);
            }
            case Y: {
                return this.calculateFaceDirect(side, axis, this.rootCoordinatesY, this.offsetY);
            }
            case Z: {
                return this.calculateFaceDirect(side, axis, this.rootCoordinatesZ, this.offsetZ);
            }
            default: {
                throw new IllegalStateException("Unknown axis: " + String.valueOf(axis));
            }
        }
    }
    
    protected boolean isCubeLike() {
        for (final Direction.Axis axis : Direction.Axis.VALUES) {
            if (!this.isCubeLikeAlong(axis)) {
                return false;
            }
        }
        return true;
    }
    
    private boolean isCubeLikeAlong(final Direction.Axis axis) {
        final DoubleList coords = this.getCoords(axis);
        return coords.size() == 2 && DoubleMath.fuzzyEquals(coords.getDouble(0), 0.0, 1.0E-7) && DoubleMath.fuzzyEquals(coords.getDouble(1), 1.0, 1.0E-7);
    }
    
    public double collide(final Direction.Axis axis, final AABB source, final double source_move) {
        if (this.isEmpty) {
            return source_move;
        }
        if (Math.abs(source_move) < 1.0E-7) {
            return 0.0;
        }
        switch (axis) {
            case X: {
                return CollisionUtil.collideX(this, source, source_move);
            }
            case Y: {
                return CollisionUtil.collideY(this, source, source_move);
            }
            case Z: {
                return CollisionUtil.collideZ(this, source, source_move);
            }
            default: {
                throw new RuntimeException("Unknown axis: " + String.valueOf(axis));
            }
        }
    }
    
    protected double collideX(final AxisCycle movementAxis, final AABB collisionBox, double desiredOffset) {
        if (this.isEmpty()) {
            return desiredOffset;
        }
        if (Math.abs(desiredOffset) < 1.0E-7) {
            return 0.0;
        }
        final AxisCycle axisCycle = movementAxis.inverse();
        final Direction.Axis axis = axisCycle.cycle(Direction.Axis.X);
        final Direction.Axis axis2 = axisCycle.cycle(Direction.Axis.Y);
        final Direction.Axis axis3 = axisCycle.cycle(Direction.Axis.Z);
        final double d = collisionBox.max(axis);
        final double d2 = collisionBox.min(axis);
        final int i = this.findIndex(axis, d2 + 1.0E-7);
        final int i2 = this.findIndex(axis, d - 1.0E-7);
        final int max = Math.max(0, this.findIndex(axis2, collisionBox.min(axis2) + 1.0E-7));
        final int min = Math.min(this.shape.getSize(axis2), this.findIndex(axis2, collisionBox.max(axis2) - 1.0E-7) + 1);
        final int max2 = Math.max(0, this.findIndex(axis3, collisionBox.min(axis3) + 1.0E-7));
        final int min2 = Math.min(this.shape.getSize(axis3), this.findIndex(axis3, collisionBox.max(axis3) - 1.0E-7) + 1);
        final int size = this.shape.getSize(axis);
        if (desiredOffset > 0.0) {
            for (int i3 = i2 + 1; i3 < size; ++i3) {
                for (int i4 = max; i4 < min; ++i4) {
                    for (int i5 = max2; i5 < min2; ++i5) {
                        if (this.shape.isFullWide(axisCycle, i3, i4, i5)) {
                            final double d3 = this.get(axis, i3) - d;
                            if (d3 >= -1.0E-7) {
                                desiredOffset = Math.min(desiredOffset, d3);
                            }
                            return desiredOffset;
                        }
                    }
                }
            }
        }
        else if (desiredOffset < 0.0) {
            for (int i3 = i - 1; i3 >= 0; --i3) {
                for (int i4 = max; i4 < min; ++i4) {
                    for (int i4x = max2; i4x < min2; ++i4x) {
                        if (this.shape.isFullWide(axisCycle, i3, i4, i4x)) {
                            final double d3 = this.get(axis, i3 + 1) - d2;
                            if (d3 <= 1.0E-7) {
                                desiredOffset = Math.max(desiredOffset, d3);
                            }
                            return desiredOffset;
                        }
                    }
                }
            }
        }
        return desiredOffset;
    }
    
    @Override
    public boolean equals(final Object other) {
        return super.equals(other);
    }
    
    @Override
    public String toString() {
        return this.isEmpty() ? "EMPTY" : ("VoxelShape[" + String.valueOf(this.bounds()));
    }
}
