// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import java.util.ArrayList;
import java.util.Iterator;
import io.papermc.paper.util.sanitizer.ItemObfuscationSession;
import io.papermc.paper.configuration.GlobalConfiguration;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.syncher.SynchedEntityData;
import java.util.List;
import net.minecraft.network.protocol.Packet;

record ClientboundSetEntityDataPacket(int id, List<SynchedEntityData.DataValue<?>> packedItems) implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundSetEntityDataPacket> STREAM_CODEC;
    public static final int EOF_MARKER = 255;
    
    private ClientboundSetEntityDataPacket(final RegistryFriendlyByteBuf buffer) {
        this(buffer.readVarInt(), unpack(buffer));
    }
    
    private static void pack(final List<SynchedEntityData.DataValue<?>> dataValues, final RegistryFriendlyByteBuf buffer) {
        try (final ItemObfuscationSession ignored = ItemObfuscationSession.start(GlobalConfiguration.get().anticheat.obfuscation.items.binding.level)) {
            for (final SynchedEntityData.DataValue<?> dataValue : dataValues) {
                dataValue.write(buffer);
            }
        }
        buffer.writeByte(255);
    }
    
    private static List<SynchedEntityData.DataValue<?>> unpack(final RegistryFriendlyByteBuf buffer) {
        final List<SynchedEntityData.DataValue<?>> list = new ArrayList<SynchedEntityData.DataValue<?>>();
        int i;
        while ((i = buffer.readUnsignedByte()) != 255) {
            list.add(SynchedEntityData.DataValue.read(buffer, i));
        }
        return list;
    }
    
    private void write(final RegistryFriendlyByteBuf buffer) {
        buffer.writeVarInt(this.id);
        pack(this.packedItems, buffer);
    }
    
    @Override
    public PacketType<ClientboundSetEntityDataPacket> type() {
        return GamePacketTypes.CLIENTBOUND_SET_ENTITY_DATA;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleSetEntityData(this);
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundSetEntityDataPacket::write, ClientboundSetEntityDataPacket::new);
    }
}
