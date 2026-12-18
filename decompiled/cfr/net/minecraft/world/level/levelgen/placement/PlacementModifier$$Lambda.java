/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.placement;

import java.util.function.Function;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;

final class PlacementModifier$$Lambda
implements Function {
    private static transient /* synthetic */ String vmoIGocFED = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PlacementModifier$$Lambda() {
    }

    public Object apply(Object object) {
        return ((PlacementModifierType)object).codec();
    }
}

