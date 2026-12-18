/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.entries;

import com.mojang.datafixers.util.Function6;
import java.util.List;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.storage.loot.entries.TagEntry;

final class TagEntry$$Lambda
implements Function6 {
    private static transient /* synthetic */ String FCwlsCyZNL = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private TagEntry$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5, Object object6) {
        return new TagEntry((TagKey)object, (Boolean)object2, (Integer)object3, (Integer)object4, (List)object5, (List)object6);
    }
}

