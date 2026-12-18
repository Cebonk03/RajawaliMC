/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.brigadier.builder;

import com.mojang.brigadier.RedirectModifier;
import com.mojang.brigadier.SingleRedirectModifier;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.util.Collection;

final class ArgumentBuilder$$Lambda
implements RedirectModifier {
    private final SingleRedirectModifier arg$1;
    private static transient /* synthetic */ String wAqxrYxAwj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ArgumentBuilder$$Lambda(SingleRedirectModifier singleRedirectModifier) {
        this.arg$1 = singleRedirectModifier;
    }

    public Collection apply(CommandContext commandContext) {
        return ArgumentBuilder.lambda$redirect$1(this.arg$1, commandContext);
    }
}

