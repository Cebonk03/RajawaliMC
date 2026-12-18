/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.commands;

import com.mojang.brigadier.builder.ArgumentBuilder;
import java.util.function.Function;
import net.minecraft.server.commands.FunctionCommand;
import net.minecraft.server.commands.data.DataCommands;

final class FunctionCommand$$Lambda
implements Function {
    private final DataCommands.DataProvider arg$1;
    private static transient /* synthetic */ String fgxhrfdaae = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private FunctionCommand$$Lambda(DataCommands.DataProvider dataProvider) {
        this.arg$1 = dataProvider;
    }

    public Object apply(Object object) {
        return FunctionCommand.lambda$register$4(this.arg$1, (ArgumentBuilder)object);
    }
}

