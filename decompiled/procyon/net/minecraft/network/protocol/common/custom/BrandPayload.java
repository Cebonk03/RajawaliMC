// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.common.custom;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

record BrandPayload(String brand) implements CustomPacketPayload {
    public static final StreamCodec<FriendlyByteBuf, BrandPayload> STREAM_CODEC;
    public static final Type<BrandPayload> TYPE;
    
    private BrandPayload(final FriendlyByteBuf buffer) {
        this(buffer.readUtf());
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeUtf(this.brand);
    }
    
    @Override
    public Type<BrandPayload> type() {
        return BrandPayload.TYPE;
    }
    
    static {
        STREAM_CODEC = CustomPacketPayload.codec(BrandPayload::write, BrandPayload::new);
        TYPE = CustomPacketPayload.createType("brand");
    }
}
