// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.debug;

import net.minecraft.network.codec.ByteBufCodecs;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import java.util.List;

record DebugGoalInfo(List<DebugGoal> goals) {
    public static final StreamCodec<ByteBuf, DebugGoalInfo> STREAM_CODEC;
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super ByteBuf, List>)DebugGoal.STREAM_CODEC.apply((StreamCodec.CodecOperation<ByteBuf, DebugGoal, T1>)ByteBufCodecs.list()), DebugGoalInfo::goals, DebugGoalInfo::new);
    }
    
    record DebugGoal(int priority, boolean isRunning, String name) {
        public static final StreamCodec<ByteBuf, DebugGoal> STREAM_CODEC;
        
        static {
            STREAM_CODEC = StreamCodec.composite((StreamCodec<? super ByteBuf, Integer>)ByteBufCodecs.VAR_INT, DebugGoal::priority, (StreamCodec<? super ByteBuf, Boolean>)ByteBufCodecs.BOOL, DebugGoal::isRunning, (StreamCodec<? super ByteBuf, String>)ByteBufCodecs.stringUtf8(255), DebugGoal::name, DebugGoal::new);
        }
    }
}
