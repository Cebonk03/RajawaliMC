// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments;

import java.util.Arrays;
import com.mojang.brigadier.Message;
import net.minecraft.network.chat.Component;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.regex.Matcher;
import com.mojang.brigadier.ImmutableStringReader;
import com.mojang.brigadier.StringReader;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.context.CommandContext;
import java.util.regex.Pattern;
import java.util.Collection;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.UUID;
import com.mojang.brigadier.arguments.ArgumentType;

public class UuidArgument implements ArgumentType<UUID>
{
    public static final SimpleCommandExceptionType ERROR_INVALID_UUID;
    private static final Collection<String> EXAMPLES;
    private static final Pattern ALLOWED_CHARACTERS;
    
    public static UUID getUuid(final CommandContext<CommandSourceStack> context, final String name) {
        return context.getArgument(name, UUID.class);
    }
    
    public static UuidArgument uuid() {
        return new UuidArgument();
    }
    
    @Override
    public UUID parse(final StringReader reader) throws CommandSyntaxException {
        final String remaining = reader.getRemaining();
        final Matcher matcher = UuidArgument.ALLOWED_CHARACTERS.matcher(remaining);
        if (matcher.find()) {
            final String string = matcher.group(1);
            try {
                final UUID uuid = UUID.fromString(string);
                reader.setCursor(reader.getCursor() + string.length());
                return uuid;
            }
            catch (final IllegalArgumentException ex) {}
        }
        throw UuidArgument.ERROR_INVALID_UUID.createWithContext(reader);
    }
    
    @Override
    public Collection<String> getExamples() {
        return UuidArgument.EXAMPLES;
    }
    
    static {
        ERROR_INVALID_UUID = new SimpleCommandExceptionType(Component.translatable("argument.uuid.invalid"));
        EXAMPLES = Arrays.asList("dd12be42-52a9-4a91-a8a1-11c01849e498");
        ALLOWED_CHARACTERS = Pattern.compile("^([-A-Fa-f0-9]+)");
    }
}
