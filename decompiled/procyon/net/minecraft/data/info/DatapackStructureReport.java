// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.info;

import net.minecraft.util.StringRepresentable;
import com.mojang.datafixers.util.Function3;
import com.mojang.serialization.MapCodec;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Function;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.HashMap;
import java.nio.file.Path;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import com.google.gson.JsonElement;
import java.util.concurrent.CompletableFuture;
import net.minecraft.data.CachedOutput;
import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import java.util.Map;
import net.minecraft.data.PackOutput;
import net.minecraft.data.DataProvider;

public class DatapackStructureReport implements DataProvider
{
    private final PackOutput output;
    private static final Entry PSEUDO_REGISTRY;
    private static final Entry STABLE_DYNAMIC_REGISTRY;
    private static final Entry UNSTABLE_DYNAMIC_REGISTRY;
    private static final Entry BUILT_IN_REGISTRY;
    private static final Map<ResourceKey<? extends Registry<?>>, Entry> MANUAL_ENTRIES;
    private static final Map<String, CustomPackEntry> NON_REGISTRY_ENTRIES;
    static final Codec<ResourceKey<? extends Registry<?>>> REGISTRY_KEY_CODEC;
    
    public DatapackStructureReport(final PackOutput output) {
        this.output = output;
    }
    
    @Override
    public CompletableFuture<?> run(final CachedOutput output) {
        final Report report = new Report(this.listRegistries(), DatapackStructureReport.NON_REGISTRY_ENTRIES);
        final Path path = this.output.getOutputFolder(PackOutput.Target.REPORTS).resolve("datapack.json");
        return DataProvider.saveStable(output, Report.CODEC.encodeStart((DynamicOps<JsonElement>)JsonOps.INSTANCE, report).getOrThrow(), path);
    }
    
    @Override
    public String getName() {
        return "Datapack Structure";
    }
    
    private void putIfNotPresent(final Map<ResourceKey<? extends Registry<?>>, Entry> map, final ResourceKey<? extends Registry<?>> registryKey, final Entry entry) {
        final Entry entry2 = map.putIfAbsent(registryKey, entry);
        if (entry2 != null) {
            throw new IllegalStateException("Duplicate entry for key " + String.valueOf(registryKey.identifier()));
        }
    }
    
    private Map<ResourceKey<? extends Registry<?>>, Entry> listRegistries() {
        final Map<ResourceKey<? extends Registry<?>>, Entry> map = new HashMap<ResourceKey<? extends Registry<?>>, Entry>();
        BuiltInRegistries.REGISTRY.forEach(registry -> this.putIfNotPresent(map, registry.key(), DatapackStructureReport.BUILT_IN_REGISTRY));
        RegistryDataLoader.WORLDGEN_REGISTRIES.forEach(registryData -> this.putIfNotPresent(map, registryData.key(), DatapackStructureReport.UNSTABLE_DYNAMIC_REGISTRY));
        RegistryDataLoader.DIMENSION_REGISTRIES.forEach(registryData -> this.putIfNotPresent(map, registryData.key(), DatapackStructureReport.UNSTABLE_DYNAMIC_REGISTRY));
        DatapackStructureReport.MANUAL_ENTRIES.forEach((resourceKey, entry) -> this.putIfNotPresent(map, resourceKey, entry));
        return map;
    }
    
    static {
        PSEUDO_REGISTRY = new Entry(true, false, true);
        STABLE_DYNAMIC_REGISTRY = new Entry(true, true, true);
        UNSTABLE_DYNAMIC_REGISTRY = new Entry(true, true, false);
        BUILT_IN_REGISTRY = new Entry(false, true, true);
        MANUAL_ENTRIES = Map.of(Registries.RECIPE, DatapackStructureReport.PSEUDO_REGISTRY, (ResourceKey<Registry<Recipe<?>>>)Registries.ADVANCEMENT, DatapackStructureReport.PSEUDO_REGISTRY, (ResourceKey<Registry<Recipe<?>>>)Registries.LOOT_TABLE, DatapackStructureReport.STABLE_DYNAMIC_REGISTRY, (ResourceKey<Registry<Recipe<?>>>)Registries.ITEM_MODIFIER, DatapackStructureReport.STABLE_DYNAMIC_REGISTRY, (ResourceKey<Registry<Recipe<?>>>)Registries.PREDICATE, DatapackStructureReport.STABLE_DYNAMIC_REGISTRY);
        NON_REGISTRY_ENTRIES = Map.of("structure", new CustomPackEntry(Format.STRUCTURE, new Entry(true, false, true)), "function", new CustomPackEntry(Format.MCFUNCTION, new Entry(true, true, true)));
        REGISTRY_KEY_CODEC = Identifier.CODEC.xmap((Function<? super Identifier, ? extends ResourceKey<? extends Registry<?>>>)ResourceKey::createRegistryKey, (Function<? super ResourceKey<? extends Registry<?>>, ? extends Identifier>)ResourceKey::identifier);
    }
    
    record CustomPackEntry(Format format, Entry entry) {
        public static final Codec<CustomPackEntry> CODEC;
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(Format.CODEC.fieldOf("format").forGetter(CustomPackEntry::format), Entry.MAP_CODEC.forGetter(CustomPackEntry::entry)).apply(instance, CustomPackEntry::new));
        }
    }
    
    record Entry(boolean elements, boolean tags, boolean stable) {
        public static final MapCodec<Entry> MAP_CODEC;
        public static final Codec<Entry> CODEC;
        
        static {
            MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.BOOL.fieldOf("elements").forGetter(Entry::elements), Codec.BOOL.fieldOf("tags").forGetter(Entry::tags), Codec.BOOL.fieldOf("stable").forGetter(Entry::stable)).apply(instance, Entry::new));
            CODEC = Entry.MAP_CODEC.codec();
        }
    }
    
    enum Format implements StringRepresentable
    {
        STRUCTURE("structure"), 
        MCFUNCTION("mcfunction");
        
        public static final Codec<Format> CODEC;
        private final String name;
        
        private Format(final String name) {
            this.name = name;
        }
        
        @Override
        public String getSerializedName() {
            return this.name;
        }
        
        static {
            CODEC = StringRepresentable.fromEnum(Format::values);
        }
    }
    
    record Report(Map<ResourceKey<? extends Registry<?>>, Entry> registries, Map<String, CustomPackEntry> others) {
        public static final Codec<Report> CODEC;
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.unboundedMap(DatapackStructureReport.REGISTRY_KEY_CODEC, Entry.CODEC).fieldOf("registries").forGetter(Report::registries), Codec.unboundedMap(Codec.STRING, CustomPackEntry.CODEC).fieldOf("others").forGetter(Report::others)).apply(instance, Report::new));
        }
    }
}
