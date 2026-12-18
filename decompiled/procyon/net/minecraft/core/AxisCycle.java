// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core;

public enum AxisCycle permits AxisCycle$1, AxisCycle$2, AxisCycle$3
{
    NONE {
        @Override
        public int cycle(final int x, final int y, final int z, final Direction.Axis axis) {
            return axis.choose(x, y, z);
        }
        
        @Override
        public double cycle(final double x, final double y, final double z, final Direction.Axis axis) {
            return axis.choose(x, y, z);
        }
        
        @Override
        public Direction.Axis cycle(final Direction.Axis axis) {
            return axis;
        }
        
        @Override
        public AxisCycle inverse() {
            return this;
        }
    }, 
    FORWARD {
        @Override
        public int cycle(final int x, final int y, final int z, final Direction.Axis axis) {
            return axis.choose(z, x, y);
        }
        
        @Override
        public double cycle(final double x, final double y, final double z, final Direction.Axis axis) {
            return axis.choose(z, x, y);
        }
        
        @Override
        public Direction.Axis cycle(final Direction.Axis axis) {
            return AxisCycle.AXIS_VALUES[Math.floorMod(axis.ordinal() + 1, 3)];
        }
        
        @Override
        public AxisCycle inverse() {
            return AxisCycle.BACKWARD;
        }
    }, 
    BACKWARD {
        @Override
        public int cycle(final int x, final int y, final int z, final Direction.Axis axis) {
            return axis.choose(y, z, x);
        }
        
        @Override
        public double cycle(final double x, final double y, final double z, final Direction.Axis axis) {
            return axis.choose(y, z, x);
        }
        
        @Override
        public Direction.Axis cycle(final Direction.Axis axis) {
            return AxisCycle.AXIS_VALUES[Math.floorMod(axis.ordinal() - 1, 3)];
        }
        
        @Override
        public AxisCycle inverse() {
            return AxisCycle.FORWARD;
        }
    };
    
    public static final Direction.Axis[] AXIS_VALUES;
    public static final AxisCycle[] VALUES;
    
    public abstract int cycle(final int p0, final int p1, final int p2, final Direction.Axis p3);
    
    public abstract double cycle(final double p0, final double p1, final double p2, final Direction.Axis p3);
    
    public abstract Direction.Axis cycle(final Direction.Axis p0);
    
    public abstract AxisCycle inverse();
    
    public static AxisCycle between(final Direction.Axis to, final Direction.Axis from) {
        return AxisCycle.VALUES[Math.floorMod(from.ordinal() - to.ordinal(), 3)];
    }
    
    static {
        AXIS_VALUES = Direction.Axis.values();
        VALUES = values();
    }
}
