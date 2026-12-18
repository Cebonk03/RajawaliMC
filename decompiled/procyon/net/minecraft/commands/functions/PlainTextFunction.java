// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.functions;

import net.minecraft.commands.FunctionInstantiationException;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.commands.execution.UnboundEntryAction;
import java.util.List;
import net.minecraft.resources.Identifier;

record PlainTextFunction<T>(Identifier id, List<UnboundEntryAction<T>> entries) implements CommandFunction<T>, InstantiatedFunction<T> {
    @Override
    public InstantiatedFunction<T> instantiate(final CompoundTag arguments, final CommandDispatcher<T> dispatcher) throws FunctionInstantiationException {
        return this;
    }
}
