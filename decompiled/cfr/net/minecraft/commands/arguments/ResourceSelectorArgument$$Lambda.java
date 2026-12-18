/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.commands.arguments;

import com.mojang.brigadier.Message;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import net.minecraft.commands.arguments.ResourceSelectorArgument;

final class ResourceSelectorArgument$$Lambda
implements Dynamic2CommandExceptionType.Function {
    private static transient /* synthetic */ String sSRnLyhzMx = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ResourceSelectorArgument$$Lambda() {
    }

    @Override
    public Message apply(Object object, Object object2) {
        return ResourceSelectorArgument.lambda$static$0(object, object2);
    }
}

