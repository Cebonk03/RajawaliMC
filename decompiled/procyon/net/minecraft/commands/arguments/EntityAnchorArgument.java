// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments;

import net.minecraft.util.Util;
import com.google.common.collect.Maps;
import java.util.HashMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import java.util.function.BiFunction;
import java.util.Map;
import java.util.Arrays;
import net.minecraft.network.chat.Component;
import com.mojang.brigadier.Message;
import net.minecraft.commands.SharedSuggestionProvider;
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
import com.mojang.brigadier.arguments.ArgumentType;

public class EntityAnchorArgument implements ArgumentType<Anchor>
{
    private static final Collection<String> EXAMPLES;
    private static final DynamicCommandExceptionType ERROR_INVALID;
    
    public static Anchor getAnchor(final CommandContext<CommandSourceStack> context, final String name) {
        return context.getArgument(name, Anchor.class);
    }
    
    public static EntityAnchorArgument anchor() {
        return new EntityAnchorArgument();
    }
    
    @Override
    public Anchor parse(final StringReader reader) throws CommandSyntaxException {
        final int cursor = reader.getCursor();
        final String unquotedString = reader.readUnquotedString();
        final Anchor byName = Anchor.getByName(unquotedString);
        if (byName == null) {
            reader.setCursor(cursor);
            throw EntityAnchorArgument.ERROR_INVALID.createWithContext(reader, unquotedString);
        }
        return byName;
    }
    
    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(final CommandContext<S> context, final SuggestionsBuilder builder) {
        return SharedSuggestionProvider.suggest(Anchor.BY_NAME.keySet(), builder);
    }
    
    @Override
    public Collection<String> getExamples() {
        return EntityAnchorArgument.EXAMPLES;
    }
    
    static {
        EXAMPLES = Arrays.asList("eyes", "feet");
        ERROR_INVALID = new DynamicCommandExceptionType(anchor -> Component.translatableEscape("argument.anchor.invalid", anchor));
    }
    
    public enum Anchor
    {
        FEET("feet", (pos, entity) -> pos), 
        EYES("eyes", (pos, entity) -> new Vec3(pos.x, pos.y + entity.getEyeHeight(), pos.z));
        
        static final Map<String, Anchor> BY_NAME;
        private final String name;
        private final BiFunction<Vec3, Entity, Vec3> transform;
        
        private Anchor(final String name, final BiFunction<Vec3, Entity, Vec3> transform) {
            this.name = name;
            this.transform = transform;
        }
        
        public static Anchor getByName(final String name) {
            return Anchor.BY_NAME.get(name);
        }
        
        public Vec3 apply(final Entity entity) {
            return this.transform.apply(entity.position(), entity);
        }
        
        public Vec3 apply(final CommandSourceStack source) {
            final Entity entity = source.getEntity();
            return (entity == null) ? source.getPosition() : this.transform.apply(source.getPosition(), entity);
        }
        
        static {
            BY_NAME = Util.make((Map<String, Anchor>)Maps.newHashMap(), map -> {
                values();
                final Anchor[] array;
                int i = 0;
                for (int length = array.length; i < length; ++i) {
                    final Anchor anchor = array[i];
                    map.put(anchor.name, anchor);
                }
            });
        }
    }
}
