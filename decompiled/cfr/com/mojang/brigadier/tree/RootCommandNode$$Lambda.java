/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.brigadier.tree;

import com.mojang.brigadier.RedirectModifier;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.RootCommandNode;
import java.util.Collection;

final class RootCommandNode$$Lambda
implements RedirectModifier {
    private static transient /* synthetic */ String uAaAMujsKb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RootCommandNode$$Lambda() {
    }

    public Collection apply(CommandContext commandContext) {
        return RootCommandNode.lambda$new$1(commandContext);
    }
}

