/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot;

import com.mojang.datafixers.util.Function4;
import java.util.List;
import java.util.Optional;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.world.level.storage.loot.LootTable;

final class LootTable$$Lambda
implements Function4 {
    private static transient /* synthetic */ String mCUTUVuXqG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LootTable$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4) {
        return new LootTable((ContextKeySet)object, (Optional)object2, (List)object3, (List)object4);
    }
}

