/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.commands.execution.tasks;

import net.minecraft.commands.ExecutionCommandSource;
import net.minecraft.commands.execution.CommandQueueEntry;
import net.minecraft.commands.execution.Frame;
import net.minecraft.commands.execution.tasks.BuildContexts;
import net.minecraft.commands.execution.tasks.ContinuationTask;
import net.minecraft.commands.execution.tasks.ExecuteCommand;

final class BuildContexts$$Lambda
implements ContinuationTask.TaskProvider {
    private final ExecuteCommand arg$1;
    private static transient /* synthetic */ String MGjKbEauDf = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private BuildContexts$$Lambda(ExecuteCommand executeCommand) {
        this.arg$1 = executeCommand;
    }

    public CommandQueueEntry create(Frame frame, Object object) {
        return BuildContexts.lambda$execute$2(this.arg$1, frame, (ExecutionCommandSource)object);
    }
}

