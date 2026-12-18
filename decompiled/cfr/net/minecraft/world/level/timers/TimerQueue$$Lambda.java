/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.timers;

import java.util.function.Consumer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;

final class TimerQueue$$Lambda
implements Consumer {
    private final ListTag arg$1;
    private static transient /* synthetic */ String IzfxoCejPn = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private TimerQueue$$Lambda(ListTag listTag) {
        this.arg$1 = listTag;
    }

    public void accept(Object object) {
        boolean bl = this.arg$1.add((CompoundTag)object);
    }
}

