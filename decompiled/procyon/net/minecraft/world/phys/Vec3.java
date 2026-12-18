// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.phys;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.Util;
import com.mojang.serialization.DataResult;
import java.util.List;
import org.joml.Vector3f;
import net.minecraft.core.Direction;
import java.util.EnumSet;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Mth;
import org.joml.Vector3fc;
import net.minecraft.core.Vec3i;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import net.minecraft.core.Position;

public class Vec3 implements Position
{
    public static final Codec<Vec3> CODEC;
    public static final StreamCodec<ByteBuf, Vec3> STREAM_CODEC;
    public static final Vec3 ZERO;
    public static final Vec3 X_AXIS;
    public static final Vec3 Y_AXIS;
    public static final Vec3 Z_AXIS;
    public final double x;
    public final double y;
    public final double z;
    
    public static Vec3 atLowerCornerOf(final Vec3i toCopy) {
        return new Vec3(toCopy.getX(), toCopy.getY(), toCopy.getZ());
    }
    
    public static Vec3 atLowerCornerWithOffset(final Vec3i toCopy, final double offsetX, final double offsetY, final double offsetZ) {
        return new Vec3(toCopy.getX() + offsetX, toCopy.getY() + offsetY, toCopy.getZ() + offsetZ);
    }
    
    public static Vec3 atCenterOf(final Vec3i toCopy) {
        return atLowerCornerWithOffset(toCopy, 0.5, 0.5, 0.5);
    }
    
    public static Vec3 atBottomCenterOf(final Vec3i toCopy) {
        return atLowerCornerWithOffset(toCopy, 0.5, 0.0, 0.5);
    }
    
    public static Vec3 upFromBottomCenterOf(final Vec3i toCopy, final double verticalOffset) {
        return atLowerCornerWithOffset(toCopy, 0.5, verticalOffset, 0.5);
    }
    
    public Vec3(final double x, final double y, final double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }
    
    public Vec3(final Vector3fc vector) {
        this(vector.x(), vector.y(), vector.z());
    }
    
    public Vec3(final Vec3i vector) {
        this(vector.getX(), vector.getY(), vector.getZ());
    }
    
    public Vec3 vectorTo(final Vec3 vec) {
        return new Vec3(vec.x - this.x, vec.y - this.y, vec.z - this.z);
    }
    
    public Vec3 normalize() {
        final double squareRoot = Math.sqrt(this.x * this.x + this.y * this.y + this.z * this.z);
        return (squareRoot < 9.999999747378752E-6) ? Vec3.ZERO : new Vec3(this.x / squareRoot, this.y / squareRoot, this.z / squareRoot);
    }
    
    public double dot(final Vec3 vec) {
        return this.x * vec.x + this.y * vec.y + this.z * vec.z;
    }
    
    public Vec3 cross(final Vec3 vec) {
        return new Vec3(this.y * vec.z - this.z * vec.y, this.z * vec.x - this.x * vec.z, this.x * vec.y - this.y * vec.x);
    }
    
    public Vec3 subtract(final Vec3 vec) {
        return this.subtract(vec.x, vec.y, vec.z);
    }
    
    public Vec3 subtract(final double amount) {
        return this.subtract(amount, amount, amount);
    }
    
    public Vec3 subtract(final double x, final double y, final double z) {
        return this.add(-x, -y, -z);
    }
    
    public Vec3 add(final double amount) {
        return this.add(amount, amount, amount);
    }
    
    public Vec3 add(final Vec3 vec) {
        return this.add(vec.x, vec.y, vec.z);
    }
    
    public Vec3 add(final double x, final double y, final double z) {
        return new Vec3(this.x + x, this.y + y, this.z + z);
    }
    
    public boolean closerThan(final Position pos, final double distance) {
        return this.distanceToSqr(pos.x(), pos.y(), pos.z()) < distance * distance;
    }
    
    public double distanceTo(final Vec3 vec) {
        final double d = vec.x - this.x;
        final double d2 = vec.y - this.y;
        final double d3 = vec.z - this.z;
        return Math.sqrt(d * d + d2 * d2 + d3 * d3);
    }
    
    public double distanceToSqr(final Vec3 vec) {
        final double d = vec.x - this.x;
        final double d2 = vec.y - this.y;
        final double d3 = vec.z - this.z;
        return d * d + d2 * d2 + d3 * d3;
    }
    
    public double distanceToSqr(final double x, final double y, final double z) {
        final double d = x - this.x;
        final double d2 = y - this.y;
        final double d3 = z - this.z;
        return d * d + d2 * d2 + d3 * d3;
    }
    
