// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.phys;

import org.joml.Vector3fc;
import net.minecraft.util.Mth;
import java.util.List;
import java.util.Iterator;
import java.util.Optional;
import org.joml.Vector3f;
import net.minecraft.core.Direction;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.core.BlockPos;

public class AABB
{
    private static final double EPSILON = 1.0E-7;
    public final double minX;
    public final double minY;
    public final double minZ;
    public final double maxX;
    public final double maxY;
    public final double maxZ;
    
    public AABB(final double x1, final double y1, final double z1, final double x2, final double y2, final double z2) {
        this.minX = Math.min(x1, x2);
        this.minY = Math.min(y1, y2);
        this.minZ = Math.min(z1, z2);
        this.maxX = Math.max(x1, x2);
        this.maxY = Math.max(y1, y2);
        this.maxZ = Math.max(z1, z2);
    }
    
    public AABB(final BlockPos pos) {
        this(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1);
    }
    
    public AABB(final Vec3 start, final Vec3 end) {
        this(start.x, start.y, start.z, end.x, end.y, end.z);
    }
    
    public static AABB of(final BoundingBox mutableBox) {
        return new AABB(mutableBox.minX(), mutableBox.minY(), mutableBox.minZ(), mutableBox.maxX() + 1, mutableBox.maxY() + 1, mutableBox.maxZ() + 1);
    }
    
    public static AABB unitCubeFromLowerCorner(final Vec3 vector) {
        return new AABB(vector.x, vector.y, vector.z, vector.x + 1.0, vector.y + 1.0, vector.z + 1.0);
    }
    
    public static AABB encapsulatingFullBlocks(final BlockPos startPos, final BlockPos endPos) {
        return new AABB(Math.min(startPos.getX(), endPos.getX()), Math.min(startPos.getY(), endPos.getY()), Math.min(startPos.getZ(), endPos.getZ()), Math.max(startPos.getX(), endPos.getX()) + 1, Math.max(startPos.getY(), endPos.getY()) + 1, Math.max(startPos.getZ(), endPos.getZ()) + 1);
    }
    
    public AABB setMinX(final double minX) {
        return new AABB(minX, this.minY, this.minZ, this.maxX, this.maxY, this.maxZ);
    }
    
    public AABB setMinY(final double minY) {
        return new AABB(this.minX, minY, this.minZ, this.maxX, this.maxY, this.maxZ);
    }
    
    public AABB setMinZ(final double minZ) {
        return new AABB(this.minX, this.minY, minZ, this.maxX, this.maxY, this.maxZ);
    }
    
    public AABB setMaxX(final double maxX) {
        return new AABB(this.minX, this.minY, this.minZ, maxX, this.maxY, this.maxZ);
    }
    
    public AABB setMaxY(final double maxY) {
        return new AABB(this.minX, this.minY, this.minZ, this.maxX, maxY, this.maxZ);
    }
    
    public AABB setMaxZ(final double maxZ) {
        return new AABB(this.minX, this.minY, this.minZ, this.maxX, this.maxY, maxZ);
    }
    
    public double min(final Direction.Axis axis) {
        return switch (axis.ordinal()) {
            case 0 -> this.minX;
            case 1 -> this.minY;
            default -> this.minZ;
        };
    }
    
    public double max(final Direction.Axis axis) {
        return switch (axis.ordinal()) {
            case 0 -> this.maxX;
            case 1 -> this.maxY;
            default -> this.maxZ;
        };
    }
    
