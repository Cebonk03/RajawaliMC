// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import java.util.List;
import net.minecraft.network.protocol.Packet;

record ClientboundRecipeBookAddPacket(List<Entry> entries, boolean replace) implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundRecipeBookAddPacket> STREAM_CODEC;
    
    @Override
    public PacketType<ClientboundRecipeBookAddPacket> type() {
        return GamePacketTypes.CLIENTBOUND_RECIPE_BOOK_ADD;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleRecipeBookAdd(this);
    }
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, List>)Entry.STREAM_CODEC.apply((StreamCodec.CodecOperation<RegistryFriendlyByteBuf, Entry, T1>)ByteBufCodecs.list()), ClientboundRecipeBookAddPacket::entries, (StreamCodec<? super RegistryFriendlyByteBuf, Boolean>)ByteBufCodecs.BOOL, ClientboundRecipeBookAddPacket::replace, ClientboundRecipeBookAddPacket::new);
    }
    
    record Entry(RecipeDisplayEntry contents, byte flags) {
        public static final byte FLAG_NOTIFICATION = 1;
        public static final byte FLAG_HIGHLIGHT = 2;
        public static final StreamCodec<RegistryFriendlyByteBuf, Entry> STREAM_CODEC;
        
        public Entry(final RecipeDisplayEntry contents, final boolean notification, final boolean highlight) {
            this(contents, (byte)((notification ? 1 : 0) | (highlight ? 2 : 0)));
        }
        
        public boolean notification() {
            return (this.flags & 0x1) != 0x0;
        }
        
        public boolean highlight() {
            return (this.flags & 0x2) != 0x0;
        }
        
        static {
            STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, RecipeDisplayEntry>)RecipeDisplayEntry.STREAM_CODEC, Entry::contents, (StreamCodec<? super RegistryFriendlyByteBuf, Byte>)ByteBufCodecs.BYTE, Entry::flags, Entry::new);
        }
    }
}
