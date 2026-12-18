/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.util.Function6;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.storage.loot.functions.ExplorationMapFunction;

final class ExplorationMapFunction$$Lambda
implements Function6 {
    private static transient /* synthetic */ String WdTIKqsOxv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ExplorationMapFunction$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5, Object object6) {
        return new ExplorationMapFunction((List)object, (TagKey)object2, (Holder)object3, (Byte)object4, (Integer)object5, (Boolean)object6);
    }
}

