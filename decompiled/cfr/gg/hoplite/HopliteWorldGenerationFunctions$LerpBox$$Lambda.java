/*
 * Decompiled with CFR 0.152.
 */
package gg.hoplite;

import com.mojang.datafixers.util.Function7;
import gg.hoplite.HopliteWorldGenerationFunctions;
import net.minecraft.world.level.levelgen.DensityFunction;

final class HopliteWorldGenerationFunctions$LerpBox$$Lambda
implements Function7 {
    private static transient /* synthetic */ String rHVdjtgeZt = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private HopliteWorldGenerationFunctions$LerpBox$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5, Object object6, Object object7) {
        return new HopliteWorldGenerationFunctions.LerpBox((DensityFunction)object, (DensityFunction)object2, (Integer)object3, (Integer)object4, (Integer)object5, (Integer)object6, (Integer)object7);
    }
}

