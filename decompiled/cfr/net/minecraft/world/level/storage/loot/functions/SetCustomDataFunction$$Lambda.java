/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.functions;

import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.storage.loot.functions.SetCustomDataFunction;

final class SetCustomDataFunction$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String SNrBPeEvTg = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SetCustomDataFunction$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new SetCustomDataFunction((List)object, (CompoundTag)object2);
    }
}

