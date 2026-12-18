/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.equipment;

import java.util.function.Function;
import net.minecraft.world.entity.EntityType;

final class Equippable$Builder$$Lambda
implements Function {
    private static transient /* synthetic */ String pKztqwcGZE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Equippable$Builder$$Lambda() {
    }

    public Object apply(Object object) {
        return ((EntityType)object).builtInRegistryHolder();
    }
}

