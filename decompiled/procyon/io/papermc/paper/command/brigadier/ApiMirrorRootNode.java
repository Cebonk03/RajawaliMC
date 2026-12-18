// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.command.brigadier;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.RedirectModifier;
import java.util.function.Predicate;
import com.mojang.brigadier.Command;
import io.papermc.paper.command.brigadier.argument.WrappedArgumentCommandNode;
import com.google.common.base.Function;
import com.google.common.collect.Collections2;
import java.util.Collection;
import org.jetbrains.annotations.Nullable;
import java.util.Iterator;
import java.lang.reflect.Method;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.Objects;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.context.CommandContext;
import io.papermc.paper.command.brigadier.argument.CustomArgumentType;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import org.jetbrains.annotations.NotNull;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.synchronization.ArgumentTypeInfos;
import io.papermc.paper.command.brigadier.argument.VanillaArgumentProviderImpl;
import com.mojang.brigadier.arguments.ArgumentType;
import java.util.Set;
import com.mojang.brigadier.tree.RootCommandNode;

public abstract class ApiMirrorRootNode extends RootCommandNode<CommandSourceStack>
{
    private static final Set<Class<? extends ArgumentType<?>>> ARGUMENT_WHITELIST;
    
    public static void validatePrimitiveType(final ArgumentType<?> type) {
        if (!ApiMirrorRootNode.ARGUMENT_WHITELIST.contains(type.getClass())) {
            if (type instanceof final VanillaArgumentProviderImpl.NativeWrapperArgumentType nativeWrapperArgumentType2) {
                final VanillaArgumentProviderImpl.NativeWrapperArgumentType<?, ?> nativeWrapperArgumentType = nativeWrapperArgumentType2;
                if (ArgumentTypeInfos.isClassRecognized(nativeWrapperArgumentType.nativeNmsArgumentType().getClass())) {
                    return;
                }
            }
            throw new IllegalArgumentException("Custom argument type was passed, this was not a recognized type to send to the client! You must only pass vanilla arguments or primitive brig args in the wrapper!");
        }
        if (!ArgumentTypeInfos.isClassRecognized(type.getClass())) {
            throw new IllegalArgumentException("This whitelisted primitive argument type is not recognized by the server!");
        }
    }
    
    public abstract CommandDispatcher<net.minecraft.commands.CommandSourceStack> getDispatcher();
    
    @NotNull
    private CommandNode<CommandSourceStack> unwrapNode(final CommandNode<CommandSourceStack> maybeWrappedNode) {
        if (maybeWrappedNode instanceof final ShadowBrigNode shadowBrigNode) {
            return (CommandNode<CommandSourceStack>)shadowBrigNode.getHandle();
        }
        if (maybeWrappedNode.unwrappedCached != null) {
            return maybeWrappedNode.unwrappedCached;
        }
        return this.convertFromPureBrigNode(maybeWrappedNode);
    }
    
    @NotNull
    private CommandNode<CommandSourceStack> convertFromPureBrigNode(final CommandNode<CommandSourceStack> pureNode) {
        CommandNode<CommandSourceStack> converted;
        if (pureNode instanceof final LiteralCommandNode literalCommandNode) {
            final LiteralCommandNode<CommandSourceStack> node = literalCommandNode;
            converted = this.simpleUnwrap(node);
        }
        else if (pureNode instanceof final ArgumentCommandNode argumentCommandNode) {
            final ArgumentCommandNode<CommandSourceStack, ?> pureArgumentNode = argumentCommandNode;
            final ArgumentType<?> pureArgumentType = pureArgumentNode.getType();
            if (pureArgumentType instanceof final CustomArgumentType customArgumentType2) {
                final CustomArgumentType<?, ?> customArgumentType = customArgumentType2;
                SuggestionProvider<?> suggestionProvider;
                try {
                    final Method listSuggestions = customArgumentType.getClass().getMethod("listSuggestions", CommandContext.class, SuggestionsBuilder.class);
                    if (listSuggestions.getDeclaringClass() != CustomArgumentType.class) {
                        final CustomArgumentType<?, ?> obj = customArgumentType;
                        Objects.requireNonNull(obj);
                        suggestionProvider = obj::listSuggestions;
                    }
                    else {
                        suggestionProvider = null;
                    }
                }
                catch (final NoSuchMethodException ex) {
                    throw new IllegalStateException("Could not determine if the custom argument type " + String.valueOf(customArgumentType) + " overrides listSuggestions", (Throwable)ex);
                }
                converted = this.unwrapArgumentWrapper(pureArgumentNode, customArgumentType, customArgumentType.getNativeType(), suggestionProvider);
            }
            else if (pureArgumentType instanceof final VanillaArgumentProviderImpl.NativeWrapperArgumentType nativeWrapperArgumentType2) {
                final VanillaArgumentProviderImpl.NativeWrapperArgumentType<?, ?> nativeWrapperArgumentType = nativeWrapperArgumentType2;
                converted = this.unwrapArgumentWrapper(pureArgumentNode, nativeWrapperArgumentType, nativeWrapperArgumentType, null);
            }
            else {
                if (!ArgumentTypeInfos.isClassRecognized(pureArgumentType.getClass())) {
                    throw new IllegalArgumentException("Custom unknown argument type was passed, should be wrapped inside an CustomArgumentType.");
                }
                converted = this.simpleUnwrap((CommandNode<CommandSourceStack>)pureArgumentNode);
            }
        }
        else {
            if (pureNode == this) {
                return (CommandNode<CommandSourceStack>)this.getDispatcher().getRoot();
            }
            throw new IllegalArgumentException("Unknown command node passed. Don't know how to unwrap this.");
        }
        converted.wrappedCached = pureNode;
        pureNode.unwrappedCached = converted;
        for (final CommandNode<CommandSourceStack> child : pureNode.getChildren()) {
            converted.addChild(this.unwrapNode(child));
        }
        return converted;
    }
    
