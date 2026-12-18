/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.advancements;

import net.minecraft.advancements.DisplayInfo;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamDecoder;

final class DisplayInfo$$Lambda
implements StreamDecoder {
    private static transient /* synthetic */ String FzrlsDTbyQ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DisplayInfo$$Lambda() {
    }

    public Object decode(Object object) {
        return DisplayInfo.fromNetwork((RegistryFriendlyByteBuf)object);
    }
}

