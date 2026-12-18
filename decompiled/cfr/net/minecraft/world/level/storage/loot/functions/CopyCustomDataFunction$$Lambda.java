/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.util.Function3;
import java.util.List;
import net.minecraft.world.level.storage.loot.functions.CopyCustomDataFunction;
import net.minecraft.world.level.storage.loot.providers.nbt.NbtProvider;

final class CopyCustomDataFunction$$Lambda
implements Function3 {
    private static transient /* synthetic */ String QMwQeECTtT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CopyCustomDataFunction$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new CopyCustomDataFunction((List)object, (NbtProvider)object2, (List)object3);
    }
}