    @Nullable
    private CommandNode<CommandSourceStack> wrapNode(@Nullable final CommandNode<net.minecraft.commands.CommandSourceStack> unwrapped) {
        if (unwrapped == null) {
            return null;
        }
        if (unwrapped.wrappedCached != null) {
            return unwrapped.wrappedCached;
        }
        final CommandNode<CommandSourceStack> shadow = new ShadowBrigNode(unwrapped);
        return unwrapped.wrappedCached = shadow;
    }
    
    @Override
    public void addChild(final CommandNode<CommandSourceStack> node) {
        final CommandNode convertedNode = this.unwrapNode(node);
        this.getDispatcher().getRoot().addChild(convertedNode);
    }
    
    @Override
    public Collection<CommandNode<CommandSourceStack>> getChildren() {
        return (Collection<CommandNode<CommandSourceStack>>)Collections2.transform(this.getDispatcher().getRoot().getChildren(), this::wrapNode);
    }
    
    @Override
    public CommandNode<CommandSourceStack> getChild(final String name) {
        return this.wrapNode(this.getDispatcher().getRoot().getChild(name));
    }
    
    @Override
    public void removeCommand(final String name) {
        this.getDispatcher().getRoot().removeCommand(name);
    }
    
    @Override
    public void clearAll() {
        this.getDispatcher().getRoot().clearAll();
    }
    
    private CommandNode<CommandSourceStack> unwrapArgumentWrapper(final ArgumentCommandNode pureNode, final ArgumentType pureArgumentType, final ArgumentType possiblyWrappedNativeArgumentType, @Nullable final SuggestionProvider argumentTypeSuggestionProvider) {
        validatePrimitiveType(possiblyWrappedNativeArgumentType);
        final CommandNode redirectNode = (pureNode.getRedirect() == null) ? null : this.unwrapNode(pureNode.getRedirect());
        final SuggestionProvider suggestionProvider = (pureNode.getCustomSuggestions() != null) ? pureNode.getCustomSuggestions() : argumentTypeSuggestionProvider;
        ArgumentType<?> nativeNmsArgumentType;
        if (possiblyWrappedNativeArgumentType instanceof VanillaArgumentProviderImpl.NativeWrapperArgumentType) {
            final VanillaArgumentProviderImpl.NativeWrapperArgumentType<?, ?> nativeWrapperArgumentType = (VanillaArgumentProviderImpl.NativeWrapperArgumentType<?, ?>)possiblyWrappedNativeArgumentType;
            nativeNmsArgumentType = nativeWrapperArgumentType.nativeNmsArgumentType();
        }
        else {
            nativeNmsArgumentType = possiblyWrappedNativeArgumentType;
        }
        final ArgumentType nativeArgumentType = nativeNmsArgumentType;
        return (CommandNode<CommandSourceStack>)new WrappedArgumentCommandNode(pureNode.getName(), pureArgumentType, nativeArgumentType, pureNode.getCommand(), pureNode.getRequirement(), redirectNode, pureNode.getRedirectModifier(), pureNode.isFork(), suggestionProvider);
    }
    
    private CommandNode<CommandSourceStack> simpleUnwrap(final CommandNode<CommandSourceStack> node) {
        return ((ArgumentBuilder<CommandSourceStack, T>)node.createBuilder().forward((node.getRedirect() == null) ? null : this.unwrapNode(node.getRedirect()), node.getRedirectModifier(), node.isFork())).build();
    }
    
    static {
        ARGUMENT_WHITELIST = Set.of(BoolArgumentType.class, (Class<BoolArgumentType>)DoubleArgumentType.class, (Class<BoolArgumentType>)FloatArgumentType.class, (Class<BoolArgumentType>)IntegerArgumentType.class, (Class<BoolArgumentType>)LongArgumentType.class, (Class<BoolArgumentType>)StringArgumentType.class);
    }
}
