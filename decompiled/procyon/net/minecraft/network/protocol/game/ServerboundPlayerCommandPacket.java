// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ServerboundPlayerCommandPacket implements Packet<ServerGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ServerboundPlayerCommandPacket> STREAM_CODEC;
    private final int id;
    private final Action action;
    private final int data;
    
    public ServerboundPlayerCommandPacket(final Entity entity, final Action action) {
        this(entity, action, 0);
    }
    
    public ServerboundPlayerCommandPacket(final Entity entity, final Action action, final int data) {
        this.id = entity.getId();
        this.action = action;
        this.data = data;
    }
    
    private ServerboundPlayerCommandPacket(final FriendlyByteBuf buffer) {
        this.id = buffer.readVarInt();
        this.action = buffer.readEnum(Action.class);
        this.data = buffer.readVarInt();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.id);
        buffer.writeEnum(this.action);
        buffer.writeVarInt(this.data);
    }
    
    @Override
    public PacketType<ServerboundPlayerCommandPacket> type() {
        return GamePacketTypes.SERVERBOUND_PLAYER_COMMAND;
    }
    
    @Override
    public void handle(final ServerGamePacketListener handler) {
        handler.handlePlayerCommand(this);
    }
    
    public int getId() {
        return this.id;
    }
    
    public Action getAction() {
        return this.action;
    }
    
    public int getData() {
        return this.data;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ServerboundPlayerCommandPacket::write, ServerboundPlayerCommandPacket::new);
    }
    
    public enum Action
    {
        STOP_SLEEPING, 
        START_SPRINTING, 
        STOP_SPRINTING, 
        START_RIDING_JUMP, 
        STOP_RIDING_JUMP, 
        OPEN_INVENTORY, 
        START_FALL_FLYING;
    }
}
