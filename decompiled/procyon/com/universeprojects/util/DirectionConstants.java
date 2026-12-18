// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util;

import net.minecraft.core.Direction;

public final class DirectionConstants
{
    public static final Direction[] ALL;
    public static final Direction[] VERTICAL;
    public static final Direction[] HORIZONTAL;
    public static final byte[] HORIZONTAL_OPPOSITE_INDICES;
    
    private DirectionConstants() {
    }
    
    static {
        ALL = Direction.values();
        VERTICAL = new Direction[] { Direction.DOWN, Direction.UP };
        HORIZONTAL = new Direction[] { Direction.WEST, Direction.EAST, Direction.NORTH, Direction.SOUTH };
        HORIZONTAL_OPPOSITE_INDICES = new byte[] { 1, 0, 3, 2 };
    }
}
