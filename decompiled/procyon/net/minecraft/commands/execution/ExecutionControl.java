// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.execution;

import net.minecraft.commands.ExecutionCommandSource;

public interface ExecutionControl<T>
{
    void queueNext(final EntryAction<T> p0);
    
    void tracer(final TraceCallbacks p0);
    
    TraceCallbacks tracer();
    
    Frame currentFrame();
    
    default <T extends ExecutionCommandSource<T>> ExecutionControl<T> create(final ExecutionContext<T> executionContext, final Frame frame) {
        return new ExecutionControl<T>() {
            @Override
            public void queueNext(final EntryAction<T> entry) {
                executionContext.queueNext(new CommandQueueEntry(frame, entry));
            }
            
            @Override
            public void tracer(final TraceCallbacks tracer) {
                executionContext.tracer(tracer);
            }
            
            @Override
            public TraceCallbacks tracer() {
                return executionContext.tracer();
            }
            
            @Override
            public Frame currentFrame() {
                return frame;
            }
        };
    }
}
