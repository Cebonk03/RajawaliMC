// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.state.properties;

import net.minecraft.util.StringRepresentable;

public enum ChestType implements StringRepresentable
{
    SINGLE("single"), 
    LEFT("left"), 
    RIGHT("right");
    
    private final String name;
    
    private ChestType(final String name) {
        this.name = name;
    }
    
    @Override
    public String getSerializedName() {
        return this.name;
    }
    
    public ChestType getOpposite() {
        return switch (this.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> ChestType.SINGLE;
            case 1 -> ChestType.RIGHT;
            case 2 -> ChestType.LEFT;
        };
    }
}
