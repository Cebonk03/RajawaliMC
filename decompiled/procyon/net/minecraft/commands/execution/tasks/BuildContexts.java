// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.execution.tasks;

import net.minecraft.commands.execution.UnboundEntryAction;
import net.minecraft.network.chat.Component;
import com.mojang.brigadier.Message;
import net.minecraft.commands.execution.TraceCallbacks;
import com.mojang.brigadier.Command;
import java.util.Iterator;
import com.mojang.brigadier.RedirectModifier;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.execution.EntryAction;
import net.minecraft.commands.CommandResultCallback;
import net.minecraft.commands.execution.CustomCommandExecutor;
import net.minecraft.commands.execution.CommandQueueEntry;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Collection;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.commands.execution.ExecutionControl;
import net.minecraft.commands.execution.CustomModifierExecutor;
import net.minecraft.commands.execution.ChainModifiers;
import net.minecraft.commands.execution.Frame;
import net.minecraft.commands.execution.ExecutionContext;
import java.util.List;
import com.mojang.brigadier.context.ContextChain;
import com.google.common.annotations.VisibleForTesting;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import net.minecraft.commands.ExecutionCommandSource;

public class BuildContexts<T extends ExecutionCommandSource<T>>
{
    @VisibleForTesting
    public static final DynamicCommandExceptionType ERROR_FORK_LIMIT_REACHED;
    private final String commandInput;
    private final ContextChain<T> command;
    
    public BuildContexts(final String commandInput, final ContextChain<T> command) {
        this.commandInput = commandInput;
        this.command = command;
    }
    
    protected void execute(final T originalSource, final List<T> sources, final ExecutionContext<T> context, final Frame frame, final ChainModifiers chainModifiers) {
        ContextChain<T> contextChain = this.command;
        ChainModifiers chainModifiers2 = chainModifiers;
        List<T> list = sources;
        if (contextChain.getStage() != ContextChain.Stage.EXECUTE) {
            final int forkLimit = context.forkLimit();
            while (contextChain.getStage() != ContextChain.Stage.EXECUTE) {
                final CommandContext<T> topContext = contextChain.getTopContext();
                if (topContext.isForked()) {
                    chainModifiers2 = chainModifiers2.setForked();
                }
                final RedirectModifier<T> redirectModifier = topContext.getRedirectModifier();
                if (redirectModifier instanceof final CustomModifierExecutor.ModifierAdapter modifierAdapter) {
                    final CustomModifierExecutor.ModifierAdapter<T> customModifierExecutor = modifierAdapter;
                    customModifierExecutor.apply(originalSource, list, contextChain, chainModifiers2, ExecutionControl.create(context, frame));
                    return;
                }
                if (redirectModifier != null) {
                    context.incrementCost();
                    final boolean isForked = chainModifiers2.isForked();
                    final List<T> list2 = new ObjectArrayList<T>();
                    for (final T executionCommandSource : list) {
                        try {
                            final Collection<T> collection = ContextChain.runModifier(topContext, executionCommandSource, (commandContext, flag, i) -> {}, isForked);
                            if (list2.size() + collection.size() >= forkLimit) {
                                originalSource.handleError(BuildContexts.ERROR_FORK_LIMIT_REACHED.create(forkLimit), isForked, context.tracer());
                                return;
                            }
                            list2.addAll((Collection<? extends T>)collection);
                        }
                        catch (final CommandSyntaxException var20) {
                            executionCommandSource.handleError(var20, isForked, context.tracer());
                            if (!isForked) {
                                return;
                            }
                            continue;
                        }
                    }
                    list = list2;
                }
                contextChain = contextChain.nextStage();
            }
        }
        if (list.isEmpty()) {
            if (chainModifiers2.isReturn()) {
                context.queueNext(new CommandQueueEntry<T>(frame, FallthroughTask.instance()));
            }
        }
        else {
            final CommandContext<T> topContext2 = contextChain.getTopContext();
            final Command<T> command = topContext2.getCommand();
            if (command instanceof CustomCommandExecutor.CommandAdapter) {
                final CustomCommandExecutor.CommandAdapter<T> customCommandExecutor = (CustomCommandExecutor.CommandAdapter<T>)command;
                final ExecutionControl<T> executionControl = ExecutionControl.create(context, frame);
                for (final T executionCommandSource2 : list) {
                    customCommandExecutor.run(executionCommandSource2, contextChain, chainModifiers2, executionControl);
                }
            }
            else {
                if (chainModifiers2.isReturn()) {
                    T executionCommandSource3 = list.get(0);
                    executionCommandSource3 = executionCommandSource3.withCallback(CommandResultCallback.chain(executionCommandSource3.callback(), frame.returnValueConsumer()));
                    list = List.of(executionCommandSource3);
                }
                final ExecuteCommand<T> executeCommand = new ExecuteCommand<T>(this.commandInput, chainModifiers2, topContext2);
                ContinuationTask.schedule(context, frame, list, (frame1, argument) -> new CommandQueueEntry<Object>(frame1, executeCommand.bind(argument)));
            }
        }
    }
    
    protected void traceCommandStart(final ExecutionContext<T> executionContext, final Frame frame) {
        final TraceCallbacks traceCallbacks = executionContext.tracer();
        if (traceCallbacks != null) {
            traceCallbacks.onCommand(frame.depth(), this.commandInput);
        }
    }
    
    @Override
    public String toString() {
        return this.commandInput;
    }
    
    static {
        ERROR_FORK_LIMIT_REACHED = new DynamicCommandExceptionType(forkLimit -> Component.translatableEscape("command.forkLimit", forkLimit));
    }
    
    public static class Continuation<T extends ExecutionCommandSource<T>> extends BuildContexts<T> implements EntryAction<T>
    {
        private final ChainModifiers modifiers;
        private final T originalSource;
        private final List<T> sources;
        
        public Continuation(final String commandInput, final ContextChain<T> command, final ChainModifiers modifiers, final T originalSource, final List<T> sources) {
            super(commandInput, command);
            this.originalSource = originalSource;
            this.sources = sources;
            this.modifiers = modifiers;
        }
        
        @Override
        public void execute(final ExecutionContext<T> context, final Frame frame) {
            this.execute(this.originalSource, this.sources, context, frame, this.modifiers);
        }
    }
    
    public static class TopLevel<T extends ExecutionCommandSource<T>> extends BuildContexts<T> implements EntryAction<T>
    {
        private final T source;
        
        public TopLevel(final String commandInput, final ContextChain<T> command, final T source) {
            super(commandInput, command);
            this.source = source;
        }
        
        @Override
        public void execute(final ExecutionContext<T> context, final Frame frame) {
            this.traceCommandStart(context, frame);
            this.execute(this.source, List.of(this.source), context, frame, ChainModifiers.DEFAULT);
        }
    }
    
    public static class Unbound<T extends ExecutionCommandSource<T>> extends BuildContexts<T> implements UnboundEntryAction<T>
    {
        public Unbound(final String commandInput, final ContextChain<T> command) {
            super(commandInput, command);
        }
        
        @Override
        public void execute(final T source, final ExecutionContext<T> executionContext, final Frame frame) {
            this.traceCommandStart(executionContext, frame);
            this.execute(source, List.of(source), executionContext, frame, ChainModifiers.DEFAULT);
        }
    }
}
