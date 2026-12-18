/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.advancements.criterion;

import java.util.function.BiFunction;
import net.minecraft.advancements.criterion.TagPredicate;
import net.minecraft.tags.TagKey;

final class TagPredicate$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String hJOMBceXiL = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private TagPredicate$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new TagPredicate((TagKey)object, (Boolean)object2);
    }
}

