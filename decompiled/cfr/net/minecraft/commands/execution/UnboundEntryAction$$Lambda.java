/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.commands.execution;

import net.minecraft.commands.execution.EntryAction;
import net.minecraft.commands.execution.ExecutionContext;
import net.minecraft.commands.execution.Frame;
import net.minecraft.commands.execution.UnboundEntryAction;

final class UnboundEntryAction$$Lambda
implements EntryAction {
    private final UnboundEntryAction arg$1;
    private final Object arg$2;
    private static transient /* synthetic */ String gqdXIuOnnI = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private UnboundEntryAction$$Lambda(UnboundEntryAction unboundEntryAction, Object object) {
        this.arg$1 = unboundEntryAction;
        this.arg$2 = object;
    }

    public void execute(ExecutionContext executionContext, Frame frame) {
        this.arg$1.lambda$bind$0(this.arg$2, executionContext, frame);
    }
}

