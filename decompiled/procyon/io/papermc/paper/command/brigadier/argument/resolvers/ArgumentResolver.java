// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.command.brigadier.argument.resolvers;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface ArgumentResolver<T>
{
    T resolve(final CommandSourceStack p0) throws CommandSyntaxException;
}
