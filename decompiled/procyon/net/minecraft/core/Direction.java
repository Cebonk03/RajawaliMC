// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core;

import java.util.List;
import com.google.common.collect.Iterators;
import java.util.Iterator;
import java.util.function.Predicate;
import it.unimi.dsi.fastutil.HashCommon;
import java.util.Comparator;
import java.util.Arrays;
import java.util.function.Function;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.ByIdMap;
import com.mojang.serialization.DataResult;
import org.jetbrains.annotations.Contract;
import java.util.stream.Stream;
import net.minecraft.util.Util;
import java.util.Collection;
import net.minecraft.util.RandomSource;
import org.joml.Matrix4fc;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.joml.Vector3f;
import org.joml.Quaternionf;
import org.joml.Vector3fc;
import net.minecraft.world.phys.Vec3;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import java.util.function.IntFunction;
import com.mojang.serialization.Codec;
import ca.spottedleaf.moonrise.patches.collisions.util.CollisionDirection;
import net.minecraft.util.StringRepresentable;

public enum Direction implements StringRepresentable, CollisionDirection
{
    DOWN(0, 1, -1, "down", AxisDirection.NEGATIVE, Axis.Y, new Vec3i(0, -1, 0)), 
    UP(1, 0, -1, "up", AxisDirection.POSITIVE, Axis.Y, new Vec3i(0, 1, 0)), 
    NORTH(2, 3, 2, "north", AxisDirection.NEGATIVE, Axis.Z, new Vec3i(0, 0, -1)), 
    SOUTH(3, 2, 0, "south", AxisDirection.POSITIVE, Axis.Z, new Vec3i(0, 0, 1)), 
    WEST(4, 5, 1, "west", AxisDirection.NEGATIVE, Axis.X, new Vec3i(-1, 0, 0)), 
    EAST(5, 4, 3, "east", AxisDirection.POSITIVE, Axis.X, new Vec3i(1, 0, 0));
    
    public static final EnumCodec<Direction> CODEC;
    public static final Codec<Direction> VERTICAL_CODEC;
    public static final IntFunction<Direction> BY_ID;
    public static final StreamCodec<ByteBuf, Direction> STREAM_CODEC;
    @Deprecated
    public static final Codec<Direction> LEGACY_ID_CODEC;
    @Deprecated
    public static final Codec<Direction> LEGACY_ID_CODEC_2D;
    private static final Axis[] YXZ_AXIS_ORDER;
    private static final Axis[] YZX_AXIS_ORDER;
    private final int data3d;
    private final int oppositeIndex;
    private final int data2d;
    private final String name;
    private final Axis axis;
    private final AxisDirection axisDirection;
    private final Vec3i normal;
    private final Vec3 normalVec3;
    private final Vector3fc normalVec3f;
    public static final Direction[] VALUES;
    private static final Direction[] BY_3D_DATA;
    private static final Direction[] BY_2D_DATA;
    private final int adjX;
    private final int adjY;
    private final int adjZ;
    private static final int RANDOM_OFFSET = 2017601568;
    private Direction opposite;
    private Quaternionf rotation;
    private int id;
    private int stepX;
    private int stepY;
    private int stepZ;
    
    private Quaternionf getRotationUncached() {
        switch (this.ordinal()) {
            case 0: {
                return new Quaternionf().rotationX(3.1415927f);
            }
            case 1: {
                return new Quaternionf();
            }
            case 2: {
                return new Quaternionf().rotationXYZ(1.5707964f, 0.0f, 3.1415927f);
            }
            case 3: {
                return new Quaternionf().rotationX(1.5707964f);
            }
            case 4: {
                return new Quaternionf().rotationXYZ(1.5707964f, 0.0f, 1.5707964f);
            }
            case 5: {
                return new Quaternionf().rotationXYZ(1.5707964f, 0.0f, -1.5707964f);
            }
            default: {
                throw new IllegalStateException();
            }
        }
    }
    
