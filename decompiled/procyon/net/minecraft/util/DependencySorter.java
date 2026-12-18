// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import java.util.function.Consumer;
import java.util.HashSet;
import com.google.common.collect.HashMultimap;
import java.util.Collection;
import java.util.function.BiConsumer;
import java.util.Set;
import com.google.common.collect.Multimap;
import java.util.HashMap;
import java.util.Map;

public class DependencySorter<K, V extends Entry<K>>
{
    private final Map<K, V> contents;
    
    public DependencySorter() {
        this.contents = new HashMap<K, V>();
    }
    
    public DependencySorter<K, V> addEntry(final K key, final V value) {
        this.contents.put(key, value);
        return this;
    }
    
    private void visitDependenciesAndElement(final Multimap<K, K> dependencies, final Set<K> visited, final K element, final BiConsumer<K, V> action) {
        if (visited.add(element)) {
            dependencies.get(element).forEach(object -> this.visitDependenciesAndElement(dependencies, visited, object, action));
            final V entry = this.contents.get(element);
            if (entry != null) {
                action.accept(element, entry);
            }
        }
    }
    
    private static <K> boolean isCyclic(final Multimap<K, K> dependencies, final K source, final K target) {
        final Collection<K> collection = dependencies.get(target);
        return collection.contains(source) || collection.stream().anyMatch(object -> isCyclic(dependencies, source, object));
    }
    
    private static <K> void addDependencyIfNotCyclic(final Multimap<K, K> dependencies, final K source, final K target) {
        if (!isCyclic(dependencies, source, target)) {
            dependencies.put(source, target);
        }
    }
    
    public void orderByDependencies(final BiConsumer<K, V> action) {
        final Multimap<K, K> multimap = (Multimap<K, K>)HashMultimap.create();
        this.contents.forEach((object, entry) -> entry.visitRequiredDependencies(object1 -> addDependencyIfNotCyclic(multimap, object, object1)));
        this.contents.forEach((object, entry) -> entry.visitOptionalDependencies(object1 -> addDependencyIfNotCyclic(multimap, object, object1)));
        final Set<K> set = new HashSet<K>();
        this.contents.keySet().forEach(object -> this.visitDependenciesAndElement(multimap, set, object, action));
    }
    
    public interface Entry<K>
    {
        void visitRequiredDependencies(final Consumer<K> p0);
        
        void visitOptionalDependencies(final Consumer<K> p0);
    }
}