    @Override
    public boolean equals(final Object other) {
        if (this != other) {
            if (other instanceof final AABB aabb) {
                if (Double.compare(aabb.minX, this.minX) == 0 && Double.compare(aabb.minY, this.minY) == 0 && Double.compare(aabb.minZ, this.minZ) == 0 && Double.compare(aabb.maxX, this.maxX) == 0 && Double.compare(aabb.maxY, this.maxY) == 0 && Double.compare(aabb.maxZ, this.maxZ) == 0) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
    
    @Override
    public int hashCode() {
        long l = Double.doubleToLongBits(this.minX);
        int i = (int)(l ^ l >>> 32);
        l = Double.doubleToLongBits(this.minY);
        i = 31 * i + (int)(l ^ l >>> 32);
        l = Double.doubleToLongBits(this.minZ);
        i = 31 * i + (int)(l ^ l >>> 32);
        l = Double.doubleToLongBits(this.maxX);
        i = 31 * i + (int)(l ^ l >>> 32);
        l = Double.doubleToLongBits(this.maxY);
        i = 31 * i + (int)(l ^ l >>> 32);
        l = Double.doubleToLongBits(this.maxZ);
        return 31 * i + (int)(l ^ l >>> 32);
    }
    
    public AABB contract(final double x, final double y, final double z) {
        double d = this.minX;
        double d2 = this.minY;
        double d3 = this.minZ;
        double d4 = this.maxX;
        double d5 = this.maxY;
        double d6 = this.maxZ;
        if (x < 0.0) {
            d -= x;
        }
        else if (x > 0.0) {
            d4 -= x;
        }
        if (y < 0.0) {
            d2 -= y;
        }
        else if (y > 0.0) {
            d5 -= y;
        }
        if (z < 0.0) {
            d3 -= z;
        }
        else if (z > 0.0) {
            d6 -= z;
        }
        return new AABB(d, d2, d3, d4, d5, d6);
    }
    
    public AABB expandTowards(final Vec3 vector) {
        return this.expandTowards(vector.x, vector.y, vector.z);
    }
    
    public AABB expandTowards(final double x, final double y, final double z) {
        double d = this.minX;
        double d2 = this.minY;
        double d3 = this.minZ;
        double d4 = this.maxX;
        double d5 = this.maxY;
        double d6 = this.maxZ;
        if (x < 0.0) {
            d += x;
        }
        else if (x > 0.0) {
            d4 += x;
        }
        if (y < 0.0) {
            d2 += y;
        }
        else if (y > 0.0) {
            d5 += y;
        }
        if (z < 0.0) {
            d3 += z;
        }
        else if (z > 0.0) {
            d6 += z;
        }
        return new AABB(d, d2, d3, d4, d5, d6);
    }
    
    public AABB inflate(final double x, final double y, final double z) {
        final double d = this.minX - x;
        final double d2 = this.minY - y;
        final double d3 = this.minZ - z;
        final double d4 = this.maxX + x;
        final double d5 = this.maxY + y;
        final double d6 = this.maxZ + z;
        return new AABB(d, d2, d3, d4, d5, d6);
    }
    
    public AABB inflate(final double value) {
        return this.inflate(value, value, value);
    }
    
    public AABB intersect(final AABB other) {
        final double max = Math.max(this.minX, other.minX);
        final double max2 = Math.max(this.minY, other.minY);
        final double max3 = Math.max(this.minZ, other.minZ);
        final double min = Math.min(this.maxX, other.maxX);
        final double min2 = Math.min(this.maxY, other.maxY);
        final double min3 = Math.min(this.maxZ, other.maxZ);
        return new AABB(max, max2, max3, min, min2, min3);
    }
    
    public AABB minmax(final AABB other) {
        final double min = Math.min(this.minX, other.minX);
        final double min2 = Math.min(this.minY, other.minY);
        final double min3 = Math.min(this.minZ, other.minZ);
        final double max = Math.max(this.maxX, other.maxX);
        final double max2 = Math.max(this.maxY, other.maxY);
        final double max3 = Math.max(this.maxZ, other.maxZ);
        return new AABB(min, min2, min3, max, max2, max3);
    }
    
    public AABB move(final double x, final double y, final double z) {
        return new AABB(this.minX + x, this.minY + y, this.minZ + z, this.maxX + x, this.maxY + y, this.maxZ + z);
    }
    
    public AABB move(final BlockPos pos) {
        return new AABB(this.minX + pos.getX(), this.minY + pos.getY(), this.minZ + pos.getZ(), this.maxX + pos.getX(), this.maxY + pos.getY(), this.maxZ + pos.getZ());
    }
    
    public AABB move(final Vec3 vec) {
        return this.move(vec.x, vec.y, vec.z);
    }
    
    public AABB move(final Vector3f vec) {
        return this.move(vec.x, vec.y, vec.z);
    }
    
    public boolean intersects(final AABB other) {
        return this.intersects(other.minX, other.minY, other.minZ, other.maxX, other.maxY, other.maxZ);
    }
    
    public boolean intersects(final double x1, final double y1, final double z1, final double x2, final double y2, final double z2) {
        return this.minX < x2 && this.maxX > x1 && this.minY < y2 && this.maxY > y1 && this.minZ < z2 && this.maxZ > z1;
    }
    
    public boolean intersects(final Vec3 min, final Vec3 max) {
        return this.intersects(Math.min(min.x, max.x), Math.min(min.y, max.y), Math.min(min.z, max.z), Math.max(min.x, max.x), Math.max(min.y, max.y), Math.max(min.z, max.z));
    }
    
    public boolean intersects(final BlockPos pos) {
        return this.intersects(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1);
    }
    
    public boolean contains(final Vec3 vec) {
        return this.contains(vec.x, vec.y, vec.z);
    }
    
    public boolean contains(final double x, final double y, final double z) {
        return x >= this.minX && x < this.maxX && y >= this.minY && y < this.maxY && z >= this.minZ && z < this.maxZ;
    }
    
    public double getSize() {
        final double xsize = this.getXsize();
        final double ysize = this.getYsize();
        final double zsize = this.getZsize();
        return (xsize + ysize + zsize) / 3.0;
    }
    
    public double getXsize() {
        return this.maxX - this.minX;
    }
    
    public double getYsize() {
        return this.maxY - this.minY;
    }
    
    public double getZsize() {
        return this.maxZ - this.minZ;
    }
    
    public AABB deflate(final double x, final double y, final double z) {
        return this.inflate(-x, -y, -z);
    }
    
    public AABB deflate(final double value) {
        return this.inflate(-value);
    }
    
    public Optional<Vec3> clip(final Vec3 from, final Vec3 to) {
        return clip(this.minX, this.minY, this.minZ, this.maxX, this.maxY, this.maxZ, from, to);
    }
    
    public static Optional<Vec3> clip(final double minX, final double minY, final double minZ, final double maxX, final double maxY, final double maxZ, final Vec3 from, final Vec3 to) {
        final double[] doubles = { 1.0 };
        final double d = to.x - from.x;
        final double d2 = to.y - from.y;
        final double d3 = to.z - from.z;
        final Direction direction = getDirection(minX, minY, minZ, maxX, maxY, maxZ, from, doubles, null, d, d2, d3);
        if (direction == null) {
            return Optional.empty();
        }
        final double d4 = doubles[0];
        return Optional.of(from.add(d4 * d, d4 * d2, d4 * d3));
    }
    
    public static BlockHitResult clip(final Iterable<AABB> boxes, final Vec3 start, final Vec3 end, final BlockPos pos) {
        final double[] doubles = { 1.0 };
        Direction direction = null;
        final double d = end.x - start.x;
        final double d2 = end.y - start.y;
        final double d3 = end.z - start.z;
        for (final AABB aabb : boxes) {
            direction = getDirection(aabb.move(pos), start, doubles, direction, d, d2, d3);
        }
        if (direction == null) {
            return null;
        }
        final double d4 = doubles[0];
        return new BlockHitResult(start.add(d4 * d, d4 * d2, d4 * d3), direction, pos, false);
    }
    
    public static Direction getDirection(final AABB aabb, final Vec3 start, final double[] minDistance, final Direction facing, final double deltaX, final double deltaY, final double deltaZ) {
        return getDirection(aabb.minX, aabb.minY, aabb.minZ, aabb.maxX, aabb.maxY, aabb.maxZ, start, minDistance, facing, deltaX, deltaY, deltaZ);
    }
    
    private static Direction getDirection(final double minX, final double minY, final double minZ, final double maxX, final double maxY, final double maxZ, final Vec3 start, final double[] minDistance, Direction facing, final double deltaX, final double deltaY, final double deltaZ) {
        if (deltaX > 1.0E-7) {
            facing = clipPoint(minDistance, facing, deltaX, deltaY, deltaZ, minX, minY, maxY, minZ, maxZ, Direction.WEST, start.x, start.y, start.z);
        }
        else if (deltaX < -1.0E-7) {
            facing = clipPoint(minDistance, facing, deltaX, deltaY, deltaZ, maxX, minY, maxY, minZ, maxZ, Direction.EAST, start.x, start.y, start.z);
        }
        if (deltaY > 1.0E-7) {
            facing = clipPoint(minDistance, facing, deltaY, deltaZ, deltaX, minY, minZ, maxZ, minX, maxX, Direction.DOWN, start.y, start.z, start.x);
        }
        else if (deltaY < -1.0E-7) {
            facing = clipPoint(minDistance, facing, deltaY, deltaZ, deltaX, maxY, minZ, maxZ, minX, maxX, Direction.UP, start.y, start.z, start.x);
        }
        if (deltaZ > 1.0E-7) {
            facing = clipPoint(minDistance, facing, deltaZ, deltaX, deltaY, minZ, minX, maxX, minY, maxY, Direction.NORTH, start.z, start.x, start.y);
        }
        else if (deltaZ < -1.0E-7) {
            facing = clipPoint(minDistance, facing, deltaZ, deltaX, deltaY, maxZ, minX, maxX, minY, maxY, Direction.SOUTH, start.z, start.x, start.y);
        }
        return facing;
    }
    
    private static Direction clipPoint(final double[] minDistance, final Direction prevDirection, final double distanceSide, final double distanceOtherA, final double distanceOtherB, final double minSide, final double minOtherA, final double maxOtherA, final double minOtherB, final double maxOtherB, final Direction hitSide, final double startSide, final double startOtherA, final double startOtherB) {
        final double d = (minSide - startSide) / distanceSide;
        final double d2 = startOtherA + d * distanceOtherA;
        final double d3 = startOtherB + d * distanceOtherB;
        if (0.0 < d && d < minDistance[0] && minOtherA - 1.0E-7 < d2 && d2 < maxOtherA + 1.0E-7 && minOtherB - 1.0E-7 < d3 && d3 < maxOtherB + 1.0E-7) {
            minDistance[0] = d;
            return hitSide;
        }
        return prevDirection;
    }
    
    public final boolean collidedAlongVector(final Vec3 vector, final AABB aabb) {
        final Vec3 center = this.getCenter();
        final Vec3 vec3 = center.add(vector);
        final AABB aabb2 = aabb.inflate(this.getXsize() * 0.5, this.getYsize() * 0.5, this.getZsize() * 0.5);
        return aabb2.contains(vec3) || aabb2.contains(center) || aabb2.clip(center, vec3).isPresent();
    }
    
    public boolean collidedAlongVector(final Vec3 vector, final List<AABB> boxes) {
        final Vec3 center = this.getCenter();
        final Vec3 vec3 = center.add(vector);
        for (final AABB aabb : boxes) {
            final AABB aabb2 = aabb.inflate(this.getXsize() * 0.5 - 1.0E-7, this.getYsize() * 0.5 - 1.0E-7, this.getZsize() * 0.5 - 1.0E-7);
            if (aabb2.contains(vec3) || aabb2.contains(center)) {
                return true;
            }
            if (aabb2.clip(center, vec3).isPresent()) {
                return true;
            }
        }
        return false;
    }
    
    public double distanceToSqr(final Vec3 vec) {
        final double max = Math.max(Math.max(this.minX - vec.x, vec.x - this.maxX), 0.0);
        final double max2 = Math.max(Math.max(this.minY - vec.y, vec.y - this.maxY), 0.0);
        final double max3 = Math.max(Math.max(this.minZ - vec.z, vec.z - this.maxZ), 0.0);
        return Mth.lengthSquared(max, max2, max3);
    }
    
    public double distanceToSqr(final AABB box) {
        final double max = Math.max(Math.max(this.minX - box.maxX, box.minX - this.maxX), 0.0);
        final double max2 = Math.max(Math.max(this.minY - box.maxY, box.minY - this.maxY), 0.0);
        final double max3 = Math.max(Math.max(this.minZ - box.maxZ, box.minZ - this.maxZ), 0.0);
        return Mth.lengthSquared(max, max2, max3);
    }
    
    @Override
    public String toString() {
        return "AABB[" + this.minX + ", " + this.minY + ", " + this.minZ + "] -> [" + this.maxX + ", " + this.maxY + ", " + this.maxZ;
    }
    
    public boolean hasNaN() {
        return Double.isNaN(this.minX) || Double.isNaN(this.minY) || Double.isNaN(this.minZ) || Double.isNaN(this.maxX) || Double.isNaN(this.maxY) || Double.isNaN(this.maxZ);
    }
    
    public Vec3 getCenter() {
        return new Vec3(Mth.lerp(0.5, this.minX, this.maxX), Mth.lerp(0.5, this.minY, this.maxY), Mth.lerp(0.5, this.minZ, this.maxZ));
    }
    
    public Vec3 getBottomCenter() {
        return new Vec3(Mth.lerp(0.5, this.minX, this.maxX), this.minY, Mth.lerp(0.5, this.minZ, this.maxZ));
    }
    
    public Vec3 getMinPosition() {
        return new Vec3(this.minX, this.minY, this.minZ);
    }
    
    public Vec3 getMaxPosition() {
        return new Vec3(this.maxX, this.maxY, this.maxZ);
    }
    
    public static AABB ofSize(final Vec3 center, final double xSize, final double ySize, final double zSize) {
        return new AABB(center.x - xSize / 2.0, center.y - ySize / 2.0, center.z - zSize / 2.0, center.x + xSize / 2.0, center.y + ySize / 2.0, center.z + zSize / 2.0);
    }
    
    public static class Builder
    {
        private float minX;
        private float minY;
        private float minZ;
        private float maxX;
        private float maxY;
        private float maxZ;
        
        public Builder() {
            this.minX = Float.POSITIVE_INFINITY;
            this.minY = Float.POSITIVE_INFINITY;
            this.minZ = Float.POSITIVE_INFINITY;
            this.maxX = Float.NEGATIVE_INFINITY;
            this.maxY = Float.NEGATIVE_INFINITY;
            this.maxZ = Float.NEGATIVE_INFINITY;
        }
        
        public void include(final Vector3fc pos) {
            this.minX = Math.min(this.minX, pos.x());
            this.minY = Math.min(this.minY, pos.y());
            this.minZ = Math.min(this.minZ, pos.z());
            this.maxX = Math.max(this.maxX, pos.x());
            this.maxY = Math.max(this.maxY, pos.y());
            this.maxZ = Math.max(this.maxZ, pos.z());
        }
        
        public AABB build() {
            return new AABB(this.minX, this.minY, this.minZ, this.maxX, this.maxY, this.maxZ);
        }
    }
}
