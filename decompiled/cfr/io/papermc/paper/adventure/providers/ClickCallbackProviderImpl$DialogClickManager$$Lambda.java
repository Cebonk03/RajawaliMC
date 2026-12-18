/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.adventure.providers;

import java.util.function.Predicate;
import net.minecraft.resources.Identifier;

final class ClickCallbackProviderImpl$DialogClickManager$$Lambda
implements Predicate {
    private final Identifier arg$1;
    private static transient /* synthetic */ String TPrgXbEWlD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ClickCallbackProviderImpl$DialogClickManager$$Lambda(Identifier identifier) {
        this.arg$1 = identifier;
    }

    public boolean test(Object object) {
        return this.arg$1.equals((Identifier)object);
    }
}

