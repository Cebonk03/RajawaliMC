/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.predicates;

import java.util.Optional;
import java.util.function.Function;
import net.minecraft.world.level.storage.loot.predicates.DamageSourceCondition;

final class DamageSourceCondition$$Lambda
implements Function {
    private static transient /* synthetic */ String vCvhIYlWJS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DamageSourceCondition$$Lambda() {
    }

    public Object apply(Object object) {
        return new DamageSourceCondition((Optional)object);
    }
}

