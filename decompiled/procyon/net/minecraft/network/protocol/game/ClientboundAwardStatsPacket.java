// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import java.util.function.Function;
import java.util.function.IntFunction;
import net.minecraft.network.codec.ByteBufCodecs;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.stats.Stat;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.network.protocol.Packet;

record ClientboundAwardStatsPacket(Object2IntMap<Stat<?>> stats) implements Packet<ClientGamePacketListener> {
    private static final StreamCodec<RegistryFriendlyByteBuf, Object2IntMap<Stat<?>>> STAT_VALUES_STREAM_CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundAwardStatsPacket> STREAM_CODEC;
    
    @Override
    public PacketType<ClientboundAwardStatsPacket> type() {
        return GamePacketTypes.CLIENTBOUND_AWARD_STATS;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleAwardStats(this);
    }
    
    static {
        STAT_VALUES_STREAM_CODEC = ByteBufCodecs.map((IntFunction<? extends Object2IntMap<Stat<?>>>)Object2IntOpenHashMap::new, (StreamCodec<? super RegistryFriendlyByteBuf, Stat<?>>)Stat.STREAM_CODEC, (StreamCodec<? super RegistryFriendlyByteBuf, Integer>)ByteBufCodecs.VAR_INT);
        STREAM_CODEC = ClientboundAwardStatsPacket.STAT_VALUES_STREAM_CODEC.map((Function<? super Object2IntMap<Stat<?>>, ? extends ClientboundAwardStatsPacket>)ClientboundAwardStatsPacket::new, (Function<? super ClientboundAwardStatsPacket, ? extends Object2IntMap<Stat<?>>>)ClientboundAwardStatsPacket::stats);
    }
}
