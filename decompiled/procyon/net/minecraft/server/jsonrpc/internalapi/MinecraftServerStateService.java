// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc.internalapi;

import net.minecraft.server.level.ServerPlayer;
import java.util.Collection;
import net.minecraft.network.chat.Component;
import net.minecraft.server.jsonrpc.methods.ClientInfo;

public interface MinecraftServerStateService
{
    boolean isReady();
    
    boolean saveEverything(final boolean p0, final boolean p1, final boolean p2, final ClientInfo p3);
    
    void halt(final boolean p0, final ClientInfo p1);
    
    void sendSystemMessage(final Component p0, final ClientInfo p1);
    
    void sendSystemMessage(final Component p0, final boolean p1, final Collection<ServerPlayer> p2, final ClientInfo p3);
    
    void broadcastSystemMessage(final Component p0, final boolean p1, final ClientInfo p2);
}