    @Override
    public final int moonrise$uniqueId() {
        return this.id;
    }
    
    private Direction(final int data3d, final int oppositeIndex, final int data2d, final String name, final AxisDirection axisDirection, final Axis axis, final Vec3i normal) {
        this.data3d = data3d;
        this.data2d = data2d;
        this.oppositeIndex = oppositeIndex;
        this.name = name;
        this.axis = axis;
        this.axisDirection = axisDirection;
        this.normal = normal;
        this.normalVec3 = Vec3.atLowerCornerOf(normal);
        this.normalVec3f = new Vector3f((float)normal.getX(), (float)normal.getY(), (float)normal.getZ());
        this.adjX = normal.getX();
        this.adjY = normal.getY();
        this.adjZ = normal.getZ();
    }
    
    public static Direction[] orderedByNearest(final Entity entity) {
        final float f = entity.getViewXRot(1.0f) * 0.017453292f;
        final float f2 = -entity.getViewYRot(1.0f) * 0.017453292f;
        final float sin = Mth.sin(f);
        final float cos = Mth.cos(f);
        final float sin2 = Mth.sin(f2);
        final float cos2 = Mth.cos(f2);
        final boolean flag = sin2 > 0.0f;
        final boolean flag2 = sin < 0.0f;
        final boolean flag3 = cos2 > 0.0f;
        final float f3 = flag ? sin2 : (-sin2);
        final float f4 = flag2 ? (-sin) : sin;
        final float f5 = flag3 ? cos2 : (-cos2);
        final float f6 = f3 * cos;
        final float f7 = f5 * cos;
        final Direction direction = flag ? Direction.EAST : Direction.WEST;
        final Direction direction2 = flag2 ? Direction.UP : Direction.DOWN;
        final Direction direction3 = flag3 ? Direction.SOUTH : Direction.NORTH;
        if (f3 > f5) {
            if (f4 > f6) {
                return makeDirectionArray(direction2, direction, direction3);
            }
            return (f7 > f4) ? makeDirectionArray(direction, direction3, direction2) : makeDirectionArray(direction, direction2, direction3);
        }
        else {
            if (f4 > f7) {
                return makeDirectionArray(direction2, direction3, direction);
            }
            return (f6 > f4) ? makeDirectionArray(direction3, direction, direction2) : makeDirectionArray(direction3, direction2, direction);
        }
    }
    
    private static Direction[] makeDirectionArray(final Direction first, final Direction second, final Direction third) {
        return new Direction[] { first, second, third, third.getOpposite(), second.getOpposite(), first.getOpposite() };
    }
    
    public static Direction rotate(final Matrix4fc matrix, final Direction direction) {
        final Vector3f vector3f = matrix.transformDirection(direction.normalVec3f, new Vector3f());
        return getApproximateNearest(vector3f.x(), vector3f.y(), vector3f.z());
    }
    
    public static Collection<Direction> allShuffled(final RandomSource random) {
        return Util.shuffledCopy(values(), random);
    }
    
    public static Stream<Direction> stream() {
        return Stream.of(Direction.VALUES);
    }
    
    public static float getYRot(final Direction direction) {
        return switch (direction.ordinal()) {
            case 2 -> 180.0f;
            case 3 -> 0.0f;
            case 4 -> 90.0f;
            case 5 -> -90.0f;
            default -> throw new IllegalStateException("No y-Rot for vertical axis: " + String.valueOf(direction));
        };
    }
    
    public Quaternionf getRotation() {
        try {
            return (Quaternionf)this.rotation.clone();
        }
        catch (final CloneNotSupportedException ex) {
            throw new InternalError(ex);
        }
    }
    
    public int get3DDataValue() {
        return this.data3d;
    }
    
    public int get2DDataValue() {
        return this.data2d;
    }
    
    public AxisDirection getAxisDirection() {
        return this.axisDirection;
    }
    
