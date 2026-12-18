// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.execution;

@FunctionalInterface
public interface EntryAction<T>
{
    void execute(final ExecutionContext<T> p0, final Frame p1);
}
