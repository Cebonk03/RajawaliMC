/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.nbt;

import java.util.function.Consumer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

final class CompoundTag$$Lambda
implements Consumer {
    private final String arg$1;
    private final Tag arg$2;
    private static transient /* synthetic */ String KiwWhgOvBU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CompoundTag$$Lambda(String string, Tag tag) {
        this.arg$1 = string;
        this.arg$2 = tag;
    }

    public void accept(Object object) {
        CompoundTag.lambda$read$3(this.arg$1, this.arg$2, (String)object);
    }
}

