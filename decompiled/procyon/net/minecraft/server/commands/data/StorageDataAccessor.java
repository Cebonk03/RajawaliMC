// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands.data;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.SharedSuggestionProvider;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.ArgumentBuilder;
import net.minecraft.commands.arguments.IdentifierArgument;
import java.util.Locale;
import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.CompoundTag;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.CommandStorage;
import java.util.function.Function;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.suggestion.SuggestionProvider;

public class StorageDataAccessor implements DataAccessor
{
    static final SuggestionProvider<CommandSourceStack> SUGGEST_STORAGE;
    public static final Function<String, DataCommands.DataProvider> PROVIDER;
    private final CommandStorage storage;
    private final Identifier id;
    
    static CommandStorage getGlobalTags(final CommandContext<CommandSourceStack> context) {
        return context.getSource().getServer().getCommandStorage();
    }
    
    StorageDataAccessor(final CommandStorage storage, final Identifier id) {
        this.storage = storage;
        this.id = id;
    }
    
    @Override
    public void setData(final CompoundTag other) {
        this.storage.set(this.id, other);
    }
    
    @Override
    public CompoundTag getData() {
        return this.storage.get(this.id);
    }
    
    @Override
    public Component getModifiedSuccess() {
        return Component.translatable("commands.data.storage.modified", Component.translationArg(this.id));
    }
    
    @Override
    public Component getPrintSuccess(final Tag tag) {
        return Component.translatable("commands.data.storage.query", Component.translationArg(this.id), NbtUtils.toPrettyComponent(tag));
    }
    
    @Override
    public Component getPrintSuccess(final NbtPathArgument.NbtPath path, final double scale, final int value) {
        return Component.translatable("commands.data.storage.get", path.asString(), Component.translationArg(this.id), String.format(Locale.ROOT, "%.2f", scale), value);
    }
    
    static {
        SUGGEST_STORAGE = ((context, builder) -> SharedSuggestionProvider.suggestResource(getGlobalTags(context).keys(), builder));
        PROVIDER = (argumentName -> new DataCommands.DataProvider() {
            final /* synthetic */ String val$argumentName;
            
            @Override
            public DataAccessor access(final CommandContext<CommandSourceStack> context) {
                return new StorageDataAccessor(StorageDataAccessor.getGlobalTags(context), IdentifierArgument.getId(context, argumentName));
            }
            
            @Override
            public ArgumentBuilder<CommandSourceStack, ?> wrap(final ArgumentBuilder<CommandSourceStack, ?> builder, final Function<ArgumentBuilder<CommandSourceStack, ?>, ArgumentBuilder<CommandSourceStack, ?>> action) {
                return (ArgumentBuilder<CommandSourceStack, ?>)builder.then(Commands.literal("storage").then((ArgumentBuilder<CommandSourceStack, ?>)action.apply(Commands.argument(argumentName, (ArgumentType<Object>)IdentifierArgument.id()).suggests(StorageDataAccessor.SUGGEST_STORAGE))));
            }
        });
    }
}
