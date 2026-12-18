/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage;

import com.mojang.datafixers.util.Function3;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.level.storage.LevelData;

final class LevelData$RespawnData$$Lambda
implements Function3 {
    private static transient /* synthetic */ String HnvbviNliQ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LevelData$RespawnData$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new LevelData.RespawnData((GlobalPos)object, ((Float)object2).floatValue(), ((Float)object3).floatValue());
    }
}

