// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.functions;

import net.minecraft.commands.execution.UnboundEntryAction;
import java.util.List;
import net.minecraft.resources.Identifier;

public interface InstantiatedFunction<T>
{
    Identifier id();
    
    List<UnboundEntryAction<T>> entries();
}
