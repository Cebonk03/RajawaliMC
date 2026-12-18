/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.commands.arguments;

import com.mojang.brigadier.Message;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import net.minecraft.commands.arguments.TimeArgument;

final class TimeArgument$$Lambda
implements Dynamic2CommandExceptionType.Function {
    private static transient /* synthetic */ String fdGJXtyIYy = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private TimeArgument$$Lambda() {
    }

    @Override
    public Message apply(Object object, Object object2) {
        return TimeArgument.lambda$static$0(object, object2);
    }
}

