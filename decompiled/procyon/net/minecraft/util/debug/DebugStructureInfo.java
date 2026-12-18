// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.debug;

import net.minecraft.network.codec.ByteBufCodecs;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import java.util.List;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

record DebugStructureInfo(BoundingBox boundingBox, List<Piece> pieces) {
    public static final StreamCodec<ByteBuf, DebugStructureInfo> STREAM_CODEC;
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super ByteBuf, BoundingBox>)BoundingBox.STREAM_CODEC, DebugStructureInfo::boundingBox, (StreamCodec<? super ByteBuf, List>)Piece.STREAM_CODEC.apply((StreamCodec.CodecOperation<ByteBuf, Piece, T2>)ByteBufCodecs.list()), DebugStructureInfo::pieces, DebugStructureInfo::new);
    }
    
    record Piece(BoundingBox boundingBox, boolean isStart) {
        public static final StreamCodec<ByteBuf, Piece> STREAM_CODEC;
        
        static {
            STREAM_CODEC = StreamCodec.composite((StreamCodec<? super ByteBuf, BoundingBox>)BoundingBox.STREAM_CODEC, Piece::boundingBox, (StreamCodec<? super ByteBuf, Boolean>)ByteBufCodecs.BOOL, Piece::isStart, Piece::new);
        }
    }
}
