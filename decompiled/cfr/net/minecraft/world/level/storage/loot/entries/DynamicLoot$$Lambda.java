/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.entries;

import com.mojang.datafixers.util.Function5;
import java.util.List;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.loot.entries.DynamicLoot;

final class DynamicLoot$$Lambda
implements Function5 {
    private static transient /* synthetic */ String EhwBKgzQKQ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DynamicLoot$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5) {
        return new DynamicLoot((Identifier)object, (Integer)object2, (Integer)object3, (List)object4, (List)object5);
    }
}

