/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network.syncher;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

final class EntityDataSerializers$$Lambda
implements StreamCodec.CodecOperation {
    private static transient /* synthetic */ String utCjOInUog = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private EntityDataSerializers$$Lambda() {
    }

    public StreamCodec apply(StreamCodec streamCodec) {
        return ByteBufCodecs.optional(streamCodec);
    }
}

