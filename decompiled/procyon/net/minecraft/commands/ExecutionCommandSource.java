// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.ResultConsumer;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.execution.TraceCallbacks;
import com.mojang.brigadier.Message;
import com.mojang.brigadier.exceptions.CommandExceptionType;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.server.permissions.PermissionSetSupplier;

public interface ExecutionCommandSource<T extends ExecutionCommandSource<T>> extends PermissionSetSupplier
{
    T withCallback(final CommandResultCallback p0);
    
    CommandResultCallback callback();
    
    default T clearCallbacks() {
        return this.withCallback(CommandResultCallback.EMPTY);
    }
    
    CommandDispatcher<T> dispatcher();
    
    void handleError(final CommandExceptionType p0, final Message p1, final boolean p2, final TraceCallbacks p3);
    
    boolean isSilent();
    
    default void handleError(final CommandSyntaxException exception, final boolean success, final TraceCallbacks tracer) {
        this.handleError(exception.getType(), exception.getRawMessage(), success, tracer);
    }
    
    default <T extends ExecutionCommandSource<T>> ResultConsumer<T> resultConsumer() {
        return (context, success, result) -> context.getSource().callback().onResult(success, result);
    }
}
