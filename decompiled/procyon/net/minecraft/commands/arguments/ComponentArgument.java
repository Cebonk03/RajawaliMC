// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments;

import net.minecraft.nbt.SnbtGrammar;
import net.minecraft.nbt.NbtOps;
import java.util.Arrays;
import com.mojang.brigadier.Message;
import net.minecraft.commands.CommandBuildContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.world.entity.Entity;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.core.HolderLookup;
import net.minecraft.util.parsing.packrat.commands.CommandArgumentParser;
import net.minecraft.nbt.Tag;
import com.mojang.serialization.DynamicOps;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import java.util.Collection;
import net.minecraft.network.chat.Component;
import net.minecraft.util.parsing.packrat.commands.ParserBasedArgument;

public class ComponentArgument extends ParserBasedArgument<Component>
{
    private static final Collection<String> EXAMPLES;
    public static final DynamicCommandExceptionType ERROR_INVALID_COMPONENT;
    private static final DynamicOps<Tag> OPS;
    private static final CommandArgumentParser<Tag> TAG_PARSER;
    
    private ComponentArgument(final HolderLookup.Provider registries) {
        super(ComponentArgument.TAG_PARSER.withCodec(registries.createSerializationContext(ComponentArgument.OPS), ComponentArgument.TAG_PARSER, ComponentSerialization.CODEC, ComponentArgument.ERROR_INVALID_COMPONENT));
    }
    
    public static Component getRawComponent(final CommandContext<CommandSourceStack> context, final String name) {
        return context.getArgument(name, Component.class);
    }
    
    public static Component getResolvedComponent(final CommandContext<CommandSourceStack> context, final String name, final Entity entity) throws CommandSyntaxException {
        return ComponentUtils.updateForEntity(context.getSource(), getRawComponent(context, name), entity, 0);
    }
    
    public static Component getResolvedComponent(final CommandContext<CommandSourceStack> context, final String name) throws CommandSyntaxException {
        return getResolvedComponent(context, name, context.getSource().getEntity());
    }
    
    public static ComponentArgument textComponent(final CommandBuildContext context) {
        return new ComponentArgument(context);
    }
    
    @Override
    public Collection<String> getExamples() {
        return ComponentArgument.EXAMPLES;
    }
    
    static {
        EXAMPLES = Arrays.asList("\"hello world\"", "'hello world'", "\"\"", "{text:\"hello world\"}", "[\"\"]");
        ERROR_INVALID_COMPONENT = new DynamicCommandExceptionType(component -> Component.translatableEscape("argument.component.invalid", component));
        OPS = NbtOps.INSTANCE;
        TAG_PARSER = SnbtGrammar.createParser(ComponentArgument.OPS);
    }
}
