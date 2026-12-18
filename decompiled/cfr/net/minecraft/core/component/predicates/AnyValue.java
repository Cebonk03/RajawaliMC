/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.core.component.predicates;

import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.predicates.DataComponentPredicate;

public record AnyValue(DataComponentType<?> type) implements DataComponentPredicate
{
    private static transient /* synthetic */ String QcHVuLqetl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public boolean matches(DataComponentGetter componentGetter) {
        return componentGetter.get(this.type) != null;
    }
}

