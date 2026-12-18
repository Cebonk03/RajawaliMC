// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import io.papermc.paper.util.sanitizer.ItemObfuscationSession;
import io.papermc.paper.configuration.GlobalConfiguration;
import com.google.common.collect.Lists;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.EquipmentSlot;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundSetEquipmentPacket implements Packet<ClientGamePacketListener>
{
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundSetEquipmentPacket> STREAM_CODEC;
    private static final byte CONTINUE_MASK = Byte.MIN_VALUE;
    private final int entity;
    private final List<Pair<EquipmentSlot, ItemStack>> slots;
    private boolean sanitize;
    
    public ClientboundSetEquipmentPacket(final int entity, final List<Pair<EquipmentSlot, ItemStack>> slots) {
        this(entity, slots, false);
    }
    
    public ClientboundSetEquipmentPacket(final int entity, final List<Pair<EquipmentSlot, ItemStack>> slots, final boolean sanitize) {
        this.sanitize = sanitize;
        this.entity = entity;
        this.slots = slots;
    }
    
    private ClientboundSetEquipmentPacket(final RegistryFriendlyByteBuf buffer) {
        this.entity = buffer.readVarInt();
        this.slots = (List<Pair<EquipmentSlot, ItemStack>>)Lists.newArrayList();
        int _byte;
        do {
            _byte = buffer.readByte();
            final EquipmentSlot equipmentSlot = EquipmentSlot.VALUES[_byte & 0x7F];
            final ItemStack itemStack = ItemStack.OPTIONAL_STREAM_CODEC.decode(buffer);
            this.slots.add(Pair.of(equipmentSlot, itemStack));
        } while ((_byte & 0xFFFFFF80) != 0x0);
    }
    
    private void write(final RegistryFriendlyByteBuf buffer) {
        buffer.writeVarInt(this.entity);
        final int size = this.slots.size();
        try (final ItemObfuscationSession ignored = ItemObfuscationSession.start(this.sanitize ? GlobalConfiguration.get().anticheat.obfuscation.items.binding.level : ItemObfuscationSession.ObfuscationLevel.NONE)) {
            for (int i = 0; i < size; ++i) {
                final Pair<EquipmentSlot, ItemStack> pair = this.slots.get(i);
                final EquipmentSlot equipmentSlot = pair.getFirst();
                final boolean flag = i != size - 1;
                final int ordinal = equipmentSlot.ordinal();
                buffer.writeByte(flag ? (ordinal | 0xFFFFFF80) : ordinal);
                ItemStack.OPTIONAL_STREAM_CODEC.encode(buffer, pair.getSecond());
            }
        }
    }
    
    @Override
    public PacketType<ClientboundSetEquipmentPacket> type() {
        return GamePacketTypes.CLIENTBOUND_SET_EQUIPMENT;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleSetEquipment(this);
    }
    
    public int getEntity() {
        return this.entity;
    }
    
    public List<Pair<EquipmentSlot, ItemStack>> getSlots() {
        return this.slots;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundSetEquipmentPacket::write, ClientboundSetEquipmentPacket::new);
    }
}
