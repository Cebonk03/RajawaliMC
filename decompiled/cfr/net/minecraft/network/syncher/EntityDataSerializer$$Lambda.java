/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network.syncher;

import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.syncher.EntityDataSerializer;

final class EntityDataSerializer$$Lambda
implements EntityDataSerializer.ForValueType {
    private final StreamCodec arg$1;
    private static transient /* synthetic */ String bMERcmVycA = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private EntityDataSerializer$$Lambda(StreamCodec streamCodec) {
        this.arg$1 = streamCodec;
    }

    @Override
    public StreamCodec codec() {
        return EntityDataSerializer.lambda$forValueType$0(this.arg$1);
    }
}

