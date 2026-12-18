// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.functions;

import java.util.Optional;
import com.mojang.brigadier.ParseResults;
import net.minecraft.commands.execution.tasks.BuildContexts;
import com.mojang.brigadier.context.ContextChain;
import net.minecraft.commands.Commands;
import net.minecraft.commands.execution.UnboundEntryAction;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.StringReader;
import net.minecraft.commands.ExecutionCommandSource;
import java.util.List;
import net.minecraft.commands.FunctionInstantiationException;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;

public interface CommandFunction<T>
{
    Identifier id();
    
    InstantiatedFunction<T> instantiate(final CompoundTag p0, final CommandDispatcher<T> p1) throws FunctionInstantiationException;
    
    default boolean shouldConcatenateNextLine(final CharSequence line) {
        final int len = line.length();
        return len > 0 && line.charAt(len - 1) == '\\';
    }
    
    default <T extends ExecutionCommandSource<T>> CommandFunction<T> fromLines(final Identifier id, final CommandDispatcher<T> dispatcher, final T source, final List<String> lines) {
        final FunctionBuilder<T> functionBuilder = new FunctionBuilder<T>();
        for (int i = 0; i < lines.size(); ++i) {
            final int i2 = i + 1;
            final String trimmed = lines.get(i).trim();
            String string = null;
            Label_0152: {
                if (shouldConcatenateNextLine(trimmed)) {
                    final StringBuilder stringBuilder = new StringBuilder(trimmed);
                    while (++i != lines.size()) {
                        stringBuilder.deleteCharAt(stringBuilder.length() - 1);
                        final String trimmed2 = lines.get(i).trim();
                        stringBuilder.append(trimmed2);
                        checkCommandLineLength(stringBuilder);
                        if (!shouldConcatenateNextLine(stringBuilder)) {
                            string = stringBuilder.toString();
                            break Label_0152;
                        }
                    }
                    throw new IllegalArgumentException("Line continuation at end of file");
                }
                string = trimmed;
            }
            checkCommandLineLength(string);
            final StringReader stringReader = new StringReader(string);
            if (stringReader.canRead() && stringReader.peek() != '#') {
                if (stringReader.peek() == '/') {
                    stringReader.skip();
                    if (stringReader.peek() == '/') {
                        throw new IllegalArgumentException("Unknown or invalid command '" + string + "' on line " + i2 + " (if you intended to make a comment, use '#' not '//')");
                    }
                    final String trimmed2 = stringReader.readUnquotedString();
                    throw new IllegalArgumentException("Unknown or invalid command '" + string + "' on line " + i2 + " (did you mean '" + trimmed2 + "'? Do not use a preceding forwards slash.)");
                }
                else if (stringReader.peek() == '$') {
                    functionBuilder.addMacro(string.substring(1), i2, source);
                }
                else {
                    try {
                        functionBuilder.addCommand(parseCommand(dispatcher, source, stringReader));
                    }
                    catch (final CommandSyntaxException var11) {
                        throw new IllegalArgumentException("Whilst parsing command on line " + i2 + ": " + var11.getMessage());
                    }
                }
            }
        }
        return functionBuilder.build(id);
    }
    
    default void checkCommandLineLength(final CharSequence command) {
        if (command.length() > 2000000) {
            final CharSequence charSequence = command.subSequence(0, Math.min(512, 2000000));
            throw new IllegalStateException("Command too long: " + command.length() + " characters, contents: " + String.valueOf(charSequence) + "...");
        }
    }
    
    default <T extends ExecutionCommandSource<T>> UnboundEntryAction<T> parseCommand(final CommandDispatcher<T> dispatcher, final T source, final StringReader command) throws CommandSyntaxException {
        final ParseResults<T> parseResults = dispatcher.parse(command, source);
        Commands.validateParseResults(parseResults);
        final Optional<ContextChain<T>> optional = ContextChain.tryFlatten(parseResults.getContext().build(command.getString()));
        if (optional.isEmpty()) {
            throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownCommand().createWithContext(parseResults.getReader());
        }
        return new BuildContexts.Unbound<T>(command.getString(), optional.get());
    }
}
