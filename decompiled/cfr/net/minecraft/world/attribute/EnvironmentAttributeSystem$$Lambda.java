/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.attribute;

import java.util.function.Consumer;
import net.minecraft.world.attribute.EnvironmentAttributeSystem;

final class EnvironmentAttributeSystem$$Lambda
implements Consumer {
    private static transient /* synthetic */ String QmhQktHPiy = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private EnvironmentAttributeSystem$$Lambda() {
    }

    public void accept(Object object) {
        ((EnvironmentAttributeSystem.ValueSampler)object).invalidateTickCache();
    }
}

