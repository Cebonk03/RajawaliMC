/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.adventure.providers;

import java.util.function.Predicate;
import net.minecraft.resources.Identifier;

final class ClickCallbackProviderImpl$AdventureClick$$Lambda
implements Predicate {
    private final Identifier arg$1;
    private static transient /* synthetic */ String yzGtgnwJeB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ClickCallbackProviderImpl$AdventureClick$$Lambda(Identifier identifier) {
        this.arg$1 = identifier;
    }

    public boolean test(Object object) {
        return this.arg$1.equals((Identifier)object);
    }
}

