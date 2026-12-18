// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.execution.tasks;

import net.minecraft.commands.execution.TraceCallbacks;
import java.util.List;
import net.minecraft.commands.execution.EntryAction;
import net.minecraft.commands.execution.CommandQueueEntry;
import net.minecraft.commands.execution.Frame;
import net.minecraft.commands.execution.ExecutionContext;
import net.minecraft.commands.CommandResultCallback;
import net.minecraft.commands.functions.InstantiatedFunction;
import net.minecraft.commands.execution.UnboundEntryAction;
import net.minecraft.commands.ExecutionCommandSource;

public class CallFunction<T extends ExecutionCommandSource<T>> implements UnboundEntryAction<T>
{
    private final InstantiatedFunction<T> function;
    private final CommandResultCallback resultCallback;
    private final boolean returnParentFrame;
    
    public CallFunction(final InstantiatedFunction<T> function, final CommandResultCallback resultCallback, final boolean returnParentFrame) {
        this.function = function;
        this.resultCallback = resultCallback;
        this.returnParentFrame = returnParentFrame;
    }
    
    @Override
    public void execute(final T source, final ExecutionContext<T> executionContext, final Frame frame) {
        executionContext.incrementCost();
        final List<UnboundEntryAction<T>> list = this.function.entries();
        final TraceCallbacks traceCallbacks = executionContext.tracer();
        if (traceCallbacks != null) {
            traceCallbacks.onCall(frame.depth(), this.function.id(), this.function.entries().size());
        }
        final int i = frame.depth() + 1;
        final Frame.FrameControl frameControl = this.returnParentFrame ? frame.frameControl() : executionContext.frameControlForDepth(i);
        final Frame frame2 = new Frame(i, this.resultCallback, frameControl);
        ContinuationTask.schedule(executionContext, frame2, list, (frame2, argument) -> new CommandQueueEntry<Object>(frame2, (EntryAction<Object>)argument.bind(source)));
    }
}
