// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server;

import com.mojang.logging.LogUtils;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.concurrent.CompletionException;
import java.util.Iterator;
import net.minecraft.server.packs.resources.ResourceManager;
import io.papermc.paper.tag.TagEventConfig;
import java.util.function.Function;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.concurrent.CompletionStage;
import com.mojang.datafixers.util.Pair;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.commands.Commands;
import com.google.common.collect.Maps;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.core.registries.Registries;
import com.google.common.collect.ImmutableMap;
import java.util.Optional;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.server.permissions.PermissionSet;
import java.util.List;
import net.minecraft.tags.TagLoader;
import net.minecraft.resources.Identifier;
import java.util.Map;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.functions.CommandFunction;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import org.slf4j.Logger;
import net.minecraft.server.packs.resources.PreparableReloadListener;

public class ServerFunctionLibrary implements PreparableReloadListener
{
    private static final Logger LOGGER;
    public static final ResourceKey<Registry<CommandFunction<CommandSourceStack>>> TYPE_KEY;
    private static final FileToIdConverter LISTER;
    private volatile Map<Identifier, CommandFunction<CommandSourceStack>> functions;
    private final TagLoader<CommandFunction<CommandSourceStack>> tagsLoader;
    private volatile Map<Identifier, List<CommandFunction<CommandSourceStack>>> tags;
    private final PermissionSet functionCompilationPermissions;
    private final CommandDispatcher<CommandSourceStack> dispatcher;
    
    public Optional<CommandFunction<CommandSourceStack>> getFunction(final Identifier location) {
        return (Optional<CommandFunction<CommandSourceStack>>)Optional.ofNullable(this.functions.get(location));
    }
    
    public Map<Identifier, CommandFunction<CommandSourceStack>> getFunctions() {
        return this.functions;
    }
    
    public List<CommandFunction<CommandSourceStack>> getTag(final Identifier location) {
        return this.tags.getOrDefault(location, List.of());
    }
    
    public Iterable<Identifier> getAvailableTags() {
        return this.tags.keySet();
    }
    
    public ServerFunctionLibrary(final PermissionSet functionCompilationPermissions, final CommandDispatcher<CommandSourceStack> dispatcher) {
        this.functions = (Map<Identifier, CommandFunction<CommandSourceStack>>)ImmutableMap.of();
        this.tagsLoader = new TagLoader<CommandFunction<CommandSourceStack>>((id, required) -> this.getFunction(id), Registries.tagsDirPath(ServerFunctionLibrary.TYPE_KEY));
        this.tags = Map.of();
        this.functionCompilationPermissions = functionCompilationPermissions;
        this.dispatcher = dispatcher;
    }
    
    @Override
    public CompletableFuture<Void> reload(final SharedState state, final Executor backgroundExecutor, final PreparationBarrier preparation, final Executor gameExecutor) {
        final ResourceManager resourceManager = state.resourceManager();
        final CompletableFuture<Map<Identifier, List<TagLoader.EntryWithSource>>> completableFuture = CompletableFuture.supplyAsync(() -> this.tagsLoader.load(resourceManager), backgroundExecutor);
        final CompletableFuture<Map<Identifier, CompletableFuture<CommandFunction<CommandSourceStack>>>> completableFuture2 = CompletableFuture.supplyAsync(() -> ServerFunctionLibrary.LISTER.listMatchingResources(resourceManager), backgroundExecutor).thenCompose(map -> {
            final Map<Identifier, CompletableFuture<CommandFunction<CommandSourceStack>>> map2 = (Map<Identifier, CompletableFuture<CommandFunction<CommandSourceStack>>>)Maps.newHashMap();
            final CommandSourceStack commandSourceStack = Commands.createCompilationContext(this.functionCompilationPermissions);
            map.entrySet().iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final Map.Entry<Identifier, Resource> entry = iterator.next();
                final Identifier identifier = entry.getKey();
                final Identifier identifier2 = ServerFunctionLibrary.LISTER.fileToId(identifier);
                map2.put(identifier2, CompletableFuture.supplyAsync(() -> {
                    final List<String> lines = readLines(entry.getValue());
                    return CommandFunction.fromLines(identifier1, this.dispatcher, commandSourceStack, lines);
                }, backgroundExecutor));
            }
            final CompletableFuture<?>[] completableFutures = map2.values().toArray(new CompletableFuture[0]);
            return CompletableFuture.allOf(completableFutures).handle((_void, throwable) -> map1);
        });
        final CompletableFuture<Object> thenCombine = completableFuture.thenCombine((CompletionStage<?>)completableFuture2, (BiFunction<? super Map<Identifier, List<TagLoader.EntryWithSource>>, ? super Object, ?>)Pair::of);
        Objects.requireNonNull(preparation);
        return thenCombine.thenCompose((Function<? super Object, ? extends CompletionStage<Object>>)preparation::wait).thenAcceptAsync(pair -> {
            final Map<Identifier, CompletableFuture<CommandFunction<CommandSourceStack>>> map3 = pair.getSecond();
            final ImmutableMap.Builder<Identifier, CommandFunction<CommandSourceStack>> builder = ImmutableMap.builder();
            map3.forEach((identifier, completableFuture2) -> completableFuture2.handle((commandFunction, throwable) -> {
                if (throwable != null) {
                    ServerFunctionLibrary.LOGGER.error("Failed to load function {}", identifier, throwable);
                }
                else {
                    builder.put(identifier, commandFunction);
                }
                return null;
            }).join());
            this.functions = builder.build();
            this.tags = this.tagsLoader.build(pair.getFirst(), null);
        }, gameExecutor);
    }
    
    private static List<String> readLines(final Resource resource) {
        try {
            List var2;
            try (final BufferedReader bufferedReader = resource.openAsReader()) {
                var2 = bufferedReader.lines().toList();
            }
            return var2;
        }
        catch (final IOException var3) {
            throw new CompletionException(var3);
        }
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        TYPE_KEY = ResourceKey.createRegistryKey(Identifier.withDefaultNamespace("function"));
        LISTER = new FileToIdConverter(Registries.elementsDirPath(ServerFunctionLibrary.TYPE_KEY), ".mcfunction");
    }
}