    public static Direction getFacingAxis(final Entity entity, final Axis axis) {
        return switch (axis.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> Direction.EAST.isFacingAngle(entity.getViewYRot(1.0f)) ? Direction.EAST : Direction.WEST;
            case 1 -> (entity.getViewXRot(1.0f) < 0.0f) ? Direction.UP : Direction.DOWN;
            case 2 -> Direction.SOUTH.isFacingAngle(entity.getViewYRot(1.0f)) ? Direction.SOUTH : Direction.NORTH;
        };
    }
    
    public Direction getOpposite() {
        return this.opposite;
    }
    
    public Direction getClockWise(final Axis axis) {
        return switch (axis.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> (this != Direction.WEST && this != Direction.EAST) ? this.getClockWiseX() : this;
            case 1 -> (this != Direction.UP && this != Direction.DOWN) ? this.getClockWise() : this;
            case 2 -> (this != Direction.NORTH && this != Direction.SOUTH) ? this.getClockWiseZ() : this;
        };
    }
    
    public Direction getCounterClockWise(final Axis axis) {
        return switch (axis.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> (this != Direction.WEST && this != Direction.EAST) ? this.getCounterClockWiseX() : this;
            case 1 -> (this != Direction.UP && this != Direction.DOWN) ? this.getCounterClockWise() : this;
            case 2 -> (this != Direction.NORTH && this != Direction.SOUTH) ? this.getCounterClockWiseZ() : this;
        };
    }
    
    public Direction getClockWise() {
        return switch (this.ordinal()) {
            case 2 -> Direction.EAST;
            case 3 -> Direction.WEST;
            case 4 -> Direction.NORTH;
            case 5 -> Direction.SOUTH;
            default -> throw new IllegalStateException("Unable to get Y-rotated facing of " + String.valueOf(this));
        };
    }
    
    private Direction getClockWiseX() {
        return switch (this.ordinal()) {
            case 0 -> Direction.SOUTH;
            case 1 -> Direction.NORTH;
            case 2 -> Direction.DOWN;
            case 3 -> Direction.UP;
            default -> throw new IllegalStateException("Unable to get X-rotated facing of " + String.valueOf(this));
        };
    }
    
    private Direction getCounterClockWiseX() {
        return switch (this.ordinal()) {
            case 0 -> Direction.NORTH;
            case 1 -> Direction.SOUTH;
            case 2 -> Direction.UP;
            case 3 -> Direction.DOWN;
            default -> throw new IllegalStateException("Unable to get X-rotated facing of " + String.valueOf(this));
        };
    }
    
    private Direction getClockWiseZ() {
        return switch (this.ordinal()) {
            case 0 -> Direction.WEST;
            case 1 -> Direction.EAST;
            default -> throw new IllegalStateException("Unable to get Z-rotated facing of " + String.valueOf(this));
            case 4 -> Direction.UP;
            case 5 -> Direction.DOWN;
        };
    }
    
    private Direction getCounterClockWiseZ() {
        return switch (this.ordinal()) {
            case 0 -> Direction.EAST;
            case 1 -> Direction.WEST;
            default -> throw new IllegalStateException("Unable to get Z-rotated facing of " + String.valueOf(this));
            case 4 -> Direction.DOWN;
            case 5 -> Direction.UP;
        };
    }
    
    public Direction getCounterClockWise() {
        return switch (this.ordinal()) {
            case 2 -> Direction.WEST;
            case 3 -> Direction.EAST;
            case 4 -> Direction.SOUTH;
            case 5 -> Direction.NORTH;
            default -> throw new IllegalStateException("Unable to get CCW facing of " + String.valueOf(this));
        };
    }
    
    public int getStepX() {
        return this.adjX;
    }
    
    public int getStepY() {
        return this.adjY;
    }
    
    public int getStepZ() {
        return this.adjZ;
    }
    
    public Vector3f step() {
        return new Vector3f(this.normalVec3f);
    }
    
    public String getName() {
        return this.name;
    }
    
