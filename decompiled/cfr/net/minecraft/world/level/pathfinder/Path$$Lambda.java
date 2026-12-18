/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.pathfinder;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamDecoder;
import net.minecraft.world.level.pathfinder.Path;

final class Path$$Lambda
implements StreamDecoder {
    private static transient /* synthetic */ String VRRJbYeYOp = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Path$$Lambda() {
    }

    public Object decode(Object object) {
        return Path.createFromStream((FriendlyByteBuf)object);
    }
}

