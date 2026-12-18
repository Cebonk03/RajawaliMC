// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.execution;

record CommandQueueEntry<T>(Frame frame, EntryAction<T> action) {
    public void execute(final ExecutionContext<T> context) {
        this.action.execute(context, this.frame);
    }
}