    public Axis getAxis() {
        return this.axis;
    }
    
    public static Direction byName(final String name) {
        return Direction.CODEC.byName(name);
    }
    
    public static Direction from3DDataValue(final int index) {
        return Direction.BY_3D_DATA[Mth.abs(index % Direction.BY_3D_DATA.length)];
    }
    
    public static Direction from2DDataValue(final int horizontalIndex) {
        return Direction.BY_2D_DATA[Mth.abs(horizontalIndex % Direction.BY_2D_DATA.length)];
    }
    
    public static Direction fromYRot(final double yRot) {
        return from2DDataValue(Mth.floor(yRot / 90.0 + 0.5) & 0x3);
    }
    
    public static Direction fromAxisAndDirection(final Axis axis, final AxisDirection direction) {
        return switch (axis.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> (direction == AxisDirection.POSITIVE) ? Direction.EAST : Direction.WEST;
            case 1 -> (direction == AxisDirection.POSITIVE) ? Direction.UP : Direction.DOWN;
            case 2 -> (direction == AxisDirection.POSITIVE) ? Direction.SOUTH : Direction.NORTH;
        };
    }
    
    public float toYRot() {
        return (float)((this.data2d & 0x3) * 90);
    }
    
    public static Direction getRandom(final RandomSource random) {
        return Direction.VALUES[random.nextInt(Direction.VALUES.length)];
    }
    
    public static Direction getApproximateNearest(final double x, final double y, final double z) {
        return getApproximateNearest((float)x, (float)y, (float)z);
    }
    
    public static Direction getApproximateNearest(final float x, final float y, final float z) {
        Direction direction = Direction.NORTH;
        float f = Float.MIN_VALUE;
        for (final Direction direction2 : Direction.VALUES) {
            final float f2 = x * direction2.normal.getX() + y * direction2.normal.getY() + z * direction2.normal.getZ();
            if (f2 > f) {
                f = f2;
                direction = direction2;
            }
        }
        return direction;
    }
    
    public static Direction getApproximateNearest(final Vec3 vector) {
        return getApproximateNearest(vector.x, vector.y, vector.z);
    }
    
    @Contract("_,_,_,!null->!null;_,_,_,_->_")
    public static Direction getNearest(final int x, final int y, final int z, final Direction defaultValue) {
        final int abs = Math.abs(x);
        final int abs2 = Math.abs(y);
        final int abs3 = Math.abs(z);
        if (abs > abs3 && abs > abs2) {
            return (x < 0) ? Direction.WEST : Direction.EAST;
        }
        if (abs3 > abs && abs3 > abs2) {
            return (z < 0) ? Direction.NORTH : Direction.SOUTH;
        }
        if (abs2 > abs && abs2 > abs3) {
            return (y < 0) ? Direction.DOWN : Direction.UP;
        }
        return defaultValue;
    }
    
    @Contract("_,!null->!null;_,_->_")
    public static Direction getNearest(final Vec3i vector, final Direction defaultValue) {
        return getNearest(vector.getX(), vector.getY(), vector.getZ(), defaultValue);
    }
    
    @Override
    public String toString() {
        return this.name;
    }
    
    @Override
    public String getSerializedName() {
        return this.name;
    }
    
    private static DataResult<Direction> verifyVertical(final Direction direction) {
        return direction.getAxis().isVertical() ? DataResult.success(direction) : DataResult.error(() -> "Expected a vertical direction");
    }
    
    public static Direction get(final AxisDirection direction, final Axis axis) {
        for (final Direction direction2 : Direction.VALUES) {
            if (direction2.getAxisDirection() == direction && direction2.getAxis() == axis) {
                return direction2;
            }
        }
        throw new IllegalArgumentException("No such direction: " + String.valueOf(direction) + " " + String.valueOf(axis));
    }
    
    public static Axis[] axisStepOrder(final Vec3 vector) {
        return (Math.abs(vector.x) < Math.abs(vector.z)) ? Direction.YZX_AXIS_ORDER : Direction.YXZ_AXIS_ORDER;
    }
    
