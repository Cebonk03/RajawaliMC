/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.debug;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamDecoder;
import net.minecraft.util.debug.DebugBrainDump;

final class DebugBrainDump$$Lambda
implements StreamDecoder {
    private static transient /* synthetic */ String XmcGugGfSX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DebugBrainDump$$Lambda() {
    }

    public Object decode(Object object) {
        return new DebugBrainDump((FriendlyByteBuf)object);
    }
}

