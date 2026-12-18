// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.ByIdMap;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import java.util.function.IntFunction;

public enum ClickType
{
    PICKUP(0), 
    QUICK_MOVE(1), 
    SWAP(2), 
    CLONE(3), 
    THROW(4), 
    QUICK_CRAFT(5), 
    PICKUP_ALL(6);
    
    private static final IntFunction<ClickType> BY_ID;
    public static final StreamCodec<ByteBuf, ClickType> STREAM_CODEC;
    private final int id;
    
    private ClickType(final int id) {
        this.id = id;
    }
    
    public int id() {
        return this.id;
    }
    
    static {
        BY_ID = ByIdMap.continuous(ClickType::id, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
        STREAM_CODEC = ByteBufCodecs.idMapper(ClickType.BY_ID, ClickType::id);
    }
}
