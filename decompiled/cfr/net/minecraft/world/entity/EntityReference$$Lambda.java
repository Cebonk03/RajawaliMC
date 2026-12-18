/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity;

import java.util.function.Function;
import net.minecraft.world.entity.EntityReference;

final class EntityReference$$Lambda
implements Function {
    private static transient /* synthetic */ String pBkWsjemhW = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private EntityReference$$Lambda() {
    }

    public Object apply(Object object) {
        return ((EntityReference)object).getUUID();
    }
}

