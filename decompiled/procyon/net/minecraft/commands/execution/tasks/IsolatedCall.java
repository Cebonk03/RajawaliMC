// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.execution.tasks;

import net.minecraft.commands.execution.Frame;
import net.minecraft.commands.execution.ExecutionContext;
import net.minecraft.commands.CommandResultCallback;
import net.minecraft.commands.execution.ExecutionControl;
import java.util.function.Consumer;
import net.minecraft.commands.execution.EntryAction;
import net.minecraft.commands.ExecutionCommandSource;

public class IsolatedCall<T extends ExecutionCommandSource<T>> implements EntryAction<T>
{
    private final Consumer<ExecutionControl<T>> taskProducer;
    private final CommandResultCallback output;
    
    public IsolatedCall(final Consumer<ExecutionControl<T>> taskProducer, final CommandResultCallback output) {
        this.taskProducer = taskProducer;
        this.output = output;
    }
    
    @Override
    public void execute(final ExecutionContext<T> context, final Frame frame) {
        final int i = frame.depth() + 1;
        final Frame frame2 = new Frame(i, this.output, context.frameControlForDepth(i));
        this.taskProducer.accept(ExecutionControl.create(context, frame2));
    }
}
