// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.codec.StreamDecoder;
import net.minecraft.network.FriendlyByteBuf;
import com.google.common.collect.Sets;
import java.util.Collection;
import net.minecraft.advancements.AdvancementProgress;
import java.util.Map;
import net.minecraft.resources.Identifier;
import java.util.Set;
import net.minecraft.advancements.AdvancementHolder;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundUpdateAdvancementsPacket implements Packet<ClientGamePacketListener>
{
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundUpdateAdvancementsPacket> STREAM_CODEC;
    private final boolean reset;
    private final List<AdvancementHolder> added;
    private final Set<Identifier> removed;
    private final Map<Identifier, AdvancementProgress> progress;
    private final boolean showAdvancements;
    
    public ClientboundUpdateAdvancementsPacket(final boolean reset, final Collection<AdvancementHolder> added, final Set<Identifier> removed, final Map<Identifier, AdvancementProgress> progress, final boolean showAdvancements) {
        this.reset = reset;
        this.added = List.copyOf((Collection<? extends AdvancementHolder>)added);
        this.removed = Set.copyOf((Collection<? extends Identifier>)removed);
        this.progress = Map.copyOf((Map<? extends Identifier, ? extends AdvancementProgress>)progress);
        this.showAdvancements = showAdvancements;
    }
    
    private ClientboundUpdateAdvancementsPacket(final RegistryFriendlyByteBuf buffer) {
        this.reset = buffer.readBoolean();
        this.added = AdvancementHolder.LIST_STREAM_CODEC.decode(buffer);
        this.removed = buffer.readCollection(Sets::newLinkedHashSetWithExpectedSize, FriendlyByteBuf::readIdentifier);
        this.progress = buffer.readMap(FriendlyByteBuf::readIdentifier, AdvancementProgress::fromNetwork);
        this.showAdvancements = buffer.readBoolean();
    }
    
    private void write(final RegistryFriendlyByteBuf buffer) {
        buffer.writeBoolean(this.reset);
        AdvancementHolder.LIST_STREAM_CODEC.encode(buffer, this.added);
        buffer.writeCollection(this.removed, FriendlyByteBuf::writeIdentifier);
        buffer.writeMap(this.progress, FriendlyByteBuf::writeIdentifier, (buffer1, value) -> value.serializeToNetwork(buffer1));
        buffer.writeBoolean(this.showAdvancements);
    }
    
    @Override
    public PacketType<ClientboundUpdateAdvancementsPacket> type() {
        return GamePacketTypes.CLIENTBOUND_UPDATE_ADVANCEMENTS;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleUpdateAdvancementsPacket(this);
    }
    
    public List<AdvancementHolder> getAdded() {
        return this.added;
    }
    
    public Set<Identifier> getRemoved() {
        return this.removed;
    }
    
    public Map<Identifier, AdvancementProgress> getProgress() {
        return this.progress;
    }
    
    public boolean shouldReset() {
        return this.reset;
    }
    
    public boolean shouldShowAdvancements() {
        return this.showAdvancements;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundUpdateAdvancementsPacket::write, ClientboundUpdateAdvancementsPacket::new);
    }
}
