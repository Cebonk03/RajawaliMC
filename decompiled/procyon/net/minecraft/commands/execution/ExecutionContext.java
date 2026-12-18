// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.execution;

import com.mojang.logging.LogUtils;
import net.minecraft.commands.execution.tasks.BuildContexts;
import com.mojang.brigadier.context.ContextChain;
import net.minecraft.commands.execution.tasks.CallFunction;
import net.minecraft.commands.functions.InstantiatedFunction;
import java.util.Objects;
import net.minecraft.commands.ExecutionCommandSource;
import net.minecraft.commands.CommandResultCallback;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import com.google.common.collect.Queues;
import java.util.List;
import java.util.Deque;
import net.minecraft.util.profiling.ProfilerFiller;
import org.slf4j.Logger;

public class ExecutionContext<T> implements AutoCloseable
{
    private static final int MAX_QUEUE_DEPTH = 10000000;
    private static final Logger LOGGER;
    private final int commandLimit;
    private final int forkLimit;
    private final ProfilerFiller profiler;
    private TraceCallbacks tracer;
    private int commandQuota;
    private boolean queueOverflow;
    private final Deque<CommandQueueEntry<T>> commandQueue;
    private final List<CommandQueueEntry<T>> newTopCommands;
    private int currentFrameDepth;
    
    public ExecutionContext(final int commandQuota, final int forkLimit, final ProfilerFiller profiler) {
        this.commandQueue = (Deque<CommandQueueEntry<T>>)Queues.newArrayDeque();
        this.newTopCommands = new ObjectArrayList<CommandQueueEntry<T>>();
        this.commandLimit = commandQuota;
        this.forkLimit = forkLimit;
        this.profiler = profiler;
        this.commandQuota = commandQuota;
    }
    
    private static <T extends ExecutionCommandSource<T>> Frame createTopFrame(final ExecutionContext<T> executionContext, final CommandResultCallback returnValueConsumer) {
        if (executionContext.currentFrameDepth == 0) {
            final int depth = 0;
            final Deque<CommandQueueEntry<T>> commandQueue = executionContext.commandQueue;
            Objects.requireNonNull(commandQueue);
            return new Frame(depth, returnValueConsumer, commandQueue::clear);
        }
        final int i = executionContext.currentFrameDepth + 1;
        return new Frame(i, returnValueConsumer, executionContext.frameControlForDepth(i));
    }
    
    public static <T extends ExecutionCommandSource<T>> void queueInitialFunctionCall(final ExecutionContext<T> executionContext, final InstantiatedFunction<T> function, final T source, final CommandResultCallback returnValueConsumer) {
        executionContext.queueNext(new CommandQueueEntry<T>(createTopFrame(executionContext, returnValueConsumer), new CallFunction<T>(function, source.callback(), false).bind(source)));
    }
    
    public static <T extends ExecutionCommandSource<T>> void queueInitialCommandExecution(final ExecutionContext<T> executionContext, final String commandInput, final ContextChain<T> command, final T source, final CommandResultCallback returnValueConsumer) {
        executionContext.queueNext(new CommandQueueEntry<T>(createTopFrame(executionContext, returnValueConsumer), new BuildContexts.TopLevel<T>(commandInput, command, source)));
    }
    
    private void handleQueueOverflow() {
        this.queueOverflow = true;
        this.newTopCommands.clear();
        this.commandQueue.clear();
    }
    
    public void queueNext(final CommandQueueEntry<T> entry) {
        if (this.newTopCommands.size() + this.commandQueue.size() > 10000000) {
            this.handleQueueOverflow();
        }
        if (!this.queueOverflow) {
            this.newTopCommands.add(entry);
        }
    }
    
    public void discardAtDepthOrHigher(final int depth) {
        while (!this.commandQueue.isEmpty() && this.commandQueue.peek().frame().depth() >= depth) {
            this.commandQueue.removeFirst();
        }
    }
    
    public Frame.FrameControl frameControlForDepth(final int depth) {
        return () -> this.discardAtDepthOrHigher(depth);
    }
    
    public void runCommandQueue() {
        this.pushNewCommands();
        while (true) {
            while (this.commandQuota > 0) {
                final CommandQueueEntry<T> commandQueueEntry = this.commandQueue.pollFirst();
                if (commandQueueEntry == null) {
                    return;
                }
                this.currentFrameDepth = commandQueueEntry.frame().depth();
                commandQueueEntry.execute(this);
                if (this.queueOverflow) {
                    ExecutionContext.LOGGER.error("Command execution stopped due to command queue overflow (max {})", (Object)10000000);
                    this.currentFrameDepth = 0;
                    return;
                }
                this.pushNewCommands();
            }
            ExecutionContext.LOGGER.info("Command execution stopped due to limit (executed {} commands)", (Object)this.commandLimit);
            continue;
        }
    }
    
    private void pushNewCommands() {
        for (int i = this.newTopCommands.size() - 1; i >= 0; --i) {
            this.commandQueue.addFirst(this.newTopCommands.get(i));
        }
        this.newTopCommands.clear();
    }
    
    public void tracer(final TraceCallbacks tracer) {
        this.tracer = tracer;
    }
    
    public TraceCallbacks tracer() {
        return this.tracer;
    }
    
    public ProfilerFiller profiler() {
        return this.profiler;
    }
    
    public int forkLimit() {
        return this.forkLimit;
    }
    
    public void incrementCost() {
        --this.commandQuota;
    }
    
    @Override
    public void close() {
        if (this.tracer != null) {
            this.tracer.close();
        }
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
