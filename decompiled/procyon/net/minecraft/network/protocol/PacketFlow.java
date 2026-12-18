// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol;

public enum PacketFlow
{
    SERVERBOUND("serverbound"), 
    CLIENTBOUND("clientbound");
    
    private final String id;
    
    private PacketFlow(final String id) {
        this.id = id;
    }
    
    public PacketFlow getOpposite() {
        return (this == PacketFlow.CLIENTBOUND) ? PacketFlow.SERVERBOUND : PacketFlow.CLIENTBOUND;
    }
    
    public String id() {
        return this.id;
    }
}
