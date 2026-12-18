/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.commands.arguments;

import com.mojang.brigadier.Message;
import com.mojang.brigadier.exceptions.Dynamic3CommandExceptionType;
import net.minecraft.commands.arguments.ResourceOrTagArgument;

final class ResourceOrTagArgument$$Lambda
implements Dynamic3CommandExceptionType.Function {
    private static transient /* synthetic */ String CSavIzFQpK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ResourceOrTagArgument$$Lambda() {
    }

    @Override
    public Message apply(Object object, Object object2, Object object3) {
        return ResourceOrTagArgument.lambda$static$1(object, object2, object3);
    }
}

