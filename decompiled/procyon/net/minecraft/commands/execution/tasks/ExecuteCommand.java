// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.execution.tasks;

import net.minecraft.commands.execution.TraceCallbacks;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.context.ContextChain;
import net.minecraft.commands.execution.Frame;
import net.minecraft.commands.execution.ExecutionContext;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.execution.ChainModifiers;
import net.minecraft.commands.execution.UnboundEntryAction;
import net.minecraft.commands.ExecutionCommandSource;

public class ExecuteCommand<T extends ExecutionCommandSource<T>> implements UnboundEntryAction<T>
{
    private final String commandInput;
    private final ChainModifiers modifiers;
    private final CommandContext<T> executionContext;
    
    public ExecuteCommand(final String commandInput, final ChainModifiers modifiers, final CommandContext<T> executionContext) {
        this.commandInput = commandInput;
        this.modifiers = modifiers;
        this.executionContext = executionContext;
    }
    
    @Override
    public void execute(final T source, final ExecutionContext<T> executionContext, final Frame frame) {
        try {
            executionContext.incrementCost();
            final int i = ContextChain.runExecutable(this.executionContext, source, ExecutionCommandSource.resultConsumer(), this.modifiers.isForked());
            final TraceCallbacks traceCallbacks = executionContext.tracer();
            if (traceCallbacks != null) {
                traceCallbacks.onReturn(frame.depth(), this.commandInput, i);
            }
        }
        catch (final CommandSyntaxException var9) {
            source.handleError(var9, this.modifiers.isForked(), executionContext.tracer());
        }
    }
}
