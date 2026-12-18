/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.crafting.display;

import java.util.function.Predicate;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.crafting.display.SlotDisplay;

final class SlotDisplay$Composite$$Lambda
implements Predicate {
    private final FeatureFlagSet arg$1;
    private static transient /* synthetic */ String yoPmmPZnJe = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SlotDisplay$Composite$$Lambda(FeatureFlagSet featureFlagSet) {
        this.arg$1 = featureFlagSet;
    }

    public boolean test(Object object) {
        return SlotDisplay.Composite.lambda$isEnabled$2(this.arg$1, (SlotDisplay)object);
    }
}

