/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.core;

import java.util.function.Predicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.flag.FeatureFlagSet;

final class HolderLookup$RegistryLookup$$Lambda
implements Predicate {
    private final FeatureFlagSet arg$1;
    private static transient /* synthetic */ String YcJFbPzxqR = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private HolderLookup$RegistryLookup$$Lambda(FeatureFlagSet featureFlagSet) {
        this.arg$1 = featureFlagSet;
    }

    public boolean test(Object object) {
        return HolderLookup.RegistryLookup.lambda$filterFeatures$0(this.arg$1, object);
    }
}

