// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments.item;

import java.util.Arrays;
import net.minecraft.network.chat.Component;
import com.mojang.brigadier.Message;
import java.util.Collections;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.functions.CommandFunction;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.resources.Identifier;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import java.util.Collection;
import com.mojang.brigadier.arguments.ArgumentType;

public class FunctionArgument implements ArgumentType<Result>
{
    private static final Collection<String> EXAMPLES;
    private static final DynamicCommandExceptionType ERROR_UNKNOWN_TAG;
    private static final DynamicCommandExceptionType ERROR_UNKNOWN_FUNCTION;
    
    public static FunctionArgument functions() {
        return new FunctionArgument();
    }
    
    @Override
    public Result parse(final StringReader reader) throws CommandSyntaxException {
        if (reader.canRead() && reader.peek() == '#') {
            reader.skip();
            final Identifier identifier = Identifier.read(reader);
            return new Result(this) {
                @Override
                public Collection<CommandFunction<CommandSourceStack>> create(final CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
                    return FunctionArgument.getFunctionTag(context, identifier);
                }
                
                @Override
                public Pair<Identifier, Either<CommandFunction<CommandSourceStack>, Collection<CommandFunction<CommandSourceStack>>>> unwrap(final CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
                    return Pair.of(identifier, Either.right(FunctionArgument.getFunctionTag(context, identifier)));
                }
                
                @Override
                public Pair<Identifier, Collection<CommandFunction<CommandSourceStack>>> unwrapToCollection(final CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
                    return Pair.of(identifier, FunctionArgument.getFunctionTag(context, identifier));
                }
            };
        }
        final Identifier identifier = Identifier.read(reader);
        return new Result(this) {
            @Override
            public Collection<CommandFunction<CommandSourceStack>> create(final CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
                return Collections.singleton(FunctionArgument.getFunction(context, identifier));
            }
            
            @Override
            public Pair<Identifier, Either<CommandFunction<CommandSourceStack>, Collection<CommandFunction<CommandSourceStack>>>> unwrap(final CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
                return Pair.of(identifier, Either.left(FunctionArgument.getFunction(context, identifier)));
            }
            
            @Override
            public Pair<Identifier, Collection<CommandFunction<CommandSourceStack>>> unwrapToCollection(final CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
                return (Pair<Identifier, Collection<CommandFunction<CommandSourceStack>>>)Pair.of(identifier, Collections.singleton(FunctionArgument.getFunction(context, identifier)));
            }
        };
    }
    
    static CommandFunction<CommandSourceStack> getFunction(final CommandContext<CommandSourceStack> context, final Identifier id) throws CommandSyntaxException {
        return context.getSource().getServer().getFunctions().get(id).orElseThrow(() -> FunctionArgument.ERROR_UNKNOWN_FUNCTION.create(id.toString()));
    }
    
    static Collection<CommandFunction<CommandSourceStack>> getFunctionTag(final CommandContext<CommandSourceStack> context, final Identifier id) throws CommandSyntaxException {
        final Collection<CommandFunction<CommandSourceStack>> tag = context.getSource().getServer().getFunctions().getTag(id);
        if (tag == null) {
            throw FunctionArgument.ERROR_UNKNOWN_TAG.create(id.toString());
        }
        return tag;
    }
    
    public static Collection<CommandFunction<CommandSourceStack>> getFunctions(final CommandContext<CommandSourceStack> context, final String name) throws CommandSyntaxException {
        return context.getArgument(name, Result.class).create(context);
    }
    
    public static Pair<Identifier, Either<CommandFunction<CommandSourceStack>, Collection<CommandFunction<CommandSourceStack>>>> getFunctionOrTag(final CommandContext<CommandSourceStack> context, final String name) throws CommandSyntaxException {
        return context.getArgument(name, Result.class).unwrap(context);
    }
    
    public static Pair<Identifier, Collection<CommandFunction<CommandSourceStack>>> getFunctionCollection(final CommandContext<CommandSourceStack> context, final String name) throws CommandSyntaxException {
        return context.getArgument(name, Result.class).unwrapToCollection(context);
    }
    
    @Override
    public Collection<String> getExamples() {
        return FunctionArgument.EXAMPLES;
    }
    
    static {
        EXAMPLES = Arrays.asList("foo", "foo:bar", "#foo");
        ERROR_UNKNOWN_TAG = new DynamicCommandExceptionType(tag -> Component.translatableEscape("arguments.function.tag.unknown", tag));
        ERROR_UNKNOWN_FUNCTION = new DynamicCommandExceptionType(function -> Component.translatableEscape("arguments.function.unknown", function));
    }
    
    public interface Result
    {
        Collection<CommandFunction<CommandSourceStack>> create(final CommandContext<CommandSourceStack> p0) throws CommandSyntaxException;
        
        Pair<Identifier, Either<CommandFunction<CommandSourceStack>, Collection<CommandFunction<CommandSourceStack>>>> unwrap(final CommandContext<CommandSourceStack> p0) throws CommandSyntaxException;
        
        Pair<Identifier, Collection<CommandFunction<CommandSourceStack>>> unwrapToCollection(final CommandContext<CommandSourceStack> p0) throws CommandSyntaxException;
    }
}
