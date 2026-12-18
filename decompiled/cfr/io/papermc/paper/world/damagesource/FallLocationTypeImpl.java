/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.world.damagesource;

import io.papermc.paper.world.damagesource.FallLocationType;
import org.jspecify.annotations.NullMarked;

@NullMarked
record FallLocationTypeImpl(String id) implements FallLocationType
{
    private static transient /* synthetic */ String KLJqCKsXud = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public String translationKey() {
        return "death.fell.accident." + this.id;
    }
}

