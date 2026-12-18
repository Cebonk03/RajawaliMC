/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.util.Function4;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.functions.SetContainerLootTable;

final class SetContainerLootTable$$Lambda
implements Function4 {
    private static transient /* synthetic */ String hwPnEditAe = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SetContainerLootTable$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4) {
        return new SetContainerLootTable((List)object, (ResourceKey)object2, (Long)object3, (Holder)object4);
    }
}

