// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen;

import net.minecraft.core.Direction;
import java.util.Optional;
import net.minecraft.world.level.block.state.BlockState;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelSimulatedReader;
import java.util.OptionalInt;

public abstract class Column
{
    public static Range around(final int floor, final int ceiling) {
        return new Range(floor - 1, ceiling + 1);
    }
    
    public static Range inside(final int floor, final int ceiling) {
        return new Range(floor, ceiling);
    }
    
    public static Column below(final int ceiling) {
        return new Ray(ceiling, false);
    }
    
    public static Column fromHighest(final int ceiling) {
        return new Ray(ceiling + 1, false);
    }
    
    public static Column above(final int floor) {
        return new Ray(floor, true);
    }
    
    public static Column fromLowest(final int floor) {
        return new Ray(floor - 1, true);
    }
    
    public static Column line() {
        return Line.INSTANCE;
    }
    
    public static Column create(final OptionalInt floor, final OptionalInt ceiling) {
        if (floor.isPresent() && ceiling.isPresent()) {
            return inside(floor.getAsInt(), ceiling.getAsInt());
        }
        if (floor.isPresent()) {
            return above(floor.getAsInt());
        }
        return ceiling.isPresent() ? below(ceiling.getAsInt()) : line();
    }
    
    public abstract OptionalInt getCeiling();
    
    public abstract OptionalInt getFloor();
    
    public abstract OptionalInt getHeight();
    
    public Column withFloor(final OptionalInt floor) {
        return create(floor, this.getCeiling());
    }
    
    public Column withCeiling(final OptionalInt ceiling) {
        return create(this.getFloor(), ceiling);
    }
    
    public static Optional<Column> scan(final LevelSimulatedReader level, final BlockPos pos, final int maxDistance, final Predicate<BlockState> columnPredicate, final Predicate<BlockState> tipPredicate) {
        final BlockPos.MutableBlockPos mutableBlockPos = pos.mutable();
        if (!level.isStateAtPosition(pos, columnPredicate)) {
            return Optional.empty();
        }
        final int y = pos.getY();
        final OptionalInt optionalInt = scanDirection(level, maxDistance, columnPredicate, tipPredicate, mutableBlockPos, y, Direction.UP);
        final OptionalInt optionalInt2 = scanDirection(level, maxDistance, columnPredicate, tipPredicate, mutableBlockPos, y, Direction.DOWN);
        return Optional.of(create(optionalInt2, optionalInt));
    }
    
    private static OptionalInt scanDirection(final LevelSimulatedReader level, final int maxDistance, final Predicate<BlockState> columnPredicate, final Predicate<BlockState> tipPredicate, final BlockPos.MutableBlockPos mutablePos, final int startY, final Direction direction) {
        mutablePos.setY(startY);
        for (int i = 1; i < maxDistance && level.isStateAtPosition(mutablePos, columnPredicate); ++i) {
            mutablePos.move(direction);
        }
        return level.isStateAtPosition(mutablePos, tipPredicate) ? OptionalInt.of(mutablePos.getY()) : OptionalInt.empty();
    }
    
    public static final class Line extends Column
    {
        static final Line INSTANCE;
        
        private Line() {
        }
        
        @Override
        public OptionalInt getCeiling() {
            return OptionalInt.empty();
        }
        
        @Override
        public OptionalInt getFloor() {
            return OptionalInt.empty();
        }
        
        @Override
        public OptionalInt getHeight() {
            return OptionalInt.empty();
        }
        
        @Override
        public String toString() {
            return "C(-)";
        }
        
        static {
            INSTANCE = new Line();
        }
    }
    
    public static final class Range extends Column
    {
        private final int floor;
        private final int ceiling;
        
        protected Range(final int floor, final int ceiling) {
            this.floor = floor;
            this.ceiling = ceiling;
            if (this.height() < 0) {
                throw new IllegalArgumentException("Column of negative height: " + String.valueOf(this));
            }
        }
        
        @Override
        public OptionalInt getCeiling() {
            return OptionalInt.of(this.ceiling);
        }
        
        @Override
        public OptionalInt getFloor() {
            return OptionalInt.of(this.floor);
        }
        
        @Override
        public OptionalInt getHeight() {
            return OptionalInt.of(this.height());
        }
        
        public int ceiling() {
            return this.ceiling;
        }
        
        public int floor() {
            return this.floor;
        }
        
        public int height() {
            return this.ceiling - this.floor - 1;
        }
        
        @Override
        public String toString() {
            return "C(" + this.ceiling + "-" + this.floor;
        }
    }
    
    public static final class Ray extends Column
    {
        private final int edge;
        private final boolean pointingUp;
        
        public Ray(final int edge, final boolean pointingUp) {
            this.edge = edge;
            this.pointingUp = pointingUp;
        }
        
        @Override
        public OptionalInt getCeiling() {
            return this.pointingUp ? OptionalInt.empty() : OptionalInt.of(this.edge);
        }
        
        @Override
        public OptionalInt getFloor() {
            return this.pointingUp ? OptionalInt.of(this.edge) : OptionalInt.empty();
        }
        
        @Override
        public OptionalInt getHeight() {
            return OptionalInt.empty();
        }
        
        @Override
        public String toString() {
            return this.pointingUp ? ("C(" + this.edge + "-)") : ("C(-" + this.edge);
        }
    }
}
