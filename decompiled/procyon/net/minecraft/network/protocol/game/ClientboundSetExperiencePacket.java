// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundSetExperiencePacket implements Packet<ClientGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ClientboundSetExperiencePacket> STREAM_CODEC;
    private final float experienceProgress;
    private final int totalExperience;
    private final int experienceLevel;
    
    public ClientboundSetExperiencePacket(final float experienceProgress, final int totalExperience, final int experienceLevel) {
        this.experienceProgress = experienceProgress;
        this.totalExperience = totalExperience;
        this.experienceLevel = experienceLevel;
    }
    
    private ClientboundSetExperiencePacket(final FriendlyByteBuf buffer) {
        this.experienceProgress = buffer.readFloat();
        this.experienceLevel = buffer.readVarInt();
        this.totalExperience = buffer.readVarInt();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeFloat(this.experienceProgress);
        buffer.writeVarInt(this.experienceLevel);
        buffer.writeVarInt(this.totalExperience);
    }
    
    @Override
    public PacketType<ClientboundSetExperiencePacket> type() {
        return GamePacketTypes.CLIENTBOUND_SET_EXPERIENCE;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleSetExperience(this);
    }
    
    public float getExperienceProgress() {
        return this.experienceProgress;
    }
    
    public int getTotalExperience() {
        return this.totalExperience;
    }
    
    public int getExperienceLevel() {
        return this.experienceLevel;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundSetExperiencePacket::write, ClientboundSetExperiencePacket::new);
    }
}
