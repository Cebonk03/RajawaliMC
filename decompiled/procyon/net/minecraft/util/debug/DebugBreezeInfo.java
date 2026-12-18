// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.debug;

import net.minecraft.network.codec.ByteBufCodecs;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.core.BlockPos;
import java.util.Optional;

record DebugBreezeInfo(Optional<Integer> attackTarget, Optional<BlockPos> jumpTarget) {
    public static final StreamCodec<ByteBuf, DebugBreezeInfo> STREAM_CODEC;
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super ByteBuf, Optional>)ByteBufCodecs.VAR_INT.apply(ByteBufCodecs::optional), DebugBreezeInfo::attackTarget, (StreamCodec<? super ByteBuf, Optional>)BlockPos.STREAM_CODEC.apply(ByteBufCodecs::optional), DebugBreezeInfo::jumpTarget, DebugBreezeInfo::new);
    }
}
