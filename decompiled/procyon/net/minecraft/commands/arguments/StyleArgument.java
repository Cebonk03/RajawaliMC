// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments;

import net.minecraft.nbt.SnbtGrammar;
import net.minecraft.nbt.NbtOps;
import java.util.List;
import net.minecraft.network.chat.Component;
import com.mojang.brigadier.Message;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.core.HolderLookup;
import net.minecraft.util.parsing.packrat.commands.CommandArgumentParser;
import net.minecraft.nbt.Tag;
import com.mojang.serialization.DynamicOps;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import java.util.Collection;
import net.minecraft.network.chat.Style;
import net.minecraft.util.parsing.packrat.commands.ParserBasedArgument;

public class StyleArgument extends ParserBasedArgument<Style>
{
    private static final Collection<String> EXAMPLES;
    public static final DynamicCommandExceptionType ERROR_INVALID_STYLE;
    private static final DynamicOps<Tag> OPS;
    private static final CommandArgumentParser<Tag> TAG_PARSER;
    
    private StyleArgument(final HolderLookup.Provider registries) {
        super(StyleArgument.TAG_PARSER.withCodec(registries.createSerializationContext(StyleArgument.OPS), StyleArgument.TAG_PARSER, Style.Serializer.CODEC, StyleArgument.ERROR_INVALID_STYLE));
    }
    
    public static Style getStyle(final CommandContext<CommandSourceStack> context, final String name) {
        return context.getArgument(name, Style.class);
    }
    
    public static StyleArgument style(final CommandBuildContext context) {
        return new StyleArgument(context);
    }
    
    @Override
    public Collection<String> getExamples() {
        return StyleArgument.EXAMPLES;
    }
    
    static {
        EXAMPLES = List.of("{bold: true}", "{color: 'red'}", "{}");
        ERROR_INVALID_STYLE = new DynamicCommandExceptionType(object -> Component.translatableEscape("argument.style.invalid", object));
        OPS = NbtOps.INSTANCE;
        TAG_PARSER = SnbtGrammar.createParser(StyleArgument.OPS);
    }
}
