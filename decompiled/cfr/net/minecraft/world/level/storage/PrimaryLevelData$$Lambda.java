/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage;

import java.util.function.Consumer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.storage.PrimaryLevelData;

final class PrimaryLevelData$$Lambda
implements Consumer {
    private final CompoundTag arg$1;
    private static transient /* synthetic */ String TgTHcSgJSF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PrimaryLevelData$$Lambda(CompoundTag compoundTag) {
        this.arg$1 = compoundTag;
    }

    public void accept(Object object) {
        PrimaryLevelData.lambda$setTagData$3(this.arg$1, (WorldBorder.Settings)object);
    }
}

