/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.tags;

import java.util.Optional;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.WritableRegistry;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagLoader;

final class TagLoader$ElementLookup$$Lambda
implements TagLoader.ElementLookup {
    private final HolderGetter arg$1;
    private final WritableRegistry arg$2;
    private static transient /* synthetic */ String WMqAmNpkqD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private TagLoader$ElementLookup$$Lambda(HolderGetter holderGetter, WritableRegistry writableRegistry) {
        this.arg$1 = holderGetter;
        this.arg$2 = writableRegistry;
    }

    public Optional get(Identifier identifier, boolean bl) {
        return TagLoader.ElementLookup.lambda$fromWritableRegistry$1(this.arg$1, this.arg$2, identifier, bl);
    }
}

