package io.papermc.paper.command.brigadier;

import com.google.common.collect.Collections2;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.mojang.brigadier.tree.RootCommandNode;
import io.papermc.paper.command.brigadier.argument.CustomArgumentType;
import io.papermc.paper.command.brigadier.argument.VanillaArgumentProviderImpl;
import io.papermc.paper.command.brigadier.argument.WrappedArgumentCommandNode;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.Set;
import net.minecraft.commands.synchronization.ArgumentTypeInfos;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class ApiMirrorRootNode extends RootCommandNode<CommandSourceStack> {
   private static final Set<Class<? extends ArgumentType<?>>> ARGUMENT_WHITELIST = Set.of(
      BoolArgumentType.class, DoubleArgumentType.class, FloatArgumentType.class, IntegerArgumentType.class, LongArgumentType.class, StringArgumentType.class
   );

   public static void validatePrimitiveType(ArgumentType<?> type) {
      if (ARGUMENT_WHITELIST.contains(type.getClass())) {
         if (!ArgumentTypeInfos.isClassRecognized(type.getClass())) {
            throw new IllegalArgumentException("This whitelisted primitive argument type is not recognized by the server!");
         }
      } else if (!(type instanceof VanillaArgumentProviderImpl.NativeWrapperArgumentType<?, ?> nativeWrapperArgumentType)
         || !ArgumentTypeInfos.isClassRecognized(nativeWrapperArgumentType.nativeNmsArgumentType().getClass())) {
         throw new IllegalArgumentException(
            "Custom argument type was passed, this was not a recognized type to send to the client! You must only pass vanilla arguments or primitive brig args in the wrapper!"
         );
      }
   }

   public abstract CommandDispatcher<net.minecraft.commands.CommandSourceStack> getDispatcher();

   @NotNull
   private CommandNode<CommandSourceStack> unwrapNode(CommandNode<CommandSourceStack> maybeWrappedNode) {
      if (maybeWrappedNode instanceof ShadowBrigNode shadowBrigNode) {
         return shadowBrigNode.getHandle();
      } else {
         return maybeWrappedNode.unwrappedCached != null ? maybeWrappedNode.unwrappedCached : this.convertFromPureBrigNode(maybeWrappedNode);
      }
   }

   @NotNull
   private CommandNode<CommandSourceStack> convertFromPureBrigNode(CommandNode<CommandSourceStack> pureNode) {
      CommandNode<CommandSourceStack> converted;
      if (pureNode instanceof LiteralCommandNode<CommandSourceStack> node) {
         converted = this.simpleUnwrap(node);
      } else {
         if (!(pureNode instanceof ArgumentCommandNode<CommandSourceStack, ?> pureArgumentNode)) {
            if (pureNode == this) {
               return this.getDispatcher().getRoot();
            }

            throw new IllegalArgumentException("Unknown command node passed. Don't know how to unwrap this.");
         }

         ArgumentType<?> pureArgumentType = pureArgumentNode.getType();
         if (pureArgumentType instanceof CustomArgumentType<?, ?> customArgumentType) {
            SuggestionProvider<?> suggestionProvider;
            try {
               Method listSuggestions = customArgumentType.getClass().getMethod("listSuggestions", CommandContext.class, SuggestionsBuilder.class);
               if (listSuggestions.getDeclaringClass() != CustomArgumentType.class) {
                  suggestionProvider = customArgumentType::listSuggestions;
               } else {
                  suggestionProvider = null;
               }
            } catch (NoSuchMethodException ex) {
               throw new IllegalStateException("Could not determine if the custom argument type " + customArgumentType + " overrides listSuggestions", ex);
            }

            converted = this.unwrapArgumentWrapper(pureArgumentNode, customArgumentType, customArgumentType.getNativeType(), suggestionProvider);
         } else if (pureArgumentType instanceof VanillaArgumentProviderImpl.NativeWrapperArgumentType<?, ?> nativeWrapperArgumentType) {
            converted = this.unwrapArgumentWrapper(pureArgumentNode, nativeWrapperArgumentType, nativeWrapperArgumentType, null);
         } else {
            if (!ArgumentTypeInfos.isClassRecognized(pureArgumentType.getClass())) {
               throw new IllegalArgumentException("Custom unknown argument type was passed, should be wrapped inside an CustomArgumentType.");
            }

            converted = this.simpleUnwrap(pureArgumentNode);
         }
      }

      converted.wrappedCached = pureNode;
      pureNode.unwrappedCached = converted;

      for (CommandNode<CommandSourceStack> child : pureNode.getChildren()) {
         converted.addChild(this.unwrapNode(child));
      }

      return converted;
   }

   @Nullable
   private CommandNode<CommandSourceStack> wrapNode(@Nullable CommandNode<CommandSourceStack> unwrapped) {
      if (unwrapped == null) {
         return null;
      }

      if (unwrapped.wrappedCached != null) {
         return unwrapped.wrappedCached;
      }

      CommandNode<CommandSourceStack> shadow = new ShadowBrigNode(unwrapped);
      unwrapped.wrappedCached = shadow;
      return shadow;
   }

   @Override
   public void addChild(CommandNode<CommandSourceStack> node) {
      CommandNode convertedNode = this.unwrapNode(node);
      this.getDispatcher().getRoot().addChild(convertedNode);
   }

   @Override
   public Collection<CommandNode<CommandSourceStack>> getChildren() {
      return Collections2.transform(this.getDispatcher().getRoot().getChildren(), this::wrapNode);
   }

   @Override
   public CommandNode<CommandSourceStack> getChild(String name) {
      return this.wrapNode(this.getDispatcher().getRoot().getChild(name));
   }

   @Override
   public void removeCommand(String name) {
      this.getDispatcher().getRoot().removeCommand(name);
   }

   @Override
   public void clearAll() {
      this.getDispatcher().getRoot().clearAll();
   }

   private CommandNode<CommandSourceStack> unwrapArgumentWrapper(
      ArgumentCommandNode pureNode,
      ArgumentType pureArgumentType,
      ArgumentType possiblyWrappedNativeArgumentType,
      @Nullable SuggestionProvider argumentTypeSuggestionProvider
   ) {
      validatePrimitiveType(possiblyWrappedNativeArgumentType);
      CommandNode redirectNode = pureNode.getRedirect() == null ? null : this.unwrapNode(pureNode.getRedirect());
      SuggestionProvider suggestionProvider = pureNode.getCustomSuggestions() != null ? pureNode.getCustomSuggestions() : argumentTypeSuggestionProvider;
      ArgumentType nativeArgumentType = possiblyWrappedNativeArgumentType instanceof VanillaArgumentProviderImpl.NativeWrapperArgumentType<?, ?> nativeWrapperArgumentType
         ? nativeWrapperArgumentType.nativeNmsArgumentType()
         : possiblyWrappedNativeArgumentType;
      return new WrappedArgumentCommandNode(
         pureNode.getName(),
         pureArgumentType,
         nativeArgumentType,
         pureNode.getCommand(),
         pureNode.getRequirement(),
         redirectNode,
         pureNode.getRedirectModifier(),
         pureNode.isFork(),
         suggestionProvider
      );
   }

   private CommandNode<CommandSourceStack> simpleUnwrap(CommandNode<CommandSourceStack> node) {
      return node.createBuilder()
         .forward(node.getRedirect() == null ? null : this.unwrapNode(node.getRedirect()), node.getRedirectModifier(), node.isFork())
         .build();
   }
}
