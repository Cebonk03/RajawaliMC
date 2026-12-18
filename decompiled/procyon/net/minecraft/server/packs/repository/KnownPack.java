// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.packs.repository;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.SharedConstants;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;

record KnownPack(String namespace, String id, String version) {
    public static final StreamCodec<ByteBuf, KnownPack> STREAM_CODEC;
    public static final String VANILLA_NAMESPACE = "minecraft";
    
    public static KnownPack vanilla(final String name) {
        return new KnownPack("minecraft", name, SharedConstants.getCurrentVersion().id());
    }
    
    public boolean isVanilla() {
        return this.namespace.equals("minecraft");
    }
    
    @Override
    public String toString() {
        return this.namespace + ":" + this.id + ":" + this.version;
    }
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super ByteBuf, String>)ByteBufCodecs.STRING_UTF8, KnownPack::namespace, (StreamCodec<? super ByteBuf, String>)ByteBufCodecs.STRING_UTF8, KnownPack::id, (StreamCodec<? super ByteBuf, String>)ByteBufCodecs.STRING_UTF8, KnownPack::version, KnownPack::new);
    }
}
