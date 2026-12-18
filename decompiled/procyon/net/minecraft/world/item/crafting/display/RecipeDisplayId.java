// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting.display;

import net.minecraft.network.codec.ByteBufCodecs;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;

record RecipeDisplayId(int index) {
    public static final StreamCodec<ByteBuf, RecipeDisplayId> STREAM_CODEC;
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super ByteBuf, Integer>)ByteBufCodecs.VAR_INT, RecipeDisplayId::index, RecipeDisplayId::new);
    }
}
