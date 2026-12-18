// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.execution;

import net.minecraft.commands.ExecutionCommandSource;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.ContextChain;

public interface CustomCommandExecutor<T>
{
    void run(final T p0, final ContextChain<T> p1, final ChainModifiers p2, final ExecutionControl<T> p3);
    
    public interface CommandAdapter<T> extends Command<T>, CustomCommandExecutor<T>
    {
        default int run(final CommandContext<T> context) throws CommandSyntaxException {
            throw new UnsupportedOperationException("This function should not run");
        }
    }
    
    public abstract static class WithErrorHandling<T extends ExecutionCommandSource<T>> implements CustomCommandExecutor<T>
    {
        @Override
        public final void run(final T source, final ContextChain<T> contextChain, final ChainModifiers chainModifiers, final ExecutionControl<T> executionControl) {
            try {
                this.runGuarded(source, contextChain, chainModifiers, executionControl);
            }
            catch (final CommandSyntaxException var6) {
                this.onError(var6, source, chainModifiers, executionControl.tracer());
                source.callback().onFailure();
            }
        }
        
        protected void onError(final CommandSyntaxException error, final T source, final ChainModifiers chainModifiers, final TraceCallbacks tracer) {
            source.handleError(error, chainModifiers.isForked(), tracer);
        }
        
        protected abstract void runGuarded(final T p0, final ContextChain<T> p1, final ChainModifiers p2, final ExecutionControl<T> p3) throws CommandSyntaxException;
    }
}
