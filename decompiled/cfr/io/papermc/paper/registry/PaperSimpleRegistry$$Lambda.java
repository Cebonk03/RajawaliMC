/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry;

import io.papermc.paper.registry.PaperSimpleRegistry;
import java.util.function.Predicate;
import org.bukkit.entity.EntityType;

final class PaperSimpleRegistry$$Lambda
implements Predicate {
    private static transient /* synthetic */ String ZprSlRIvwf = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PaperSimpleRegistry$$Lambda() {
    }

    public boolean test(Object object) {
        return PaperSimpleRegistry.lambda$entityType$0((EntityType)object);
    }
}

