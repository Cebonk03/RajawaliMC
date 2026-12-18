// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import java.util.Objects;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundSetDisplayObjectivePacket implements Packet<ClientGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ClientboundSetDisplayObjectivePacket> STREAM_CODEC;
    private final DisplaySlot slot;
    private final String objectiveName;
    
    public ClientboundSetDisplayObjectivePacket(final DisplaySlot slot, final Objective objective) {
        this.slot = slot;
        if (objective == null) {
            this.objectiveName = "";
        }
        else {
            this.objectiveName = objective.getName();
        }
    }
    
    private ClientboundSetDisplayObjectivePacket(final FriendlyByteBuf buffer) {
        this.slot = buffer.readById(DisplaySlot.BY_ID);
        this.objectiveName = buffer.readUtf();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeById(DisplaySlot::id, this.slot);
        buffer.writeUtf(this.objectiveName);
    }
    
    @Override
    public PacketType<ClientboundSetDisplayObjectivePacket> type() {
        return GamePacketTypes.CLIENTBOUND_SET_DISPLAY_OBJECTIVE;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleSetDisplayObjective(this);
    }
    
    public DisplaySlot getSlot() {
        return this.slot;
    }
    
    public String getObjectiveName() {
        return Objects.equals(this.objectiveName, "") ? null : this.objectiveName;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundSetDisplayObjectivePacket::write, ClientboundSetDisplayObjectivePacket::new);
    }
}
