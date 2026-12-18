// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.minecart.MinecartCommandBlock;
import net.minecraft.world.level.BaseCommandBlock;
import net.minecraft.world.level.Level;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ServerboundSetCommandMinecartPacket implements Packet<ServerGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ServerboundSetCommandMinecartPacket> STREAM_CODEC;
    private final int entity;
    private final String command;
    private final boolean trackOutput;
    
    public ServerboundSetCommandMinecartPacket(final int entity, final String command, final boolean trackOutput) {
        this.entity = entity;
        this.command = command;
        this.trackOutput = trackOutput;
    }
    
    private ServerboundSetCommandMinecartPacket(final FriendlyByteBuf buffer) {
        this.entity = buffer.readVarInt();
        this.command = buffer.readUtf();
        this.trackOutput = buffer.readBoolean();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.entity);
        buffer.writeUtf(this.command);
        buffer.writeBoolean(this.trackOutput);
    }
    
    @Override
    public PacketType<ServerboundSetCommandMinecartPacket> type() {
        return GamePacketTypes.SERVERBOUND_SET_COMMAND_MINECART;
    }
    
    @Override
    public void handle(final ServerGamePacketListener handler) {
        handler.handleSetCommandMinecart(this);
    }
    
    public BaseCommandBlock getCommandBlock(final Level level) {
        final Entity entity = level.getEntity(this.entity);
        return (entity instanceof MinecartCommandBlock) ? ((MinecartCommandBlock)entity).getCommandBlock() : null;
    }
    
    public String getCommand() {
        return this.command;
    }
    
    public boolean isTrackOutput() {
        return this.trackOutput;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ServerboundSetCommandMinecartPacket::write, ServerboundSetCommandMinecartPacket::new);
    }
}
