// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import com.mojang.serialization.MapCodec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;

public enum Unit
{
    INSTANCE;
    
    public static final Codec<Unit> CODEC;
    public static final StreamCodec<ByteBuf, Unit> STREAM_CODEC;
    
    static {
        CODEC = MapCodec.unitCodec(Unit.INSTANCE);
        STREAM_CODEC = StreamCodec.unit(Unit.INSTANCE);
    }
}
