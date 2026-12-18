// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.debug;

import net.minecraft.server.players.NameAndId;
import net.minecraft.SharedConstants;
import java.util.Collection;
import java.util.Set;
import net.minecraft.network.protocol.Packet;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.HashMap;
import net.minecraft.server.level.ServerPlayer;
import java.util.List;
import java.util.Map;
import net.minecraft.server.MinecraftServer;

public class ServerDebugSubscribers
{
    private final MinecraftServer server;
    private final Map<DebugSubscription<?>, List<ServerPlayer>> enabledSubscriptions;
    
    public ServerDebugSubscribers(final MinecraftServer server) {
        this.enabledSubscriptions = new HashMap<DebugSubscription<?>, List<ServerPlayer>>();
        this.server = server;
    }
    
    private List<ServerPlayer> getSubscribersFor(final DebugSubscription<?> subscription) {
        return this.enabledSubscriptions.getOrDefault(subscription, List.of());
    }
    
    public void tick() {
        this.enabledSubscriptions.values().forEach(List::clear);
        for (final ServerPlayer serverPlayer : this.server.getPlayerList().getPlayers()) {
            for (final DebugSubscription<?> debugSubscription : serverPlayer.debugSubscriptions()) {
                this.enabledSubscriptions.computeIfAbsent(debugSubscription, debugSubscription1 -> new ArrayList()).add(serverPlayer);
            }
        }
        this.enabledSubscriptions.values().removeIf(List::isEmpty);
    }
    
    public void broadcastToAll(final DebugSubscription<?> subscription, final Packet<?> packet) {
        for (final ServerPlayer serverPlayer : this.getSubscribersFor(subscription)) {
            serverPlayer.connection.send(packet);
        }
    }
    
    public Set<DebugSubscription<?>> enabledSubscriptions() {
        return Set.copyOf((Collection<? extends DebugSubscription<?>>)this.enabledSubscriptions.keySet());
    }
    
    public boolean hasAnySubscriberFor(final DebugSubscription<?> subscription) {
        return !this.getSubscribersFor(subscription).isEmpty();
    }
    
    public boolean hasRequiredPermissions(final ServerPlayer player) {
        final NameAndId nameAndId = player.nameAndId();
        return (SharedConstants.IS_RUNNING_IN_IDE && this.server.isSingleplayerOwner(nameAndId)) || this.server.getPlayerList().isOp(nameAndId);
    }
}
