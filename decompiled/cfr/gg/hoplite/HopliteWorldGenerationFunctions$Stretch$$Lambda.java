/*
 * Decompiled with CFR 0.152.
 */
package gg.hoplite;

import com.mojang.datafixers.util.Function3;
import gg.hoplite.HopliteWorldGenerationFunctions;
import java.util.Optional;
import net.minecraft.world.level.levelgen.DensityFunction;

final class HopliteWorldGenerationFunctions$Stretch$$Lambda
implements Function3 {
    private static transient /* synthetic */ String cSSWBAgIeF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private HopliteWorldGenerationFunctions$Stretch$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new HopliteWorldGenerationFunctions.Stretch((DensityFunction)object, (Optional)object2, (Optional)object3);
    }
}

