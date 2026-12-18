// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.placement;

import net.minecraft.core.Direction;
import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

public enum CaveSurface implements StringRepresentable
{
    CEILING(Direction.UP, 1, "ceiling"), 
    FLOOR(Direction.DOWN, -1, "floor");
    
    public static final Codec<CaveSurface> CODEC;
    private final Direction direction;
    private final int y;
    private final String id;
    
    private CaveSurface(final Direction direction, final int y, final String id) {
        this.direction = direction;
        this.y = y;
        this.id = id;
    }
    
    public Direction getDirection() {
        return this.direction;
    }
    
    public int getY() {
        return this.y;
    }
    
    @Override
    public String getSerializedName() {
        return this.id;
    }
    
    static {
        CODEC = StringRepresentable.fromEnum(CaveSurface::values);
    }
}
