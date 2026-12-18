/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.tags;

import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.core.WritableRegistry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagLoader;

final class TagLoader$$Lambda
implements BiConsumer {
    private final WritableRegistry arg$1;
    private final ResourceKey arg$2;
    private static transient /* synthetic */ String OPlDhIMouR = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private TagLoader$$Lambda(WritableRegistry writableRegistry, ResourceKey resourceKey) {
        this.arg$1 = writableRegistry;
        this.arg$2 = resourceKey;
    }

    public void accept(Object object, Object object2) {
        TagLoader.lambda$loadTagsForRegistry$7(this.arg$1, this.arg$2, (Identifier)object, (List)object2);
    }
}

