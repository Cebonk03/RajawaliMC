/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.commands.arguments;

import java.util.function.Function;
import net.minecraft.commands.arguments.NbtPathArgument;

final class NbtPathArgument$NbtPath$$Lambda
implements Function {
    private static transient /* synthetic */ String ApOpWlmamf = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private NbtPathArgument$NbtPath$$Lambda() {
    }

    public Object apply(Object object) {
        return ((NbtPathArgument.NbtPath)object).asString();
    }
}

