/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network.codec;

import java.util.function.Supplier;
import net.minecraft.nbt.NbtAccounter;

final class ByteBufCodecs$$Lambda
implements Supplier {
    private static transient /* synthetic */ String WFQUTykYgD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ByteBufCodecs$$Lambda() {
    }

    public Object get() {
        return NbtAccounter.unlimitedHeap();
    }
}

