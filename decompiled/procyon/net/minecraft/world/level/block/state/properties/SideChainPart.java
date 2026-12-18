// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.state.properties;

import net.minecraft.util.StringRepresentable;

public enum SideChainPart implements StringRepresentable
{
    UNCONNECTED("unconnected"), 
    RIGHT("right"), 
    CENTER("center"), 
    LEFT("left");
    
    private final String name;
    
    private SideChainPart(final String name) {
        this.name = name;
    }
    
    @Override
    public String toString() {
        return this.getSerializedName();
    }
    
    @Override
    public String getSerializedName() {
        return this.name;
    }
    
    public boolean isConnected() {
        return this != SideChainPart.UNCONNECTED;
    }
    
    public boolean isConnectionTowards(final SideChainPart chainPart) {
        return this == SideChainPart.CENTER || this == chainPart;
    }
    
    public boolean isChainEnd() {
        return this != SideChainPart.CENTER;
    }
    
    public SideChainPart whenConnectedToTheRight() {
        return switch (this.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0,  3 -> SideChainPart.LEFT;
            case 1,  2 -> SideChainPart.CENTER;
        };
    }
    
    public SideChainPart whenConnectedToTheLeft() {
        return switch (this.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0,  1 -> SideChainPart.RIGHT;
            case 2,  3 -> SideChainPart.CENTER;
        };
    }
    
    public SideChainPart whenDisconnectedFromTheRight() {
        return switch (this.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0,  3 -> SideChainPart.UNCONNECTED;
            case 1,  2 -> SideChainPart.RIGHT;
        };
    }
    
    public SideChainPart whenDisconnectedFromTheLeft() {
        return switch (this.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0,  1 -> SideChainPart.UNCONNECTED;
            case 2,  3 -> SideChainPart.LEFT;
        };
    }
}
