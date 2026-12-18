/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function13;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.levelgen.GeodeBlockSettings;
import net.minecraft.world.level.levelgen.GeodeCrackSettings;
import net.minecraft.world.level.levelgen.GeodeLayerSettings;
import net.minecraft.world.level.levelgen.feature.configurations.GeodeConfiguration;

final class GeodeConfiguration$$Lambda
implements Function13 {
    private static transient /* synthetic */ String UYsulAIKgc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private GeodeConfiguration$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5, Object object6, Object object7, Object object8, Object object9, Object object10, Object object11, Object object12, Object object13) {
        return new GeodeConfiguration((GeodeBlockSettings)object, (GeodeLayerSettings)object2, (GeodeCrackSettings)object3, (Double)object4, (Double)object5, (Boolean)object6, (IntProvider)object7, (IntProvider)object8, (IntProvider)object9, (Integer)object10, (Integer)object11, (Double)object12, (Integer)object13);
    }
}

