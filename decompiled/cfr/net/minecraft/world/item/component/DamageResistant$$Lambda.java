/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.component;

import java.util.function.Function;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.component.DamageResistant;

final class DamageResistant$$Lambda
implements Function {
    private static transient /* synthetic */ String fLqsXHCyTM = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DamageResistant$$Lambda() {
    }

    public Object apply(Object object) {
        return new DamageResistant((TagKey)object);
    }
}

