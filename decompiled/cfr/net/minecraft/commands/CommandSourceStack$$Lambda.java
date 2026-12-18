/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.commands;

import java.util.function.BooleanSupplier;
import net.minecraft.commands.CommandSourceStack;

final class CommandSourceStack$$Lambda
implements BooleanSupplier {
    private final CommandSourceStack arg$1;
    private final String arg$2;
    private static transient /* synthetic */ String lXBXlQkIUF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CommandSourceStack$$Lambda(CommandSourceStack commandSourceStack, String string) {
        this.arg$1 = commandSourceStack;
        this.arg$2 = string;
    }

    @Override
    public boolean getAsBoolean() {
        return this.arg$1.lambda$hasPermission$0(this.arg$2);
    }
}

