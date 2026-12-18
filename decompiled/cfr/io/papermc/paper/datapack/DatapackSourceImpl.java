/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datapack;

import io.papermc.paper.datapack.DatapackSource;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Internal
record DatapackSourceImpl(String name) implements DatapackSource
{
    private static transient /* synthetic */ String FoRxAfJJyG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public String toString() {
        return this.name;
    }
}

