/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.trading;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

final class ItemCost$$Lambda
implements StreamCodec.CodecOperation {
    private static transient /* synthetic */ String PAjssrINUb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ItemCost$$Lambda() {
    }

    public StreamCodec apply(StreamCodec streamCodec) {
        return ByteBufCodecs.optional(streamCodec);
    }
}

