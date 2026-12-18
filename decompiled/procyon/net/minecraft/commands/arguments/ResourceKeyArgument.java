// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments;

import net.minecraft.commands.CommandBuildContext;
import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import java.util.Arrays;
import net.minecraft.network.chat.Component;
import com.mojang.brigadier.Message;
import net.minecraft.commands.SharedSuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.resources.Identifier;
import com.mojang.brigadier.StringReader;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.core.Holder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Optional;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.core.Registry;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import java.util.Collection;
import net.minecraft.resources.ResourceKey;
import com.mojang.brigadier.arguments.ArgumentType;

public class ResourceKeyArgument<T> implements ArgumentType<ResourceKey<T>>
{
    private static final Collection<String> EXAMPLES;
    private static final DynamicCommandExceptionType ERROR_INVALID_FEATURE;
    private static final DynamicCommandExceptionType ERROR_INVALID_STRUCTURE;
    private static final DynamicCommandExceptionType ERROR_INVALID_TEMPLATE_POOL;
    private static final DynamicCommandExceptionType ERROR_INVALID_RECIPE;
    private static final DynamicCommandExceptionType ERROR_INVALID_ADVANCEMENT;
    final ResourceKey<? extends Registry<T>> registryKey;
    
    public ResourceKeyArgument(final ResourceKey<? extends Registry<T>> registryKey) {
        this.registryKey = registryKey;
    }
    
    public static <T> ResourceKeyArgument<T> key(final ResourceKey<? extends Registry<T>> registryKey) {
        return new ResourceKeyArgument<T>(registryKey);
    }
    
    public static <T> ResourceKey<T> getRegistryKey(final CommandContext<CommandSourceStack> context, final String argument, final ResourceKey<Registry<T>> registryKey, final DynamicCommandExceptionType exception) throws CommandSyntaxException {
        final ResourceKey<?> resourceKey = context.getArgument(argument, ResourceKey.class);
        final Optional<ResourceKey<T>> optional = resourceKey.cast((ResourceKey<? extends Registry<T>>)registryKey);
        return optional.orElseThrow(() -> exception.create(resourceKey.identifier()));
    }
    
    private static <T> Registry<T> getRegistry(final CommandContext<CommandSourceStack> context, final ResourceKey<? extends Registry<T>> registryKey) {
        return context.getSource().getServer().registryAccess().lookupOrThrow((ResourceKey<? extends Registry<? extends T>>)registryKey);
    }
    
    private static <T> Holder.Reference<T> resolveKey(final CommandContext<CommandSourceStack> context, final String argument, final ResourceKey<Registry<T>> registryKey, final DynamicCommandExceptionType exception) throws CommandSyntaxException {
        final ResourceKey<T> registryKey2 = getRegistryKey(context, argument, registryKey, exception);
        return (Holder.Reference)getRegistry(context, (ResourceKey<? extends Registry<Object>>)registryKey).get((ResourceKey<Object>)registryKey2).orElseThrow(() -> exception.create(registryKey1.identifier()));
    }
    
    public static Holder.Reference<ConfiguredFeature<?, ?>> getConfiguredFeature(final CommandContext<CommandSourceStack> context, final String argument) throws CommandSyntaxException {
        return resolveKey(context, argument, Registries.CONFIGURED_FEATURE, ResourceKeyArgument.ERROR_INVALID_FEATURE);
    }
    
    public static Holder.Reference<Structure> getStructure(final CommandContext<CommandSourceStack> context, final String argument) throws CommandSyntaxException {
        return resolveKey(context, argument, Registries.STRUCTURE, ResourceKeyArgument.ERROR_INVALID_STRUCTURE);
    }
    
    public static Holder.Reference<StructureTemplatePool> getStructureTemplatePool(final CommandContext<CommandSourceStack> context, final String argument) throws CommandSyntaxException {
        return resolveKey(context, argument, Registries.TEMPLATE_POOL, ResourceKeyArgument.ERROR_INVALID_TEMPLATE_POOL);
    }
    
