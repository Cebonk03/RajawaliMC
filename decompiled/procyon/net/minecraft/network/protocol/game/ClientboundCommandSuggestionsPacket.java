// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.PacketListener;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.context.StringRange;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.chat.Component;
import com.mojang.brigadier.Message;
import java.util.function.Function;
import net.minecraft.network.chat.ComponentUtils;
import java.util.Optional;
import com.mojang.brigadier.suggestion.Suggestions;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import java.util.List;
import net.minecraft.network.protocol.Packet;

record ClientboundCommandSuggestionsPacket(int id, int start, int length, List<Entry> suggestions) implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundCommandSuggestionsPacket> STREAM_CODEC;
    
    public ClientboundCommandSuggestionsPacket(final int id, final Suggestions suggestions) {
        this(id, suggestions.getRange().getStart(), suggestions.getRange().getLength(), suggestions.getList().stream().map(suggestion -> new Entry(suggestion.getText(), Optional.ofNullable(suggestion.getTooltip()).map((Function<? super Message, ? extends Component>)ComponentUtils::fromMessage))).toList());
    }
    
    @Override
    public PacketType<ClientboundCommandSuggestionsPacket> type() {
        return GamePacketTypes.CLIENTBOUND_COMMAND_SUGGESTIONS;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleCommandSuggestions(this);
    }
    
    public Suggestions toSuggestions() {
        final StringRange stringRange = StringRange.between(this.start, this.start + this.length);
        return new Suggestions(stringRange, (List)this.suggestions.stream().map(entry -> new Suggestion(stringRange, entry.text(), entry.tooltip().orElse(null))).toList());
    }
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Integer>)ByteBufCodecs.VAR_INT, ClientboundCommandSuggestionsPacket::id, (StreamCodec<? super RegistryFriendlyByteBuf, Integer>)ByteBufCodecs.VAR_INT, ClientboundCommandSuggestionsPacket::start, (StreamCodec<? super RegistryFriendlyByteBuf, Integer>)ByteBufCodecs.VAR_INT, ClientboundCommandSuggestionsPacket::length, (StreamCodec<? super RegistryFriendlyByteBuf, List>)Entry.STREAM_CODEC.apply((StreamCodec.CodecOperation<RegistryFriendlyByteBuf, Entry, T4>)ByteBufCodecs.list()), ClientboundCommandSuggestionsPacket::suggestions, ClientboundCommandSuggestionsPacket::new);
    }
    
    record Entry(String text, Optional<Component> tooltip) {
        public static final StreamCodec<RegistryFriendlyByteBuf, Entry> STREAM_CODEC;
        
        static {
            STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, String>)ByteBufCodecs.STRING_UTF8, Entry::text, (StreamCodec<? super RegistryFriendlyByteBuf, Optional<Component>>)ComponentSerialization.TRUSTED_OPTIONAL_STREAM_CODEC, Entry::tooltip, Entry::new);
        }
    }
}
