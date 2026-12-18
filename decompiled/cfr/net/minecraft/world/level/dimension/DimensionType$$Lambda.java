/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.dimension;

import com.mojang.datafixers.util.Function14;
import net.minecraft.core.HolderSet;
import net.minecraft.tags.TagKey;
import net.minecraft.world.attribute.EnvironmentAttributeMap;
import net.minecraft.world.level.dimension.DimensionType;

final class DimensionType$$Lambda
implements Function14 {
    private static transient /* synthetic */ String VBVgNlAzHo = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DimensionType$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5, Object object6, Object object7, Object object8, Object object9, Object object10, Object object11, Object object12, Object object13, Object object14) {
        return new DimensionType((Boolean)object, (Boolean)object2, (Boolean)object3, (Double)object4, (Integer)object5, (Integer)object6, (Integer)object7, (TagKey)object8, ((Float)object9).floatValue(), (DimensionType.MonsterSettings)object10, (DimensionType.Skybox)object11, (DimensionType.CardinalLightType)object12, (EnvironmentAttributeMap)object13, (HolderSet)object14);
    }
}

