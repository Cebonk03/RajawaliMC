// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.debug;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.pathfinder.Path;

record DebugPathInfo(Path path, float maxNodeDistance) {
    public static final StreamCodec<FriendlyByteBuf, DebugPathInfo> STREAM_CODEC;
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super FriendlyByteBuf, Path>)Path.STREAM_CODEC, DebugPathInfo::path, (StreamCodec<? super FriendlyByteBuf, Float>)ByteBufCodecs.FLOAT, DebugPathInfo::maxNodeDistance, DebugPathInfo::new);
    }
}
