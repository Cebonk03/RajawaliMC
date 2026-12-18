// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.debug;

import net.minecraft.network.codec.ByteBufCodecs;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import java.util.List;
import net.minecraft.core.BlockPos;
import java.util.Optional;

record DebugBeeInfo(Optional<BlockPos> hivePos, Optional<BlockPos> flowerPos, int travelTicks, List<BlockPos> blacklistedHives) {
    public static final StreamCodec<ByteBuf, DebugBeeInfo> STREAM_CODEC;
    
    public boolean hasHive(final BlockPos pos) {
        return this.hivePos.isPresent() && pos.equals(this.hivePos.get());
    }
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super ByteBuf, Optional>)BlockPos.STREAM_CODEC.apply(ByteBufCodecs::optional), DebugBeeInfo::hivePos, (StreamCodec<? super ByteBuf, Optional>)BlockPos.STREAM_CODEC.apply(ByteBufCodecs::optional), DebugBeeInfo::flowerPos, (StreamCodec<? super ByteBuf, Integer>)ByteBufCodecs.VAR_INT, DebugBeeInfo::travelTicks, (StreamCodec<? super ByteBuf, List>)BlockPos.STREAM_CODEC.apply((StreamCodec.CodecOperation<ByteBuf, BlockPos, T4>)ByteBufCodecs.list()), DebugBeeInfo::blacklistedHives, DebugBeeInfo::new);
    }
}
