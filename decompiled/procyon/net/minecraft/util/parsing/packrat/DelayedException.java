// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.parsing.packrat;

import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.ImmutableStringReader;
import net.minecraft.util.parsing.packrat.commands.StringReaderTerms;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

public interface DelayedException<T extends Exception>
{
    T create(final String p0, final int p1);
    
    default DelayedException<CommandSyntaxException> create(final SimpleCommandExceptionType exception) {
        return (message, cursor) -> exception.createWithContext(StringReaderTerms.createReader(message, cursor));
    }
    
    default DelayedException<CommandSyntaxException> create(final DynamicCommandExceptionType exception, final String argument) {
        return (message, cursor) -> exception.createWithContext(StringReaderTerms.createReader(message, cursor), argument);
    }
}
