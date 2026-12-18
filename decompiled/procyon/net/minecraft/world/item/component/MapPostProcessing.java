// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.component;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.ByIdMap;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import java.util.function.IntFunction;

public enum MapPostProcessing
{
    LOCK(0), 
    SCALE(1);
    
    public static final IntFunction<MapPostProcessing> ID_MAP;
    public static final StreamCodec<ByteBuf, MapPostProcessing> STREAM_CODEC;
    private final int id;
    
    private MapPostProcessing(final int id) {
        this.id = id;
    }
    
    public int id() {
        return this.id;
    }
    
    static {
        ID_MAP = ByIdMap.continuous(MapPostProcessing::id, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
        STREAM_CODEC = ByteBufCodecs.idMapper(MapPostProcessing.ID_MAP, MapPostProcessing::id);
    }
}
