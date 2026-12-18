/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.brigadier;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.tree.CommandNode;
import java.util.function.Predicate;

final class CommandDispatcher$$Lambda
implements Predicate {
    private final Object arg$1;
    private static transient /* synthetic */ String ZwbtkhoQZs = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CommandDispatcher$$Lambda(Object object) {
        this.arg$1 = object;
    }

    public boolean test(Object object) {
        return CommandDispatcher.lambda$getSmartUsage$2(this.arg$1, (CommandNode)object);
    }
}

