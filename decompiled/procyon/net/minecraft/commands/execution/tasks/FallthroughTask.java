// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.execution.tasks;

import net.minecraft.commands.execution.Frame;
import net.minecraft.commands.execution.ExecutionContext;
import net.minecraft.commands.execution.EntryAction;
import net.minecraft.commands.ExecutionCommandSource;

public class FallthroughTask<T extends ExecutionCommandSource<T>> implements EntryAction<T>
{
    private static final FallthroughTask<? extends ExecutionCommandSource<?>> INSTANCE;
    
    public static <T extends ExecutionCommandSource<T>> EntryAction<T> instance() {
        return (EntryAction<T>)FallthroughTask.INSTANCE;
    }
    
    @Override
    public void execute(final ExecutionContext<T> context, final Frame frame) {
        frame.returnFailure();
        frame.discard();
    }
    
    static {
        INSTANCE = new FallthroughTask<ExecutionCommandSource<?>>();
    }
}
