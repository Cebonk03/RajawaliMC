// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.debug;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.ByIdMap;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import java.util.function.IntFunction;

public enum DebugEntityBlockIntersection
{
    IN_BLOCK(0, 1610678016), 
    IN_FLUID(1, 1610612991), 
    IN_AIR(2, 1613968179);
    
    private static final IntFunction<DebugEntityBlockIntersection> BY_ID;
    public static final StreamCodec<ByteBuf, DebugEntityBlockIntersection> STREAM_CODEC;
    private final int id;
    private final int color;
    
    private DebugEntityBlockIntersection(final int id, final int color) {
        this.id = id;
        this.color = color;
    }
    
    public int color() {
        return this.color;
    }
    
    static {
        BY_ID = ByIdMap.continuous(debugEntityBlockIntersection -> debugEntityBlockIntersection.id, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
        STREAM_CODEC = ByteBufCodecs.idMapper(DebugEntityBlockIntersection.BY_ID, debugEntityBlockIntersection -> debugEntityBlockIntersection.id);
    }
}
