// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.advancements;

import java.util.Set;
import java.util.concurrent.CompletionStage;
import java.util.Iterator;
import net.minecraft.advancements.AdvancementHolder;
import java.util.function.Consumer;
import java.nio.file.Path;
import net.minecraft.advancements.Advancement;
import java.util.ArrayList;
import net.minecraft.resources.Identifier;
import java.util.HashSet;
import net.minecraft.data.CachedOutput;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.HolderLookup;
import java.util.concurrent.CompletableFuture;
import java.util.List;
import net.minecraft.data.PackOutput;
import net.minecraft.data.DataProvider;

public class AdvancementProvider implements DataProvider
{
    private final PackOutput.PathProvider pathProvider;
    private final List<AdvancementSubProvider> subProviders;
    private final CompletableFuture<HolderLookup.Provider> registries;
    
    public AdvancementProvider(final PackOutput output, final CompletableFuture<HolderLookup.Provider> registries, final List<AdvancementSubProvider> subProviders) {
        this.pathProvider = output.createRegistryElementsPathProvider(Registries.ADVANCEMENT);
        this.subProviders = subProviders;
        this.registries = registries;
    }
    
    @Override
    public CompletableFuture<?> run(final CachedOutput output) {
        return this.registries.thenCompose(lookupProvider -> {
            final HashSet<Identifier> set = new HashSet<Identifier>();
            final ArrayList list = new ArrayList();
            final Consumer<AdvancementHolder> consumer = advancementHolder -> {
                if (!set.add(advancementHolder.id())) {
                    throw new IllegalStateException("Duplicate advancement " + String.valueOf(advancementHolder.id()));
                }
                else {
                    final Path path = this.pathProvider.json(advancementHolder.id());
                    list.add(DataProvider.saveStable(output, lookupProvider, Advancement.CODEC, advancementHolder.value(), path));
                    return;
                }
            };
            this.subProviders.iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final AdvancementSubProvider advancementSubProvider = iterator.next();
                advancementSubProvider.generate(lookupProvider, consumer);
            }
            return CompletableFuture.allOf((CompletableFuture<?>[])list.toArray(CompletableFuture[]::new));
        });
    }
    
    @Override
    public final String getName() {
        return "Advancements";
    }
}
