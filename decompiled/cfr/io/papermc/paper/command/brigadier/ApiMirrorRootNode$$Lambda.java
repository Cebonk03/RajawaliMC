/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.command.brigadier;

import com.google.common.base.Function;
import com.mojang.brigadier.tree.CommandNode;
import io.papermc.paper.command.brigadier.ApiMirrorRootNode;

final class ApiMirrorRootNode$$Lambda
implements Function {
    private final ApiMirrorRootNode arg$1;
    private static transient /* synthetic */ String gYiVtGAXQJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ApiMirrorRootNode$$Lambda(ApiMirrorRootNode apiMirrorRootNode) {
        this.arg$1 = apiMirrorRootNode;
    }

    @Override
    public Object apply(Object object) {
        return this.arg$1.wrapNode((CommandNode)object);
    }
}

