/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.advancements;

import java.util.Map;
import java.util.function.Function;
import net.minecraft.resources.Identifier;

final class AdvancementTree$$Lambda
implements Function {
    private final Map arg$1;
    private static transient /* synthetic */ String qGGQRPWVqL = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private AdvancementTree$$Lambda(Map map) {
        this.arg$1 = map;
    }

    public Object apply(Object object) {
        return this.arg$1.get((Identifier)object);
    }
}

