/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.commands;

import java.util.function.Function;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.flag.FeatureFlagSet;

final class CommandBuildContext$1$$Lambda
implements Function {
    private final FeatureFlagSet arg$1;
    private static transient /* synthetic */ String YLSuyGlaHv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CommandBuildContext$1$$Lambda(FeatureFlagSet featureFlagSet) {
        this.arg$1 = featureFlagSet;
    }

    public Object apply(Object object) {
        return CommandBuildContext.1.lambda$lookup$0(this.arg$1, (HolderLookup.RegistryLookup)object);
    }
}

