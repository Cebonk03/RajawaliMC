// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import java.util.List;
import net.minecraft.network.protocol.Packet;

record ClientboundRecipeBookRemovePacket(List<RecipeDisplayId> recipes) implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<ByteBuf, ClientboundRecipeBookRemovePacket> STREAM_CODEC;
    
    @Override
    public PacketType<ClientboundRecipeBookRemovePacket> type() {
        return GamePacketTypes.CLIENTBOUND_RECIPE_BOOK_REMOVE;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleRecipeBookRemove(this);
    }
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super ByteBuf, List>)RecipeDisplayId.STREAM_CODEC.apply((StreamCodec.CodecOperation<ByteBuf, RecipeDisplayId, T1>)ByteBufCodecs.list()), ClientboundRecipeBookRemovePacket::recipes, ClientboundRecipeBookRemovePacket::new);
    }
}
