/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.commands.execution;

import java.util.Deque;
import net.minecraft.commands.execution.Frame;

final class ExecutionContext$$Lambda
implements Frame.FrameControl {
    private final Deque arg$1;
    private static transient /* synthetic */ String EIPdoAioBX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ExecutionContext$$Lambda(Deque deque) {
        this.arg$1 = deque;
    }

    @Override
    public void discard() {
        this.arg$1.clear();
    }
}