    public static RecipeHolder<?> getRecipe(final CommandContext<CommandSourceStack> context, final String argument) throws CommandSyntaxException {
        final RecipeManager recipeManager = context.getSource().getServer().getRecipeManager();
        final ResourceKey<Recipe<?>> registryKey = getRegistryKey(context, argument, Registries.RECIPE, ResourceKeyArgument.ERROR_INVALID_RECIPE);
        return recipeManager.byKey(registryKey).orElseThrow(() -> ResourceKeyArgument.ERROR_INVALID_RECIPE.create(registryKey.identifier()));
    }
    
    public static AdvancementHolder getAdvancement(final CommandContext<CommandSourceStack> context, final String argument) throws CommandSyntaxException {
        final ResourceKey<Advancement> registryKey = getRegistryKey(context, argument, Registries.ADVANCEMENT, ResourceKeyArgument.ERROR_INVALID_ADVANCEMENT);
        final AdvancementHolder advancementHolder = context.getSource().getServer().getAdvancements().get(registryKey.identifier());
        if (advancementHolder == null) {
            throw ResourceKeyArgument.ERROR_INVALID_ADVANCEMENT.create(registryKey.identifier());
        }
        return advancementHolder;
    }
    
    @Override
    public ResourceKey<T> parse(final StringReader reader) throws CommandSyntaxException {
        final Identifier identifier = Identifier.read(reader);
        return ResourceKey.create(this.registryKey, identifier);
    }
    
    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(final CommandContext<S> context, final SuggestionsBuilder builder) {
        return SharedSuggestionProvider.listSuggestions(context, builder, this.registryKey, SharedSuggestionProvider.ElementSuggestionType.ELEMENTS);
    }
    
    @Override
    public Collection<String> getExamples() {
        return ResourceKeyArgument.EXAMPLES;
    }
    
    static {
        EXAMPLES = Arrays.asList("foo", "foo:bar", "012");
        ERROR_INVALID_FEATURE = new DynamicCommandExceptionType(featureType -> Component.translatableEscape("commands.place.feature.invalid", featureType));
        ERROR_INVALID_STRUCTURE = new DynamicCommandExceptionType(structureType -> Component.translatableEscape("commands.place.structure.invalid", structureType));
        ERROR_INVALID_TEMPLATE_POOL = new DynamicCommandExceptionType(templatePoolType -> Component.translatableEscape("commands.place.jigsaw.invalid", templatePoolType));
        ERROR_INVALID_RECIPE = new DynamicCommandExceptionType(recipe -> Component.translatableEscape("recipe.notFound", recipe));
        ERROR_INVALID_ADVANCEMENT = new DynamicCommandExceptionType(advancement -> Component.translatableEscape("advancement.advancementNotFound", advancement));
    }
    
    public static class Info<T> implements ArgumentTypeInfo<ResourceKeyArgument<T>, Template>
    {
        @Override
        public void serializeToNetwork(final Template template, final FriendlyByteBuf buffer) {
            buffer.writeResourceKey(template.registryKey);
        }
        
        @Override
        public Template deserializeFromNetwork(final FriendlyByteBuf buffer) {
            return new Template((ResourceKey<? extends Registry<T>>)buffer.readRegistryKey());
        }
        
        @Override
        public void serializeToJson(final Template template, final JsonObject json) {
            json.addProperty("registry", template.registryKey.identifier().toString());
        }
        
        @Override
        public Template unpack(final ResourceKeyArgument<T> argument) {
            return new Template(argument.registryKey);
        }
        
        public final class Template implements ArgumentTypeInfo.Template<ResourceKeyArgument<T>>
        {
            final ResourceKey<? extends Registry<T>> registryKey;
            
            Template(final ResourceKey<? extends Registry<T>> registryKey) {
                this.registryKey = registryKey;
            }
            
            @Override
            public ResourceKeyArgument<T> instantiate(final CommandBuildContext context) {
                return new ResourceKeyArgument<T>(this.registryKey);
            }
            
            @Override
            public ArgumentTypeInfo<ResourceKeyArgument<T>, ?> type() {
                return Info.this;
            }
        }
    }
}
