/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.flag;

import net.minecraft.world.flag.FeatureFlagUniverse;

public class FeatureFlag {
    public final FeatureFlagUniverse universe;
    public final long mask;
    private static transient /* synthetic */ String QwysWhOiSA = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    FeatureFlag(FeatureFlagUniverse universe, int maskBit) {
        this.universe = universe;
        this.mask = 1L << maskBit;
    }
}

