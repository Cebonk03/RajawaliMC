/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level;

import com.mojang.datafixers.util.Function3;
import java.util.Optional;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.SpawnData;

final class SpawnData$$Lambda
implements Function3 {
    private static transient /* synthetic */ String aiUfkhYmSD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SpawnData$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new SpawnData((CompoundTag)object, (Optional)object2, (Optional)object3);
    }
}

