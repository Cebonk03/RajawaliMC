package com.universeprojects.util;

import java.util.Set;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.debug.DebugSubscription;
import net.minecraft.util.debug.ServerDebugSubscribers;

public class NOOPServerDebugSubscribers extends ServerDebugSubscribers {
   public NOOPServerDebugSubscribers(MinecraftServer server) {
      super(server);
   }

   @Override
   public void tick() {
   }

   @Override
   public void broadcastToAll(DebugSubscription<?> subscription, Packet<?> packet) {
   }

   @Override
   public Set<DebugSubscription<?>> enabledSubscriptions() {
      return Set.of();
   }

   @Override
   public boolean hasAnySubscriberFor(DebugSubscription<?> subscription) {
      return false;
   }

   @Override
   public boolean hasRequiredPermissions(ServerPlayer player) {
      return false;
   }
}
