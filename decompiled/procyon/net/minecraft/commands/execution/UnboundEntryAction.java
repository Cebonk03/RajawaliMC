// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.execution;

@FunctionalInterface
public interface UnboundEntryAction<T>
{
    void execute(final T p0, final ExecutionContext<T> p1, final Frame p2);
    
    default EntryAction<T> bind(final T source) {
        return (context, frame) -> this.execute(source, context, frame);
    }
}
