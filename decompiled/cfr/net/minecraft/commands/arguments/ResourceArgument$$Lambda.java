/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.commands.arguments;

import com.mojang.brigadier.Message;
import com.mojang.brigadier.exceptions.Dynamic3CommandExceptionType;
import net.minecraft.commands.arguments.ResourceArgument;

final class ResourceArgument$$Lambda
implements Dynamic3CommandExceptionType.Function {
    private static transient /* synthetic */ String lvFfDWDGfV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ResourceArgument$$Lambda() {
    }

    @Override
    public Message apply(Object object, Object object2, Object object3) {
        return ResourceArgument.lambda$static$2(object, object2, object3);
    }
}

