// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.Identifier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ServerboundSeenAdvancementsPacket implements Packet<ServerGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ServerboundSeenAdvancementsPacket> STREAM_CODEC;
    private final Action action;
    private final Identifier tab;
    
    public ServerboundSeenAdvancementsPacket(final Action action, final Identifier tab) {
        this.action = action;
        this.tab = tab;
    }
    
    public static ServerboundSeenAdvancementsPacket openedTab(final AdvancementHolder advancement) {
        return new ServerboundSeenAdvancementsPacket(Action.OPENED_TAB, advancement.id());
    }
    
    public static ServerboundSeenAdvancementsPacket closedScreen() {
        return new ServerboundSeenAdvancementsPacket(Action.CLOSED_SCREEN, null);
    }
    
    private ServerboundSeenAdvancementsPacket(final FriendlyByteBuf buffer) {
        this.action = buffer.readEnum(Action.class);
        if (this.action == Action.OPENED_TAB) {
            this.tab = buffer.readIdentifier();
        }
        else {
            this.tab = null;
        }
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeEnum(this.action);
        if (this.action == Action.OPENED_TAB) {
            buffer.writeIdentifier(this.tab);
        }
    }
    
    @Override
    public PacketType<ServerboundSeenAdvancementsPacket> type() {
        return GamePacketTypes.SERVERBOUND_SEEN_ADVANCEMENTS;
    }
    
    @Override
    public void handle(final ServerGamePacketListener handler) {
        handler.handleSeenAdvancements(this);
    }
    
    public Action getAction() {
        return this.action;
    }
    
    public Identifier getTab() {
        return this.tab;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ServerboundSeenAdvancementsPacket::write, ServerboundSeenAdvancementsPacket::new);
    }
    
    public enum Action
    {
        OPENED_TAB, 
        CLOSED_SCREEN;
    }
}
