// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util;

import net.minecraft.server.level.ServerPlayer;
import java.util.Set;
import net.minecraft.network.protocol.Packet;
import net.minecraft.util.debug.DebugSubscription;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.debug.ServerDebugSubscribers;

public class NOOPServerDebugSubscribers extends ServerDebugSubscribers
{
    public NOOPServerDebugSubscribers(final MinecraftServer server) {
        super(server);
    }
    
    @Override
    public void tick() {
    }
    
    @Override
    public void broadcastToAll(final DebugSubscription<?> subscription, final Packet<?> packet) {
    }
    
    @Override
    public Set<DebugSubscription<?>> enabledSubscriptions() {
        return Set.of();
    }
    
    @Override
    public boolean hasAnySubscriberFor(final DebugSubscription<?> subscription) {
        return false;
    }
    
    @Override
    public boolean hasRequiredPermissions(final ServerPlayer player) {
        return false;
    }
}
