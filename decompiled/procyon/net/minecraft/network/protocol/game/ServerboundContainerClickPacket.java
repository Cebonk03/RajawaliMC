// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import java.util.function.IntFunction;
import java.util.function.Function;
import net.minecraft.network.codec.ByteBufCodecs;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.HashedStack;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.network.protocol.Packet;

record ServerboundContainerClickPacket(int containerId, int stateId, short slotNum, byte buttonNum, ClickType clickType, Int2ObjectMap<HashedStack> changedSlots, HashedStack carriedItem) implements Packet<ServerGamePacketListener> {
    private static final int MAX_SLOT_COUNT = 128;
    private static final StreamCodec<RegistryFriendlyByteBuf, Int2ObjectMap<HashedStack>> SLOTS_STREAM_CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, ServerboundContainerClickPacket> STREAM_CODEC;
    
    public ServerboundContainerClickPacket {
        changedSlots = Int2ObjectMaps.unmodifiable((Int2ObjectMap<? extends HashedStack>)changedSlots);
    }
    
    @Override
    public PacketType<ServerboundContainerClickPacket> type() {
        return GamePacketTypes.SERVERBOUND_CONTAINER_CLICK;
    }
    
    @Override
    public void handle(final ServerGamePacketListener handler) {
        handler.handleContainerClick(this);
    }
    
    static {
        SLOTS_STREAM_CODEC = ByteBufCodecs.map((IntFunction<? extends Int2ObjectMap<HashedStack>>)Int2ObjectOpenHashMap::new, (StreamCodec<? super RegistryFriendlyByteBuf, Object>)ByteBufCodecs.SHORT.map((Function<? super Short, ?>)Short::intValue, (Function<? super Object, ? extends Short>)Integer::shortValue), (StreamCodec<? super RegistryFriendlyByteBuf, HashedStack>)HashedStack.STREAM_CODEC, 128);
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Integer>)ByteBufCodecs.CONTAINER_ID, ServerboundContainerClickPacket::containerId, (StreamCodec<? super RegistryFriendlyByteBuf, Integer>)ByteBufCodecs.VAR_INT, ServerboundContainerClickPacket::stateId, (StreamCodec<? super RegistryFriendlyByteBuf, Short>)ByteBufCodecs.SHORT, ServerboundContainerClickPacket::slotNum, (StreamCodec<? super RegistryFriendlyByteBuf, Byte>)ByteBufCodecs.BYTE, ServerboundContainerClickPacket::buttonNum, (StreamCodec<? super RegistryFriendlyByteBuf, ClickType>)ClickType.STREAM_CODEC, ServerboundContainerClickPacket::clickType, (StreamCodec<? super RegistryFriendlyByteBuf, Int2ObjectMap<HashedStack>>)ServerboundContainerClickPacket.SLOTS_STREAM_CODEC, ServerboundContainerClickPacket::changedSlots, (StreamCodec<? super RegistryFriendlyByteBuf, HashedStack>)HashedStack.STREAM_CODEC, ServerboundContainerClickPacket::carriedItem, ServerboundContainerClickPacket::new);
    }
}