    public Vec3i getUnitVec3i() {
        return this.normal;
    }
    
    public Vec3 getUnitVec3() {
        return this.normalVec3;
    }
    
    public Vector3fc getUnitVec3f() {
        return this.normalVec3f;
    }
    
    public boolean isFacingAngle(final float angle) {
        final float f = angle * 0.017453292f;
        final float f2 = -Mth.sin(f);
        final float cos = Mth.cos(f);
        return this.normal.getX() * f2 + this.normal.getZ() * cos > 0.0f;
    }
    
    static {
        CODEC = StringRepresentable.fromEnum(Direction::values);
        VERTICAL_CODEC = Direction.CODEC.validate(Direction::verifyVertical);
        BY_ID = ByIdMap.continuous(Direction::get3DDataValue, values(), ByIdMap.OutOfBoundsStrategy.WRAP);
        STREAM_CODEC = ByteBufCodecs.idMapper(Direction.BY_ID, Direction::get3DDataValue);
        Direction direction = null;
        LEGACY_ID_CODEC = Codec.BYTE.xmap((Function<? super Object, ? extends Direction>)Direction::from3DDataValue, direction -> Byte.valueOf((byte)direction.get3DDataValue()));
        LEGACY_ID_CODEC_2D = Codec.BYTE.xmap((Function<? super Object, ? extends Direction>)Direction::from2DDataValue, direction -> Byte.valueOf((byte)direction.get2DDataValue()));
        YXZ_AXIS_ORDER = new Axis[] { Axis.Y, Axis.X, Axis.Z };
        YZX_AXIS_ORDER = new Axis[] { Axis.Y, Axis.Z, Axis.X };
        VALUES = values();
        BY_3D_DATA = Arrays.stream(Direction.VALUES).sorted(Comparator.comparingInt(direction -> direction.data3d)).toArray(Direction[]::new);
        BY_2D_DATA = Arrays.stream(Direction.VALUES).filter(direction -> direction.getAxis().isHorizontal()).sorted(Comparator.comparingInt(direction -> direction.data2d)).toArray(Direction[]::new);
        final Direction[] values = Direction.VALUES;
        for (int length = values.length, i = 0; i < length; ++i) {
            direction = values[i];
            direction.opposite = from3DDataValue(direction.oppositeIndex);
            direction.rotation = direction.getRotationUncached();
            direction.id = HashCommon.murmurHash3(HashCommon.murmurHash3(direction.ordinal() + 2017601568) + 2017601568);
            direction.stepX = direction.normal.getX();
            direction.stepY = direction.normal.getY();
            direction.stepZ = direction.normal.getZ();
        }
    }
    
    public enum Axis implements StringRepresentable, Predicate<Direction> permits Direction$Axis$1, Direction$Axis$2, Direction$Axis$3
    {
        X("x") {
            @Override
            public int choose(final int x, final int y, final int z) {
                return x;
            }
            
            @Override
            public boolean choose(final boolean x, final boolean y, final boolean z) {
                return x;
            }
            
            @Override
            public double choose(final double x, final double y, final double z) {
                return x;
            }
            
            @Override
            public Direction getPositive() {
                return Direction.EAST;
            }
            
            @Override
            public Direction getNegative() {
                return Direction.WEST;
            }
        }, 
        Y("y") {
            @Override
            public int choose(final int x, final int y, final int z) {
                return y;
            }
            
            @Override
            public double choose(final double x, final double y, final double z) {
                return y;
            }
            
            @Override
            public boolean choose(final boolean x, final boolean y, final boolean z) {
                return y;
            }
            
            @Override
            public Direction getPositive() {
                return Direction.UP;
            }
            
            @Override
            public Direction getNegative() {
                return Direction.DOWN;
            }
        }, 
        Z("z") {
            @Override
            public int choose(final int x, final int y, final int z) {
                return z;
            }
            
            @Override
            public double choose(final double x, final double y, final double z) {
                return z;
            }
            
            @Override
            public boolean choose(final boolean x, final boolean y, final boolean z) {
                return z;
            }
            
            @Override
            public Direction getPositive() {
                return Direction.SOUTH;
            }
            
            @Override
            public Direction getNegative() {
                return Direction.NORTH;
            }
        };
        
