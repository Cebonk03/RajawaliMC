// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments;

import net.minecraft.commands.arguments.selector.EntitySelector;
import java.util.List;
import com.google.common.collect.Lists;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.permissions.Permissions;
import java.util.Arrays;
import com.mojang.brigadier.Message;
import net.minecraft.commands.arguments.selector.EntitySelectorParser;
import com.mojang.brigadier.StringReader;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.ChatDecorator;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.FilteredText;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.CommandSigningContext;
import net.minecraft.network.chat.PlayerChatMessage;
import java.util.function.Consumer;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.network.chat.Component;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import java.util.Collection;

public class MessageArgument implements SignedArgument<Message>
{
    private static final Collection<String> EXAMPLES;
    static final Dynamic2CommandExceptionType TOO_LONG;
    
    public static MessageArgument message() {
        return new MessageArgument();
    }
    
    public static Component getMessage(final CommandContext<CommandSourceStack> context, final String name) throws CommandSyntaxException {
        final Message message = context.getArgument(name, Message.class);
        return message.resolveComponent(context.getSource());
    }
    
    public static void resolveChatMessage(final CommandContext<CommandSourceStack> context, final String key, final Consumer<PlayerChatMessage> callback) throws CommandSyntaxException {
        final Message message = context.getArgument(key, Message.class);
        resolveChatMessage(message, context, key, callback);
    }
    
    public static void resolveChatMessage(final Message message, final CommandContext<CommandSourceStack> context, final String key, final Consumer<PlayerChatMessage> callback) throws CommandSyntaxException {
        final CommandSourceStack commandSourceStack = context.getSource();
        final Component component = message.resolveComponent(commandSourceStack);
        final CommandSigningContext signingContext = commandSourceStack.getSigningContext();
        final PlayerChatMessage argument = signingContext.getArgument(key);
        if (argument != null) {
            resolveSignedMessage(callback, commandSourceStack, argument.withUnsignedContent(component));
        }
        else {
            resolveDisguisedMessage(callback, commandSourceStack, PlayerChatMessage.system(message.text).withUnsignedContent(component));
        }
    }
    
    private static void resolveSignedMessage(final Consumer<PlayerChatMessage> callback, final CommandSourceStack source, final PlayerChatMessage message) {
        final MinecraftServer server = source.getServer();
        final CompletableFuture<FilteredText> completableFuture = filterPlainText(source, message);
        final CompletableFuture<Component> componentFuture = server.getChatDecorator().decorate(source.getPlayer(), source, message.decoratedContent());
        source.getChatMessageChainer().append(CompletableFuture.allOf(completableFuture, componentFuture), filtered -> {
            final PlayerChatMessage playerChatMessage = message.withUnsignedContent(componentFuture.join()).filter(completableFuture.join().mask());
            callback.accept(playerChatMessage);
        });
    }
    
    private static void resolveDisguisedMessage(final Consumer<PlayerChatMessage> callback, final CommandSourceStack source, final PlayerChatMessage message) {
        final ChatDecorator chatDecorator = source.getServer().getChatDecorator();
        final CompletableFuture<Component> componentFuture = chatDecorator.decorate(source.getPlayer(), source, message.decoratedContent());
        source.getChatMessageChainer().append(componentFuture, result -> callback.accept(message.withUnsignedContent(result)));
    }
    
    private static CompletableFuture<FilteredText> filterPlainText(final CommandSourceStack source, final PlayerChatMessage message) {
        final ServerPlayer player = source.getPlayer();
        return (player != null && message.hasSignatureFrom(player.getUUID())) ? player.getTextFilter().processStreamMessage(message.signedContent()) : CompletableFuture.completedFuture(FilteredText.passThrough(message.signedContent()));
    }
    
    @Override
    public Message parse(final StringReader reader) throws CommandSyntaxException {
        return Message.parseText(reader, true);
    }
    
    @Override
    public <S> Message parse(final StringReader stringReader, final S object) throws CommandSyntaxException {
        return Message.parseText(stringReader, EntitySelectorParser.allowSelectors(object));
    }
    
    @Override
    public Collection<String> getExamples() {
        return MessageArgument.EXAMPLES;
    }
    
    static {
        EXAMPLES = Arrays.asList("Hello world!", "foo", "@e", "Hello @p :)");
        TOO_LONG = new Dynamic2CommandExceptionType((object, object1) -> Component.translatableEscape("argument.message.too_long", object, object1));
    }
    
    record Message(String text, Part[] parts) {
        Component resolveComponent(final CommandSourceStack source) throws CommandSyntaxException {
            return this.toComponent(source, source.permissions().hasPermission(Permissions.COMMANDS_ENTITY_SELECTORS));
        }
        
        public Component toComponent(final CommandSourceStack source, final boolean allowSelectors) throws CommandSyntaxException {
            if (this.parts.length != 0 && allowSelectors) {
                final MutableComponent mutableComponent = Component.literal(this.text.substring(0, this.parts[0].start()));
                int start = this.parts[0].start();
                for (final Part part : this.parts) {
                    final Component component = part.toComponent(source);
                    if (start < part.start()) {
                        mutableComponent.append(this.text.substring(start, part.start()));
                    }
                    mutableComponent.append(component);
                    start = part.end();
                }
                if (start < this.text.length()) {
                    mutableComponent.append(this.text.substring(start));
                }
                return mutableComponent;
            }
            return Component.literal(this.text);
        }
        
        public static Message parseText(final StringReader reader, final boolean allowSelectors) throws CommandSyntaxException {
            if (reader.getRemainingLength() > 256) {
                throw MessageArgument.TOO_LONG.create(reader.getRemainingLength(), 256);
            }
            final String remaining = reader.getRemaining();
            if (!allowSelectors) {
                reader.setCursor(reader.getTotalLength());
                return new Message(remaining, new Part[0]);
            }
            final List<Part> list = (List<Part>)Lists.newArrayList();
            final int cursor = reader.getCursor();
            while (reader.canRead()) {
                Label_0173: {
                    if (reader.peek() == '@') {
                        final int cursor2 = reader.getCursor();
                        EntitySelector entitySelector = null;
                        Label_0180: {
                            try {
                                final EntitySelectorParser entitySelectorParser = new EntitySelectorParser(reader, true);
                                entitySelector = entitySelectorParser.parse();
                                break Label_0180;
                            }
                            catch (final CommandSyntaxException var8) {
                                if (var8.getType() != EntitySelectorParser.ERROR_MISSING_SELECTOR_TYPE && var8.getType() != EntitySelectorParser.ERROR_UNKNOWN_SELECTOR_TYPE) {
                                    throw var8;
                                }
                                reader.setCursor(cursor2 + 1);
                                continue;
                            }
                            break Label_0173;
                        }
                        list.add(new Part(cursor2 - cursor, reader.getCursor() - cursor, entitySelector));
                        continue;
                    }
                }
                reader.skip();
            }
            return new Message(remaining, list.toArray(new Part[0]));
        }
    }
    
    record Part(int start, int end, EntitySelector selector) {
        public Component toComponent(final CommandSourceStack source) throws CommandSyntaxException {
            return EntitySelector.joinNames(this.selector.findEntities(source));
        }
    }
}
