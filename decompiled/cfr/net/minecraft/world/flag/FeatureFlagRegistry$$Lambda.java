/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.flag;

import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.resources.Identifier;

final class FeatureFlagRegistry$$Lambda
implements Consumer {
    private final Set arg$1;
    private static transient /* synthetic */ String ufrKpPoqTC = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private FeatureFlagRegistry$$Lambda(Set set) {
        this.arg$1 = set;
    }

    public void accept(Object object) {
        boolean bl = this.arg$1.add((Identifier)object);
    }
}