        public static final Axis[] VALUES;
        public static final EnumCodec<Axis> CODEC;
        private final String name;
        
        private Axis(final String name) {
            this.name = name;
        }
        
        public static Axis byName(final String name) {
            return Axis.CODEC.byName(name);
        }
        
        public String getName() {
            return this.name;
        }
        
        public boolean isVertical() {
            return this == Axis.Y;
        }
        
        public boolean isHorizontal() {
            return this == Axis.X || this == Axis.Z;
        }
        
        public abstract Direction getPositive();
        
        public abstract Direction getNegative();
        
        public Direction[] getDirections() {
            return new Direction[] { this.getPositive(), this.getNegative() };
        }
        
        @Override
        public String toString() {
            return this.name;
        }
        
        public static Axis getRandom(final RandomSource random) {
            return Util.getRandom(Axis.VALUES, random);
        }
        
        @Override
        public boolean test(final Direction direction) {
            return direction != null && direction.getAxis() == this;
        }
        
        public Plane getPlane() {
            return switch (this.ordinal()) {
                default -> throw new MatchException(null, null);
                case 0,  2 -> Plane.HORIZONTAL;
                case 1 -> Plane.VERTICAL;
            };
        }
        
        @Override
        public String getSerializedName() {
            return this.name;
        }
        
        public abstract int choose(final int p0, final int p1, final int p2);
        
        public abstract double choose(final double p0, final double p1, final double p2);
        
        public abstract boolean choose(final boolean p0, final boolean p1, final boolean p2);
        
        static {
            VALUES = values();
            CODEC = StringRepresentable.fromEnum(Axis::values);
        }
    }
    
    public enum AxisDirection
    {
        POSITIVE(1, "Towards positive"), 
        NEGATIVE(-1, "Towards negative");
        
        private final int step;
        private final String name;
        
        private AxisDirection(final int step, final String name) {
            this.step = step;
            this.name = name;
        }
        
        public int getStep() {
            return this.step;
        }
        
        public String getName() {
            return this.name;
        }
        
        @Override
        public String toString() {
            return this.name;
        }
        
        public AxisDirection opposite() {
            return (this == AxisDirection.POSITIVE) ? AxisDirection.NEGATIVE : AxisDirection.POSITIVE;
        }
    }
    
    public enum Plane implements Iterable<Direction>, Predicate<Direction>
    {
        HORIZONTAL(new Direction[] { Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST }, new Axis[] { Axis.X, Axis.Z }), 
        VERTICAL(new Direction[] { Direction.UP, Direction.DOWN }, new Axis[] { Axis.Y });
        
        private final Direction[] faces;
        private final Axis[] axis;
        
        private Plane(final Direction[] faces, final Axis[] axis) {
            this.faces = faces;
            this.axis = axis;
        }
        
        public Direction getRandomDirection(final RandomSource random) {
            return Util.getRandom(this.faces, random);
        }
        
        public Axis getRandomAxis(final RandomSource random) {
            return Util.getRandom(this.axis, random);
        }
        
        @Override
        public boolean test(final Direction direction) {
            return direction != null && direction.getAxis().getPlane() == this;
        }
        
        @Override
        public Iterator<Direction> iterator() {
            return Iterators.forArray(this.faces);
        }
        
        public Stream<Direction> stream() {
            return Arrays.stream(this.faces);
        }
        
        public List<Direction> shuffledCopy(final RandomSource random) {
            return Util.shuffledCopy(this.faces, random);
        }
        
        public int length() {
            return this.faces.length;
        }
    }
}
