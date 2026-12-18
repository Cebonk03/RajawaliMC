/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.functions;

import java.util.Objects;
import java.util.function.Predicate;
import net.minecraft.world.level.block.state.properties.Property;

final class CopyBlockState$$Lambda
implements Predicate {
    private static transient /* synthetic */ String oRHMwyynOx = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CopyBlockState$$Lambda() {
    }

    public boolean test(Object object) {
        return Objects.nonNull((Property)object);
    }
}

