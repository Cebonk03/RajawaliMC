/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot;

import com.mojang.datafixers.util.Function5;
import java.util.List;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;

final class LootPool$$Lambda
implements Function5 {
    private static transient /* synthetic */ String tiavMcmEQu = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LootPool$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5) {
        return new LootPool((List)object, (List)object2, (List)object3, (NumberProvider)object4, (NumberProvider)object5);
    }
}

