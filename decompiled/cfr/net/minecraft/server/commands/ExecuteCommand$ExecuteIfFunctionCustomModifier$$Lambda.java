/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.commands;

import java.util.function.IntPredicate;
import net.minecraft.server.commands.ExecuteCommand;

final class ExecuteCommand$ExecuteIfFunctionCustomModifier$$Lambda
implements IntPredicate {
    private static transient /* synthetic */ String sYJfJaYUWJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ExecuteCommand$ExecuteIfFunctionCustomModifier$$Lambda() {
    }

    @Override
    public boolean test(int n) {
        return ExecuteCommand.ExecuteIfFunctionCustomModifier.lambda$new$1(n);
    }
}

