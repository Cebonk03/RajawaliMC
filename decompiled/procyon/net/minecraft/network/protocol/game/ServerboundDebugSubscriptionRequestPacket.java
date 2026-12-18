// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import java.util.function.Function;
import java.util.function.IntFunction;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.debug.DebugSubscription;
import java.util.Set;
import net.minecraft.network.protocol.Packet;

record ServerboundDebugSubscriptionRequestPacket(Set<DebugSubscription<?>> subscriptions) implements Packet<ServerGamePacketListener> {
    private static final StreamCodec<RegistryFriendlyByteBuf, Set<DebugSubscription<?>>> SET_STREAM_CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, ServerboundDebugSubscriptionRequestPacket> STREAM_CODEC;
    
    @Override
    public PacketType<ServerboundDebugSubscriptionRequestPacket> type() {
        return GamePacketTypes.SERVERBOUND_DEBUG_SUBSCRIPTION_REQUEST;
    }
    
    @Override
    public void handle(final ServerGamePacketListener handler) {
        handler.handleDebugSubscriptionRequest(this);
    }
    
    static {
        SET_STREAM_CODEC = ByteBufCodecs.registry((ResourceKey<? extends Registry<Object>>)Registries.DEBUG_SUBSCRIPTION).apply((StreamCodec.CodecOperation<RegistryFriendlyByteBuf, Object, Set<DebugSubscription<?>>>)ByteBufCodecs.collection((IntFunction<O>)ReferenceOpenHashSet::new));
        STREAM_CODEC = ServerboundDebugSubscriptionRequestPacket.SET_STREAM_CODEC.map((Function<? super Set<DebugSubscription<?>>, ? extends ServerboundDebugSubscriptionRequestPacket>)ServerboundDebugSubscriptionRequestPacket::new, (Function<? super ServerboundDebugSubscriptionRequestPacket, ? extends Set<DebugSubscription<?>>>)ServerboundDebugSubscriptionRequestPacket::subscriptions);
    }
}
