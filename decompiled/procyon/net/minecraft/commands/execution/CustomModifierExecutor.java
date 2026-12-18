// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.execution;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Collection;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.RedirectModifier;
import com.mojang.brigadier.context.ContextChain;
import java.util.List;

public interface CustomModifierExecutor<T>
{
    void apply(final T p0, final List<T> p1, final ContextChain<T> p2, final ChainModifiers p3, final ExecutionControl<T> p4);
    
    public interface ModifierAdapter<T> extends RedirectModifier<T>, CustomModifierExecutor<T>
    {
        default Collection<T> apply(final CommandContext<T> context) throws CommandSyntaxException {
            throw new UnsupportedOperationException("This function should not run");
        }
    }
}
