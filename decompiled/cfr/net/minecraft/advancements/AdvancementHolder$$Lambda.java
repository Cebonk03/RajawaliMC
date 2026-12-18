/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.advancements;

import java.util.function.BiFunction;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.Identifier;

final class AdvancementHolder$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String zPBTchjtgw = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private AdvancementHolder$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new AdvancementHolder((Identifier)object, (Advancement)object2);
    }
}

