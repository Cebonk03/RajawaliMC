// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.Util;
import java.util.stream.IntStream;
import net.minecraft.world.level.LevelHeightAccessor;
import com.google.common.base.MoreObjects;
import org.joml.Vector3i;
import net.minecraft.util.Mth;
import com.mojang.serialization.DataResult;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import javax.annotation.concurrent.Immutable;

@Immutable
public class Vec3i implements Comparable<Vec3i>
{
    public static final Codec<Vec3i> CODEC;
    public static final StreamCodec<ByteBuf, Vec3i> STREAM_CODEC;
    public static final Vec3i ZERO;
    public int x;
    public int y;
    public int z;
    private static final int INT_PHI = -1640531527;
    
    public static Codec<Vec3i> offsetCodec(final int maxOffset) {
        return Vec3i.CODEC.validate(vec3i -> (Math.abs(vec3i.getX()) < maxOffset && Math.abs(vec3i.getY()) < maxOffset && Math.abs(vec3i.getZ()) < maxOffset) ? DataResult.success(vec3i) : DataResult.error(() -> "Position out of range, expected at most " + maxOffset + ": " + String.valueOf(vec3i)));
    }
    
    public Vec3i(final int x, final int y, final int z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }
    
    @Override
    public final boolean equals(final Object other) {
        if (this != other) {
            if (other instanceof final Vec3i vec3i) {
                if (this.getX() == vec3i.getX() && this.getY() == vec3i.getY() && this.getZ() == vec3i.getZ()) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
    
    @Override
    public final int hashCode() {
        final int hash = (this.x * 31337 + this.y * 961 + this.z) * -1640531527;
        return hash ^ hash >>> 16;
    }
    
    @Override
    public int compareTo(final Vec3i other) {
        if (this.getY() == other.getY()) {
            return (this.getZ() == other.getZ()) ? (this.getX() - other.getX()) : (this.getZ() - other.getZ());
        }
        return this.getY() - other.getY();
    }
    
    public final int getX() {
        return this.x;
    }
    
    public final int getY() {
        return this.y;
    }
    
    public final int getZ() {
        return this.z;
    }
    
    protected Vec3i setX(final int x) {
        this.x = x;
        return this;
    }
    
    protected Vec3i setY(final int y) {
        this.y = y;
        return this;
    }
    
    protected Vec3i setZ(final int z) {
        this.z = z;
        return this;
    }
    
    public Vec3i offset(final int dx, final int dy, final int dz) {
        return (dx == 0 && dy == 0 && dz == 0) ? this : new Vec3i(this.getX() + dx, this.getY() + dy, this.getZ() + dz);
    }
    
    public Vec3i offset(final Vec3i vector) {
        return this.offset(vector.getX(), vector.getY(), vector.getZ());
    }
    
    public Vec3i subtract(final Vec3i vector) {
        return this.offset(-vector.getX(), -vector.getY(), -vector.getZ());
    }
    
    public Vec3i multiply(final int scalar) {
        if (scalar == 1) {
            return this;
        }
        return (scalar == 0) ? Vec3i.ZERO : new Vec3i(this.getX() * scalar, this.getY() * scalar, this.getZ() * scalar);
    }
    
    public Vec3i multiply(final int factorX, final int factorY, final int factorZ) {
        return new Vec3i(this.getX() * factorX, this.getY() * factorY, this.getZ() * factorZ);
    }
    
    public Vec3i above() {
        return this.above(1);
    }
    
    public Vec3i above(final int distance) {
        return this.relative(Direction.UP, distance);
    }
    
    public Vec3i below() {
        return this.below(1);
    }
    
    public Vec3i below(final int distance) {
        return this.relative(Direction.DOWN, distance);
    }
    
    public Vec3i north() {
        return this.north(1);
    }
    
    public Vec3i north(final int distance) {
        return this.relative(Direction.NORTH, distance);
    }
    
    public Vec3i south() {
        return this.south(1);
    }
    
    public Vec3i south(final int distance) {
        return this.relative(Direction.SOUTH, distance);
    }
    
    public Vec3i west() {
        return this.west(1);
    }
    
    public Vec3i west(final int distance) {
        return this.relative(Direction.WEST, distance);
    }
    
    public Vec3i east() {
        return this.east(1);
    }
    
    public Vec3i east(final int distance) {
        return this.relative(Direction.EAST, distance);
    }
    
    public Vec3i relative(final Direction direction) {
        return this.relative(direction, 1);
    }
    
    public Vec3i relative(final Direction direction, final int distance) {
        return (distance == 0) ? this : new Vec3i(this.getX() + direction.getStepX() * distance, this.getY() + direction.getStepY() * distance, this.getZ() + direction.getStepZ() * distance);
    }
    
    public Vec3i relative(final Direction.Axis axis, final int amount) {
        if (amount == 0) {
            return this;
        }
        final int i = (axis == Direction.Axis.X) ? amount : 0;
        final int i2 = (axis == Direction.Axis.Y) ? amount : 0;
        final int i3 = (axis == Direction.Axis.Z) ? amount : 0;
        return new Vec3i(this.getX() + i, this.getY() + i2, this.getZ() + i3);
    }
    
    public Vec3i cross(final Vec3i vector) {
        return new Vec3i(this.getY() * vector.getZ() - this.getZ() * vector.getY(), this.getZ() * vector.getX() - this.getX() * vector.getZ(), this.getX() * vector.getY() - this.getY() * vector.getX());
    }
    
    public boolean closerThan(final Vec3i vector, final double distance) {
        return this.distSqr(vector) < Mth.square(distance);
    }
    
    public boolean closerToCenterThan(final Position position, final double distance) {
        return this.distToCenterSqr(position) < Mth.square(distance);
    }
    
    public double distSqr(final int x, final int y, final int z) {
        final double d = this.x - x;
        final double d2 = this.y - y;
        final double d3 = this.z - z;
        return d * d + d2 * d2 + d3 * d3;
    }
    
    public double distSqr(final Vec3i vector) {
        return this.distToLowCornerSqr(vector.getX(), vector.getY(), vector.getZ());
    }
    
    public double distToCenterSqr(final Position position) {
        return this.distToCenterSqr(position.x(), position.y(), position.z());
    }
    
    public double distToCenterSqr(final double x, final double y, final double z) {
        final double d = this.getX() + 0.5 - x;
        final double d2 = this.getY() + 0.5 - y;
        final double d3 = this.getZ() + 0.5 - z;
        return d * d + d2 * d2 + d3 * d3;
    }
    
    public double distToLowCornerSqr(final double x, final double y, final double z) {
        final double d = this.getX() - x;
        final double d2 = this.getY() - y;
        final double d3 = this.getZ() - z;
        return d * d + d2 * d2 + d3 * d3;
    }
    
    public int distManhattan(final Vec3i vector) {
        final float f = (float)Math.abs(vector.getX() - this.getX());
        final float f2 = (float)Math.abs(vector.getY() - this.getY());
        final float f3 = (float)Math.abs(vector.getZ() - this.getZ());
        return (int)(f + f2 + f3);
    }
    
    public int distChessboard(final Vec3i vector) {
        final int abs = Math.abs(this.getX() - vector.getX());
        final int abs2 = Math.abs(this.getY() - vector.getY());
        final int abs3 = Math.abs(this.getZ() - vector.getZ());
        return Math.max(Math.max(abs, abs2), abs3);
    }
    
    public int get(final Direction.Axis axis) {
        return axis.choose(this.x, this.y, this.z);
    }
    
    public Vector3i toMutable() {
        return new Vector3i(this.x, this.y, this.z);
    }
    
    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this).add("x", this.getX()).add("y", this.getY()).add("z", this.getZ()).toString();
    }
    
    public String toShortString() {
        return this.getX() + ", " + this.getY() + ", " + this.getZ();
    }
    
    public final boolean isInsideBuildHeightAndWorldBoundsHorizontal(final LevelHeightAccessor levelHeightAccessor) {
        final int maxSize = 30000000;
        return this.getX() >= -maxSize && this.getZ() >= -maxSize && this.getX() < maxSize && this.getZ() < maxSize && !levelHeightAccessor.isOutsideBuildHeight(this.getY());
    }
    
    static {
        CODEC = Codec.INT_STREAM.comapFlatMap(positions -> Util.fixedSize(positions, 3).map(positions1 -> new Vec3i(positions1[0], positions1[1], positions1[2])), vec3i -> IntStream.of(vec3i.getX(), vec3i.getY(), vec3i.getZ()));
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super ByteBuf, Integer>)ByteBufCodecs.VAR_INT, Vec3i::getX, (StreamCodec<? super ByteBuf, Integer>)ByteBufCodecs.VAR_INT, Vec3i::getY, (StreamCodec<? super ByteBuf, Integer>)ByteBufCodecs.VAR_INT, Vec3i::getZ, Vec3i::new);
        ZERO = new Vec3i(0, 0, 0);
    }
}
