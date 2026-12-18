// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments;

import net.minecraft.nbt.NbtOps;
import java.util.Arrays;
import net.minecraft.network.chat.Component;
import com.mojang.brigadier.Message;
import net.minecraft.commands.SharedSuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.serialization.DataResult;
import net.minecraft.resources.RegistryOps;
import java.util.function.Function;
import java.util.Objects;
import com.mojang.serialization.DynamicOps;
import com.mojang.brigadier.ImmutableStringReader;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.StringReader;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.nbt.TagParser;
import net.minecraft.core.HolderLookup;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import java.util.Collection;
import net.minecraft.core.particles.ParticleOptions;
import com.mojang.brigadier.arguments.ArgumentType;

public class ParticleArgument implements ArgumentType<ParticleOptions>
{
    private static final Collection<String> EXAMPLES;
    public static final DynamicCommandExceptionType ERROR_UNKNOWN_PARTICLE;
    public static final DynamicCommandExceptionType ERROR_INVALID_OPTIONS;
    private final HolderLookup.Provider registries;
    private static final TagParser<?> VALUE_PARSER;
    
    public ParticleArgument(final CommandBuildContext buildContext) {
        this.registries = buildContext;
    }
    
    public static ParticleArgument particle(final CommandBuildContext buildContext) {
        return new ParticleArgument(buildContext);
    }
    
    public static ParticleOptions getParticle(final CommandContext<CommandSourceStack> context, final String name) {
        return context.getArgument(name, ParticleOptions.class);
    }
    
    @Override
    public ParticleOptions parse(final StringReader reader) throws CommandSyntaxException {
        return readParticle(reader, this.registries);
    }
    
    @Override
    public Collection<String> getExamples() {
        return ParticleArgument.EXAMPLES;
    }
    
    public static ParticleOptions readParticle(final StringReader reader, final HolderLookup.Provider registries) throws CommandSyntaxException {
        final ParticleType<?> particleType = readParticleType(reader, (HolderLookup<ParticleType<?>>)registries.lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.PARTICLE_TYPE));
        return readParticle(ParticleArgument.VALUE_PARSER, reader, particleType, registries);
    }
    
    private static ParticleType<?> readParticleType(final StringReader reader, final HolderLookup<ParticleType<?>> particleTypeLookup) throws CommandSyntaxException {
        final Identifier identifier = Identifier.read(reader);
        final ResourceKey<ParticleType<?>> resourceKey = ResourceKey.create((ResourceKey<? extends Registry<ParticleType<?>>>)Registries.PARTICLE_TYPE, identifier);
        return particleTypeLookup.get(resourceKey).orElseThrow(() -> ParticleArgument.ERROR_UNKNOWN_PARTICLE.createWithContext(reader, identifier)).value();
    }
    
    private static <T extends ParticleOptions, O> T readParticle(final TagParser<O> parser, final StringReader reader, final ParticleType<T> particleType, final HolderLookup.Provider registries) throws CommandSyntaxException {
        final RegistryOps<O> registryOps = registries.createSerializationContext(parser.getOps());
        O object;
        if (reader.canRead() && reader.peek() == '{') {
            object = parser.parseAsArgument(reader);
        }
        else {
            object = registryOps.emptyMap();
        }
        final DataResult<Object> parse = particleType.codec().codec().parse(registryOps, object);
        final DynamicCommandExceptionType error_INVALID_OPTIONS = ParticleArgument.ERROR_INVALID_OPTIONS;
        Objects.requireNonNull(error_INVALID_OPTIONS);
        return parse.getOrThrow((Function<String, CommandSyntaxException>)error_INVALID_OPTIONS::create);
    }
    
    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(final CommandContext<S> context, final SuggestionsBuilder builder) {
        final HolderLookup.RegistryLookup<ParticleType<?>> registryLookup = this.registries.lookupOrThrow((ResourceKey<? extends Registry<? extends ParticleType<?>>>)Registries.PARTICLE_TYPE);
        return SharedSuggestionProvider.suggestResource(registryLookup.listElementIds().map((Function<? super ResourceKey<Object>, ? extends Identifier>)ResourceKey::identifier), builder);
    }
    
    static {
        EXAMPLES = Arrays.asList("foo", "foo:bar", "particle{foo:bar}");
        ERROR_UNKNOWN_PARTICLE = new DynamicCommandExceptionType(particle -> Component.translatableEscape("particle.notFound", particle));
        ERROR_INVALID_OPTIONS = new DynamicCommandExceptionType(object -> Component.translatableEscape("particle.invalidOptions", object));
        VALUE_PARSER = TagParser.create((DynamicOps<?>)NbtOps.INSTANCE);
    }
}