    public boolean closerThan(final Vec3 pos, final double horizontalDistance, final double verticalDistance) {
        final double d = pos.x() - this.x;
        final double d2 = pos.y() - this.y;
        final double d3 = pos.z() - this.z;
        return Mth.lengthSquared(d, d3) < Mth.square(horizontalDistance) && Math.abs(d2) < verticalDistance;
    }
    
    public Vec3 scale(final double factor) {
        return this.multiply(factor, factor, factor);
    }
    
    public Vec3 reverse() {
        return this.scale(-1.0);
    }
    
    public Vec3 multiply(final Vec3 vec) {
        return this.multiply(vec.x, vec.y, vec.z);
    }
    
    public Vec3 multiply(final double factorX, final double factorY, final double factorZ) {
        return new Vec3(this.x * factorX, this.y * factorY, this.z * factorZ);
    }
    
    public Vec3 horizontal() {
        return new Vec3(this.x, 0.0, this.z);
    }
    
    public Vec3 offsetRandom(final RandomSource random, final float factor) {
        return this.add((random.nextFloat() - 0.5f) * factor, (random.nextFloat() - 0.5f) * factor, (random.nextFloat() - 0.5f) * factor);
    }
    
    public Vec3 offsetRandomXZ(final RandomSource random, final float factor) {
        return this.add((random.nextFloat() - 0.5f) * factor, 0.0, (random.nextFloat() - 0.5f) * factor);
    }
    
    public double length() {
        return Math.sqrt(this.x * this.x + this.y * this.y + this.z * this.z);
    }
    
    public double lengthSqr() {
        return this.x * this.x + this.y * this.y + this.z * this.z;
    }
    
    public double horizontalDistance() {
        return Math.sqrt(this.x * this.x + this.z * this.z);
    }
    
    public double horizontalDistanceSqr() {
        return this.x * this.x + this.z * this.z;
    }
    
