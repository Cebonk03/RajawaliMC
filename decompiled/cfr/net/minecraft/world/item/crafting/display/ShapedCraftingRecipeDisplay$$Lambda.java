/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.crafting.display;

import java.util.function.Predicate;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;

final class ShapedCraftingRecipeDisplay$$Lambda
implements Predicate {
    private final FeatureFlagSet arg$1;
    private static transient /* synthetic */ String rufuLRSthU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ShapedCraftingRecipeDisplay$$Lambda(FeatureFlagSet featureFlagSet) {
        this.arg$1 = featureFlagSet;
    }

    public boolean test(Object object) {
        return ShapedCraftingRecipeDisplay.lambda$isEnabled$1(this.arg$1, (SlotDisplay)object);
    }
}

