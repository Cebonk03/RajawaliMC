/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.commands;

import com.mojang.brigadier.context.ContextChain;
import java.util.function.Consumer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.execution.ExecutionContext;

final class Commands$$Lambda
implements Consumer {
    private final String arg$1;
    private final ContextChain arg$2;
    private final CommandSourceStack arg$3;
    private static transient /* synthetic */ String GQShjNtOQZ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Commands$$Lambda(String string, ContextChain contextChain, CommandSourceStack commandSourceStack) {
        this.arg$1 = string;
        this.arg$2 = contextChain;
        this.arg$3 = commandSourceStack;
    }

    public void accept(Object object) {
        Commands.lambda$performCommand$1(this.arg$1, this.arg$2, this.arg$3, (ExecutionContext)object);
    }
}

