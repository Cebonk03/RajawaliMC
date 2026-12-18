/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.carver;

import com.mojang.datafixers.util.Function6;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.world.level.levelgen.carver.CanyonCarverConfiguration;

final class CanyonCarverConfiguration$CanyonShapeConfiguration$$Lambda
implements Function6 {
    private static transient /* synthetic */ String PPcbFfvHTB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CanyonCarverConfiguration$CanyonShapeConfiguration$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5, Object object6) {
        return new CanyonCarverConfiguration.CanyonShapeConfiguration((FloatProvider)object, (FloatProvider)object2, (Integer)object3, (FloatProvider)object4, ((Float)object5).floatValue(), ((Float)object6).floatValue());
    }
}

