/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.nbt;

import java.util.function.Supplier;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;

final class NbtOps$$Lambda
implements Supplier {
    private final Tag arg$1;
    private static transient /* synthetic */ String QgAloHeqSh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private NbtOps$$Lambda(Tag tag) {
        this.arg$1 = tag;
    }

    public Object get() {
        return NbtOps.lambda$mergeToList$8(this.arg$1);
    }
}

