// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.execution.tasks;

import net.minecraft.commands.execution.ExecutionContext;
import net.minecraft.commands.execution.Frame;
import net.minecraft.commands.execution.CommandQueueEntry;
import java.util.List;
import net.minecraft.commands.execution.EntryAction;

public class ContinuationTask<T, P> implements EntryAction<T>
{
    private final TaskProvider<T, P> taskFactory;
    private final List<P> arguments;
    private final CommandQueueEntry<T> selfEntry;
    private int index;
    
    private ContinuationTask(final TaskProvider<T, P> taskFactory, final List<P> arguments, final Frame frame) {
        this.taskFactory = taskFactory;
        this.arguments = arguments;
        this.selfEntry = new CommandQueueEntry<T>(frame, this);
    }
    
    @Override
    public void execute(final ExecutionContext<T> context, final Frame frame) {
        final P object = this.arguments.get(this.index);
        context.queueNext(this.taskFactory.create(frame, object));
        if (++this.index < this.arguments.size()) {
            context.queueNext(this.selfEntry);
        }
    }
    
    public static <T, P> void schedule(final ExecutionContext<T> executionContext, final Frame frame, final List<P> arguments, final TaskProvider<T, P> taskProvider) {
        final int size = arguments.size();
        switch (size) {
            case 0: {
                break;
            }
            case 1: {
                executionContext.queueNext(taskProvider.create(frame, arguments.get(0)));
                break;
            }
            case 2: {
                executionContext.queueNext(taskProvider.create(frame, arguments.get(0)));
                executionContext.queueNext(taskProvider.create(frame, arguments.get(1)));
                break;
            }
            default: {
                executionContext.queueNext((CommandQueueEntry<T>)new ContinuationTask((TaskProvider<T, P>)taskProvider, (List<P>)arguments, frame).selfEntry);
                break;
            }
        }
    }
    
    @FunctionalInterface
    public interface TaskProvider<T, P>
    {
        CommandQueueEntry<T> create(final Frame p0, final P p1);
    }
}
