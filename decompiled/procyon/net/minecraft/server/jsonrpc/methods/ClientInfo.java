// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc.methods;

record ClientInfo(Integer connectionId) {
    public static ClientInfo of(final Integer connectionId) {
        return new ClientInfo(connectionId);
    }
}
