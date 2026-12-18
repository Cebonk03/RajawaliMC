/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen;

import com.mojang.datafixers.util.Function8;
import java.util.List;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.levelgen.GeodeBlockSettings;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

final class GeodeBlockSettings$$Lambda
implements Function8 {
    private static transient /* synthetic */ String thIkJZrVEm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private GeodeBlockSettings$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5, Object object6, Object object7, Object object8) {
        return new GeodeBlockSettings((BlockStateProvider)object, (BlockStateProvider)object2, (BlockStateProvider)object3, (BlockStateProvider)object4, (BlockStateProvider)object5, (List)object6, (TagKey)object7, (TagKey)object8);
    }
}

