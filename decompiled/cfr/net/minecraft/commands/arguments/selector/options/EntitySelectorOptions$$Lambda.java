/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.commands.arguments.selector.options;

import java.util.function.Predicate;
import net.minecraft.commands.arguments.selector.EntitySelectorParser;
import net.minecraft.commands.arguments.selector.options.EntitySelectorOptions;

final class EntitySelectorOptions$$Lambda
implements Predicate {
    private static transient /* synthetic */ String eksuZlkFXb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private EntitySelectorOptions$$Lambda() {
    }

    public boolean test(Object object) {
        return EntitySelectorOptions.lambda$bootStrap$65((EntitySelectorParser)object);
    }
}

