/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.tags;

import java.util.function.Consumer;
import net.minecraft.tags.TagLoader;

final class TagLoader$SortingEntry$$Lambda
implements Consumer {
    private final Consumer arg$1;
    private static transient /* synthetic */ String rhpwFXdCcv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private TagLoader$SortingEntry$$Lambda(Consumer consumer) {
        this.arg$1 = consumer;
    }

    public void accept(Object object) {
        TagLoader.SortingEntry.lambda$visitOptionalDependencies$1(this.arg$1, (TagLoader.EntryWithSource)object);
    }
}

