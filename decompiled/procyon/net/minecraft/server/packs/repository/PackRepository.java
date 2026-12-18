// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.packs.repository;

import net.minecraft.server.packs.PackResources;
import net.minecraft.world.flag.FeatureFlagSet;
import java.util.function.Predicate;
import java.util.Objects;
import java.util.stream.Stream;
import net.minecraft.util.Util;
import com.google.common.collect.Lists;
import java.util.Iterator;
import io.papermc.paper.plugin.lifecycle.event.registrar.RegistrarEvent;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventOwner;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEventType;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventRunner;
import io.papermc.paper.datapack.PaperDatapackRegistrar;
import com.google.common.collect.Maps;
import java.util.function.Function;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.Collection;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.level.validation.DirectoryValidator;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class PackRepository
{
    private final Set<RepositorySource> sources;
    private Map<String, Pack> available;
    private List<Pack> selected;
    private final DirectoryValidator validator;
    
    public PackRepository(final DirectoryValidator validator, final RepositorySource... providers) {
        this.available = (Map<String, Pack>)ImmutableMap.of();
        this.selected = (List<Pack>)ImmutableList.of();
        this.validator = validator;
        this.sources = ImmutableSet.copyOf(providers);
    }
    
    public static String displayPackList(final Collection<Pack> packs) {
        return packs.stream().map(pack -> pack.getId() + (pack.getCompatibility().isCompatible() ? "" : " (incompatible)")).collect((Collector<? super Object, ?, String>)Collectors.joining(", "));
    }
    
    public void reload() {
        this.reload(false);
    }
    
    public void reload(final boolean pendingReload) {
        final List<String> list = this.selected.stream().map((Function<? super Object, ?>)Pack::getId).collect((Collector<? super Object, ?, List<String>>)ImmutableList.toImmutableList());
        this.available = this.discoverAvailable();
        this.selected = this.rebuildSelected(list, pendingReload);
    }
    
    private Map<String, Pack> discoverAvailable() {
        final Map<String, Pack> map = (Map<String, Pack>)Maps.newTreeMap();
        for (final RepositorySource repositorySource : this.sources) {
            repositorySource.loadPacks(pack -> map.put(pack.getId(), pack));
        }
        final PaperDatapackRegistrar registrar = new PaperDatapackRegistrar(this.validator, map);
        LifecycleEventRunner.INSTANCE.callStaticRegistrarEvent((LifecycleEventType<LifecycleEventOwner, ? extends RegistrarEvent<? super PaperDatapackRegistrar>, ?>)LifecycleEvents.DATAPACK_DISCOVERY, registrar, BootstrapContext.class);
        return (Map<String, Pack>)ImmutableMap.copyOf((Map<?, ?>)registrar.discoveredPacks);
    }
    
    public boolean isAbleToClearAnyPack() {
        final List<Pack> list = this.rebuildSelected((Collection<String>)List.of(), false);
        return !this.selected.equals(list);
    }
    
    public void setSelected(final Collection<String> ids, final boolean pendingReload) {
        this.selected = this.rebuildSelected(ids, pendingReload);
    }
    
    public boolean addPack(final String id) {
        final Pack pack = this.available.get(id);
        if (pack != null && !this.selected.contains(pack)) {
            final List<Pack> list = (List<Pack>)Lists.newArrayList((Iterable<?>)this.selected);
            list.add(pack);
            this.selected = list;
            return true;
        }
        return false;
    }
    
    public boolean removePack(final String id) {
        final Pack pack = this.available.get(id);
        if (pack != null && this.selected.contains(pack)) {
            final List<Pack> list = (List<Pack>)Lists.newArrayList((Iterable<?>)this.selected);
            list.remove(pack);
            this.selected = list;
            return true;
        }
        return false;
    }
    
    private List<Pack> rebuildSelected(final Collection<String> ids, final boolean pendingReload) {
        final List<Pack> list = this.getAvailablePacks(ids).collect((Collector<? super Pack, ?, List<Pack>>)Util.toMutableList());
        for (final Pack pack : this.available.values()) {
            if (pack.isRequired() && !list.contains(pack) && pendingReload) {
                pack.getDefaultPosition().insert(list, pack, Pack::selectionConfig, false);
            }
        }
        return (List<Pack>)ImmutableList.copyOf((Collection<?>)list);
    }
    
    private Stream<Pack> getAvailablePacks(final Collection<String> ids) {
        final Stream<String> stream = ids.stream();
        final Map<String, Pack> available = this.available;
        Objects.requireNonNull(available);
        return stream.map((Function<? super String, ?>)available::get).filter((Predicate<? super Pack>)Objects::nonNull);
    }
    
    public Collection<String> getAvailableIds() {
        return this.available.keySet();
    }
    
    public Collection<Pack> getAvailablePacks() {
        return this.available.values();
    }
    
    public Collection<String> getSelectedIds() {
        return this.selected.stream().map((Function<? super Object, ?>)Pack::getId).collect((Collector<? super Object, ?, Collection<String>>)ImmutableSet.toImmutableSet());
    }
    
    public FeatureFlagSet getRequestedFeatureFlags() {
        return this.getSelectedPacks().stream().map((Function<? super Pack, ? extends FeatureFlagSet>)Pack::getRequestedFeatures).reduce(FeatureFlagSet::join).orElse(FeatureFlagSet.of());
    }
    
    public Collection<Pack> getSelectedPacks() {
        return this.selected;
    }
    
    public Pack getPack(final String id) {
        return this.available.get(id);
    }
    
    public boolean isAvailable(final String id) {
        return this.available.containsKey(id);
    }
    
    public List<PackResources> openAllSelected() {
        return this.selected.stream().map((Function<? super Object, ?>)Pack::open).collect((Collector<? super Object, ?, List<PackResources>>)ImmutableList.toImmutableList());
    }
}
