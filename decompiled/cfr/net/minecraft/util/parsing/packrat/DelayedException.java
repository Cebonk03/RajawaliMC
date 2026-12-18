/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.parsing.packrat;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.util.parsing.packrat.commands.StringReaderTerms;

public interface DelayedException<T extends Exception> {
    public T create(String var1, int var2);

    public static DelayedException<CommandSyntaxException> create(SimpleCommandExceptionType exception) {
        return (message, cursor) -> exception.createWithContext(StringReaderTerms.createReader(message, cursor));
    }

    public static DelayedException<CommandSyntaxException> create(DynamicCommandExceptionType exception, String argument) {
        return (message, cursor) -> exception.createWithContext(StringReaderTerms.createReader(message, cursor), argument);
    }
}

