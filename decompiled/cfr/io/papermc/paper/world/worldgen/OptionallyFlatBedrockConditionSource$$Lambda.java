/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.world.worldgen;

import com.mojang.datafixers.util.Function4;
import io.papermc.paper.world.worldgen.OptionallyFlatBedrockConditionSource;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.VerticalAnchor;

final class OptionallyFlatBedrockConditionSource$$Lambda
implements Function4 {
    private static transient /* synthetic */ String wfWmMjASqk = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private OptionallyFlatBedrockConditionSource$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4) {
        return new OptionallyFlatBedrockConditionSource((Identifier)object, (VerticalAnchor)object2, (VerticalAnchor)object3, (Boolean)object4);
    }
}

