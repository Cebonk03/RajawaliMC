// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments;

import java.util.Arrays;
import net.minecraft.network.chat.Component;
import com.mojang.brigadier.Message;
import net.minecraft.stats.Stat;
import java.util.Iterator;
import java.util.List;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.stats.StatType;
import net.minecraft.core.registries.BuiltInRegistries;
import com.google.common.collect.Lists;
import com.mojang.brigadier.suggestion.Suggestions;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.ImmutableStringReader;
import com.mojang.brigadier.StringReader;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import java.util.Collection;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;
import com.mojang.brigadier.arguments.ArgumentType;

public class ObjectiveCriteriaArgument implements ArgumentType<ObjectiveCriteria>
{
    private static final Collection<String> EXAMPLES;
    public static final DynamicCommandExceptionType ERROR_INVALID_VALUE;
    
    private ObjectiveCriteriaArgument() {
    }
    
    public static ObjectiveCriteriaArgument criteria() {
        return new ObjectiveCriteriaArgument();
    }
    
    public static ObjectiveCriteria getCriteria(final CommandContext<CommandSourceStack> context, final String name) {
        return context.getArgument(name, ObjectiveCriteria.class);
    }
    
    @Override
    public ObjectiveCriteria parse(final StringReader reader) throws CommandSyntaxException {
        final int cursor = reader.getCursor();
        while (reader.canRead() && reader.peek() != ' ') {
            reader.skip();
        }
        final String sub = reader.getString().substring(cursor, reader.getCursor());
        return ObjectiveCriteria.byName(sub).orElseThrow(() -> {
            reader.setCursor(cursor);
            return ObjectiveCriteriaArgument.ERROR_INVALID_VALUE.createWithContext(reader, sub);
        });
    }
    
    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(final CommandContext<S> context, final SuggestionsBuilder builder) {
        final List<String> list = (List<String>)Lists.newArrayList((Iterable<?>)ObjectiveCriteria.getCustomCriteriaNames());
        for (final StatType<?> statType : BuiltInRegistries.STAT_TYPE) {
            for (final Object object : statType.getRegistry()) {
                final String name = this.getName(statType, object);
                list.add(name);
            }
        }
        return SharedSuggestionProvider.suggest(list, builder);
    }
    
    public <T> String getName(final StatType<T> type, final Object value) {
        return Stat.buildName((StatType<Object>)type, value);
    }
    
    @Override
    public Collection<String> getExamples() {
        return ObjectiveCriteriaArgument.EXAMPLES;
    }
    
    static {
        EXAMPLES = Arrays.asList("foo", "foo.bar.baz", "minecraft:foo");
        ERROR_INVALID_VALUE = new DynamicCommandExceptionType(criterion -> Component.translatableEscape("argument.criteria.invalid", criterion));
    }
}
