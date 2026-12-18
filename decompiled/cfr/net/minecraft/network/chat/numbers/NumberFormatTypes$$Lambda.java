/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network.chat.numbers;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

final class NumberFormatTypes$$Lambda
implements StreamCodec.CodecOperation {
    private static transient /* synthetic */ String ThmWgGtXTe = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private NumberFormatTypes$$Lambda() {
    }

    public StreamCodec apply(StreamCodec streamCodec) {
        return ByteBufCodecs.optional(streamCodec);
    }
}

