// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments;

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
import com.mojang.brigadier.ImmutableStringReader;
import net.minecraft.resources.Identifier;
import com.mojang.brigadier.StringReader;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.ai.attributes.Attribute;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import com.mojang.brigadier.exceptions.Dynamic3CommandExceptionType;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import java.util.Collection;
import net.minecraft.core.Holder;
import com.mojang.brigadier.arguments.ArgumentType;

public class ResourceArgument<T> implements ArgumentType<Holder.Reference<T>>
{
    private static final Collection<String> EXAMPLES;
    private static final DynamicCommandExceptionType ERROR_NOT_SUMMONABLE_ENTITY;
    public static final Dynamic2CommandExceptionType ERROR_UNKNOWN_RESOURCE;
    public static final Dynamic3CommandExceptionType ERROR_INVALID_RESOURCE_TYPE;
    final ResourceKey<? extends Registry<T>> registryKey;
    private final HolderLookup<T> registryLookup;
    
    public ResourceArgument(final CommandBuildContext context, final ResourceKey<? extends Registry<T>> registryKey) {
        this.registryKey = registryKey;
        this.registryLookup = (HolderLookup<T>)context.lookupOrThrow((ResourceKey<? extends Registry<?>>)registryKey);
    }
    
    public static <T> ResourceArgument<T> resource(final CommandBuildContext context, final ResourceKey<? extends Registry<T>> registryKey) {
        return new ResourceArgument<T>(context, registryKey);
    }
    
    public static <T> Holder.Reference<T> getResource(final CommandContext<CommandSourceStack> context, final String argument, final ResourceKey<Registry<T>> registryKey) throws CommandSyntaxException {
        final Holder.Reference<T> reference = context.getArgument(argument, Holder.Reference.class);
        final ResourceKey<?> resourceKey = reference.key();
        if (resourceKey.isFor(registryKey)) {
            return reference;
        }
        throw ResourceArgument.ERROR_INVALID_RESOURCE_TYPE.create(resourceKey.identifier(), resourceKey.registry(), registryKey.identifier());
    }
    
    public static Holder.Reference<Attribute> getAttribute(final CommandContext<CommandSourceStack> context, final String argument) throws CommandSyntaxException {
        return getResource(context, argument, Registries.ATTRIBUTE);
    }
    
    public static Holder.Reference<ConfiguredFeature<?, ?>> getConfiguredFeature(final CommandContext<CommandSourceStack> context, final String argument) throws CommandSyntaxException {
        return getResource(context, argument, Registries.CONFIGURED_FEATURE);
    }
    
    public static Holder.Reference<Structure> getStructure(final CommandContext<CommandSourceStack> context, final String argument) throws CommandSyntaxException {
        return getResource(context, argument, Registries.STRUCTURE);
    }
    
    public static Holder.Reference<EntityType<?>> getEntityType(final CommandContext<CommandSourceStack> context, final String argument) throws CommandSyntaxException {
        return getResource(context, argument, Registries.ENTITY_TYPE);
    }
    
    public static Holder.Reference<EntityType<?>> getSummonableEntityType(final CommandContext<CommandSourceStack> context, final String argument) throws CommandSyntaxException {
        final Holder.Reference<EntityType<?>> resource = getResource(context, argument, Registries.ENTITY_TYPE);
        if (!resource.value().canSummon()) {
            throw ResourceArgument.ERROR_NOT_SUMMONABLE_ENTITY.create(resource.key().identifier().toString());
        }
        return resource;
    }
    
    public static Holder.Reference<MobEffect> getMobEffect(final CommandContext<CommandSourceStack> context, final String argument) throws CommandSyntaxException {
        return getResource(context, argument, Registries.MOB_EFFECT);
    }
    
    public static Holder.Reference<Enchantment> getEnchantment(final CommandContext<CommandSourceStack> context, final String argument) throws CommandSyntaxException {
        return getResource(context, argument, Registries.ENCHANTMENT);
    }
    
    @Override
    public Holder.Reference<T> parse(final StringReader builder) throws CommandSyntaxException {
        final Identifier identifier = Identifier.read(builder);
        final ResourceKey<T> resourceKey = ResourceKey.create(this.registryKey, identifier);
        return this.registryLookup.get(resourceKey).orElseThrow(() -> ResourceArgument.ERROR_UNKNOWN_RESOURCE.createWithContext(builder, identifier, this.registryKey.identifier()));
    }
    
    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(final CommandContext<S> context, final SuggestionsBuilder builder) {
        return SharedSuggestionProvider.listSuggestions(context, builder, this.registryKey, SharedSuggestionProvider.ElementSuggestionType.ELEMENTS);
    }
    
    @Override
    public Collection<String> getExamples() {
        return ResourceArgument.EXAMPLES;
    }
    
    static {
        EXAMPLES = Arrays.asList("foo", "foo:bar", "012");
        ERROR_NOT_SUMMONABLE_ENTITY = new DynamicCommandExceptionType(entityType -> Component.translatableEscape("entity.not_summonable", entityType));
        ERROR_UNKNOWN_RESOURCE = new Dynamic2CommandExceptionType((resourceName, resourceType) -> Component.translatableEscape("argument.resource.not_found", resourceName, resourceType));
        ERROR_INVALID_RESOURCE_TYPE = new Dynamic3CommandExceptionType((resourceName, actualResourceType, expectedResourceType) -> Component.translatableEscape("argument.resource.invalid_type", resourceName, actualResourceType, expectedResourceType));
    }
    
    public static class Info<T> implements ArgumentTypeInfo<ResourceArgument<T>, Template>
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
        public Template unpack(final ResourceArgument<T> argument) {
            return new Template(argument.registryKey);
        }
        
        public final class Template implements ArgumentTypeInfo.Template<ResourceArgument<T>>
        {
            final ResourceKey<? extends Registry<T>> registryKey;
            
            Template(final ResourceKey<? extends Registry<T>> registryKey) {
                this.registryKey = registryKey;
            }
            
            @Override
            public ResourceArgument<T> instantiate(final CommandBuildContext context) {
                return new ResourceArgument<T>(context, this.registryKey);
            }
            
            @Override
            public ArgumentTypeInfo<ResourceArgument<T>, ?> type() {
                return Info.this;
            }
        }
    }
}
