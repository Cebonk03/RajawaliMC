// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.redstone;

import net.minecraft.network.codec.ByteBufCodecs;
import com.google.common.annotations.VisibleForTesting;
import net.minecraft.util.Util;
import net.minecraft.util.RandomSource;
import net.minecraft.core.Vec3i;
import java.util.Objects;
import java.util.EnumMap;
import java.util.Map;
import java.util.List;
import net.minecraft.core.Direction;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;

public class Orientation
{
    public static final StreamCodec<ByteBuf, Orientation> STREAM_CODEC;
    private static final Orientation[] ORIENTATIONS;
    private final Direction up;
    private final Direction front;
    private final Direction side;
    private final SideBias sideBias;
    private final int index;
    private final List<Direction> neighbors;
    private final List<Direction> horizontalNeighbors;
    private final List<Direction> verticalNeighbors;
    private final Map<Direction, Orientation> withFront;
    private final Map<Direction, Orientation> withUp;
    private final Map<SideBias, Orientation> withSideBias;
    
    private Orientation(final Direction up, final Direction front, final SideBias sideBias) {
        this.withFront = new EnumMap<Direction, Orientation>(Direction.class);
        this.withUp = new EnumMap<Direction, Orientation>(Direction.class);
        this.withSideBias = new EnumMap<SideBias, Orientation>(SideBias.class);
        this.up = up;
        this.front = front;
        this.sideBias = sideBias;
        this.index = generateIndex(up, front, sideBias);
        final Vec3i vec3i = front.getUnitVec3i().cross(up.getUnitVec3i());
        final Direction nearest = Direction.getNearest(vec3i, null);
        Objects.requireNonNull(nearest);
        if (this.sideBias == SideBias.RIGHT) {
            this.side = nearest;
        }
        else {
            this.side = nearest.getOpposite();
        }
        this.neighbors = List.of(this.front.getOpposite(), this.front, this.side, this.side.getOpposite(), this.up.getOpposite(), this.up);
        this.horizontalNeighbors = this.neighbors.stream().filter(direction -> direction.getAxis() != this.up.getAxis()).toList();
        this.verticalNeighbors = this.neighbors.stream().filter(direction -> direction.getAxis() == this.up.getAxis()).toList();
    }
    
    public static Orientation of(final Direction up, final Direction front, final SideBias sideBias) {
        return Orientation.ORIENTATIONS[generateIndex(up, front, sideBias)];
    }
    
    public Orientation withUp(final Direction up) {
        return this.withUp.get(up);
    }
    
    public Orientation withFront(final Direction front) {
        return this.withFront.get(front);
    }
    
    public Orientation withFrontPreserveUp(final Direction front) {
        return (front.getAxis() == this.up.getAxis()) ? this : this.withFront.get(front);
    }
    
    public Orientation withFrontAdjustSideBias(final Direction front) {
        final Orientation orientation = this.withFront(front);
        return (this.front == orientation.side) ? orientation.withMirror() : orientation;
    }
    
    public Orientation withSideBias(final SideBias sideBias) {
        return this.withSideBias.get(sideBias);
    }
    
    public Orientation withMirror() {
        return this.withSideBias(this.sideBias.getOpposite());
    }
    
    public Direction getFront() {
        return this.front;
    }
    
    public Direction getUp() {
        return this.up;
    }
    
    public Direction getSide() {
        return this.side;
    }
    
    public SideBias getSideBias() {
        return this.sideBias;
    }
    
    public List<Direction> getDirections() {
        return this.neighbors;
    }
    
    public List<Direction> getHorizontalDirections() {
        return this.horizontalNeighbors;
    }
    
    public List<Direction> getVerticalDirections() {
        return this.verticalNeighbors;
    }
    
    @Override
    public String toString() {
        return "[up=" + String.valueOf(this.up) + ",front=" + String.valueOf(this.front) + ",sideBias=" + String.valueOf(this.sideBias);
    }
    
    public int getIndex() {
        return this.index;
    }
    
    public static Orientation fromIndex(final int index) {
        return Orientation.ORIENTATIONS[index];
    }
    
    public static Orientation random(final RandomSource random) {
        return Util.getRandom(Orientation.ORIENTATIONS, random);
    }
    
    private static Orientation generateContext(final Orientation start, final Orientation[] output) {
        if (output[start.getIndex()] != null) {
            return output[start.getIndex()];
        }
        output[start.getIndex()] = start;
        for (final SideBias sideBias : SideBias.values()) {
            start.withSideBias.put(sideBias, generateContext(new Orientation(start.up, start.front, sideBias), output));
        }
        for (final Direction direction : Direction.VALUES) {
            Direction direction2 = start.up;
            if (direction == start.up) {
                direction2 = start.front.getOpposite();
            }
            if (direction == start.up.getOpposite()) {
                direction2 = start.front;
            }
            start.withFront.put(direction, generateContext(new Orientation(direction2, direction, start.sideBias), output));
        }
        for (final Direction direction : Direction.VALUES) {
            Direction direction1x = start.front;
            if (direction == start.front) {
                direction1x = start.up.getOpposite();
            }
            if (direction == start.front.getOpposite()) {
                direction1x = start.up;
            }
            start.withUp.put(direction, generateContext(new Orientation(direction, direction1x, start.sideBias), output));
        }
        return start;
    }
    
    @VisibleForTesting
    protected static int generateIndex(final Direction up, final Direction front, final SideBias sideBias) {
        if (up.getAxis() == front.getAxis()) {
            throw new IllegalStateException("Up-vector and front-vector can not be on the same axis");
        }
        int i;
        if (up.getAxis() == Direction.Axis.Y) {
            i = ((front.getAxis() == Direction.Axis.X) ? 1 : 0);
        }
        else {
            i = ((front.getAxis() == Direction.Axis.Y) ? 1 : 0);
        }
        final int i2 = i << 1 | front.getAxisDirection().ordinal();
        return ((up.ordinal() << 2) + i2 << 1) + sideBias.ordinal();
    }
    
    static {
        STREAM_CODEC = ByteBufCodecs.idMapper(Orientation::fromIndex, Orientation::getIndex);
        ORIENTATIONS = Util.make(() -> {
            final Orientation[] orientations = new Orientation[48];
            generateContext(new Orientation(Direction.UP, Direction.NORTH, SideBias.LEFT), orientations);
            return orientations;
        });
    }
    
    public enum SideBias
    {
        LEFT("left"), 
        RIGHT("right");
        
        private final String name;
        
        private SideBias(final String name) {
            this.name = name;
        }
        
        public SideBias getOpposite() {
            return (this == SideBias.LEFT) ? SideBias.RIGHT : SideBias.LEFT;
        }
        
        @Override
        public String toString() {
            return this.name;
        }
    }
}