    @Override
    public boolean equals(final Object other) {
        if (this != other) {
            if (other instanceof final Vec3 vec3) {
                if (Double.compare(vec3.x, this.x) == 0 && Double.compare(vec3.y, this.y) == 0 && Double.compare(vec3.z, this.z) == 0) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
    
    @Override
    public int hashCode() {
        long l = Double.doubleToLongBits(this.x);
        int i = (int)(l ^ l >>> 32);
        l = Double.doubleToLongBits(this.y);
        i = 31 * i + (int)(l ^ l >>> 32);
        l = Double.doubleToLongBits(this.z);
        return 31 * i + (int)(l ^ l >>> 32);
    }
    
    @Override
    public String toString() {
        return "(" + this.x + ", " + this.y + ", " + this.z;
    }
    
    public Vec3 lerp(final Vec3 to, final double delta) {
        return new Vec3(Mth.lerp(delta, this.x, to.x), Mth.lerp(delta, this.y, to.y), Mth.lerp(delta, this.z, to.z));
    }
    
    public Vec3 xRot(final float pitch) {
        final float cos = Mth.cos(pitch);
        final float sin = Mth.sin(pitch);
        final double d = this.x;
        final double d2 = this.y * cos + this.z * sin;
        final double d3 = this.z * cos - this.y * sin;
        return new Vec3(d, d2, d3);
    }
    
    public Vec3 yRot(final float yaw) {
        final float cos = Mth.cos(yaw);
        final float sin = Mth.sin(yaw);
        final double d = this.x * cos + this.z * sin;
        final double d2 = this.y;
        final double d3 = this.z * cos - this.x * sin;
        return new Vec3(d, d2, d3);
    }
    
    public Vec3 zRot(final float roll) {
        final float cos = Mth.cos(roll);
        final float sin = Mth.sin(roll);
        final double d = this.x * cos + this.y * sin;
        final double d2 = this.y * cos - this.x * sin;
        final double d3 = this.z;
        return new Vec3(d, d2, d3);
    }
    
    public Vec3 rotateClockwise90() {
        return new Vec3(-this.z, this.y, this.x);
    }
    
    public static Vec3 directionFromRotation(final Vec2 rot) {
        return directionFromRotation(rot.x, rot.y);
    }
    
    public static Vec3 directionFromRotation(final float pitch, final float yaw) {
        final float cos = Mth.cos(-yaw * 0.017453292f - 3.1415927f);
        final float sin = Mth.sin(-yaw * 0.017453292f - 3.1415927f);
        final float f = -Mth.cos(-pitch * 0.017453292f);
        final float sin2 = Mth.sin(-pitch * 0.017453292f);
        return new Vec3(sin * f, sin2, cos * f);
    }
    
    public Vec2 rotation() {
        final float f = (float)Math.atan2(-this.x, this.z) * 57.295776f;
        final float f2 = (float)Math.asin(-this.y / Math.sqrt(this.x * this.x + this.y * this.y + this.z * this.z)) * 57.295776f;
        return new Vec2(f2, f);
    }
    
    public Vec3 align(final EnumSet<Direction.Axis> axes) {
        final double d = axes.contains(Direction.Axis.X) ? Mth.floor(this.x) : this.x;
        final double d2 = axes.contains(Direction.Axis.Y) ? Mth.floor(this.y) : this.y;
        final double d3 = axes.contains(Direction.Axis.Z) ? Mth.floor(this.z) : this.z;
        return new Vec3(d, d2, d3);
    }
    
    public double get(final Direction.Axis axis) {
        return switch (axis.ordinal()) {
            case 0 -> this.x;
            case 1 -> this.y;
            default -> this.z;
        };
    }
    
    public Vec3 with(final Direction.Axis axis, final double length) {
        final double d = (axis == Direction.Axis.X) ? length : this.x;
        final double d2 = (axis == Direction.Axis.Y) ? length : this.y;
        final double d3 = (axis == Direction.Axis.Z) ? length : this.z;
        return new Vec3(d, d2, d3);
    }
    
    public Vec3 relative(final Direction direction, final double length) {
        final Vec3i unitVec3i = direction.getUnitVec3i();
        return new Vec3(this.x + length * unitVec3i.getX(), this.y + length * unitVec3i.getY(), this.z + length * unitVec3i.getZ());
    }
    
    @Override
    public final double x() {
        return this.x;
    }
    
    @Override
    public final double y() {
        return this.y;
    }
    
    @Override
    public final double z() {
        return this.z;
    }
    
    public Vector3f toVector3f() {
        return new Vector3f((float)this.x, (float)this.y, (float)this.z);
    }
    
    public Vec3 projectedOn(final Vec3 vector) {
        return (vector.lengthSqr() == 0.0) ? vector : vector.scale(this.dot(vector)).scale(1.0 / vector.lengthSqr());
    }
    
    public static Vec3 applyLocalCoordinatesToRotation(final Vec2 rotation, final Vec3 pos) {
        final float cos = Mth.cos((rotation.y + 90.0f) * 0.017453292f);
        final float sin = Mth.sin((rotation.y + 90.0f) * 0.017453292f);
        final float cos2 = Mth.cos(-rotation.x * 0.017453292f);
        final float sin2 = Mth.sin(-rotation.x * 0.017453292f);
        final float cos3 = Mth.cos((-rotation.x + 90.0f) * 0.017453292f);
        final float sin3 = Mth.sin((-rotation.x + 90.0f) * 0.017453292f);
        final Vec3 vec3 = new Vec3(cos * cos2, sin2, sin * cos2);
        final Vec3 vec4 = new Vec3(cos * cos3, sin3, sin * cos3);
        final Vec3 vec5 = vec3.cross(vec4).scale(-1.0);
        final double d = vec3.x * pos.z + vec4.x * pos.y + vec5.x * pos.x;
        final double d2 = vec3.y * pos.z + vec4.y * pos.y + vec5.y * pos.x;
        final double d3 = vec3.z * pos.z + vec4.z * pos.y + vec5.z * pos.x;
        return new Vec3(d, d2, d3);
    }
    
    public Vec3 addLocalCoordinates(final Vec3 pos) {
        return applyLocalCoordinatesToRotation(this.rotation(), pos);
    }
    
    public boolean isFinite() {
        return Double.isFinite(this.x) && Double.isFinite(this.y) && Double.isFinite(this.z);
    }
    
    static {
        CODEC = Codec.DOUBLE.listOf().comapFlatMap(list -> Util.fixedSize((List<Object>)list, 3).map(list1 -> new Vec3(list1.get(0), list1.get(1), list1.get(2))), vec3 -> List.of(vec3.x(), vec3.y(), vec3.z()));
        STREAM_CODEC = new StreamCodec<ByteBuf, Vec3>() {
            @Override
            public Vec3 decode(final ByteBuf buffer) {
                return FriendlyByteBuf.readVec3(buffer);
            }
            
            @Override
            public void encode(final ByteBuf buffer, final Vec3 value) {
                FriendlyByteBuf.writeVec3(buffer, value);
            }
        };
        ZERO = new Vec3(0.0, 0.0, 0.0);
        X_AXIS = new Vec3(1.0, 0.0, 0.0);
        Y_AXIS = new Vec3(0.0, 1.0, 0.0);
        Z_AXIS = new Vec3(0.0, 0.0, 1.0);
    }
}
